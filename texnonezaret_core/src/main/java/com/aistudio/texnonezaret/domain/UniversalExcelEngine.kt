package com.aistudio.texnonezaret.domain

import java.util.Locale

data class UniversalColumnHeader(
    val columnIndex: Int,
    val columnNumber1Based: Int,
    val columnLetter: String,
    val headerTitle: String?,
) {
    fun displayChipLabel(): String = if (!headerTitle.isNullOrBlank()) {
        "$columnLetter · $headerTitle"
    } else {
        "$columnNumber1Based-ci sütun ($columnLetter)"
    }
}

data class ExcelFileDocument(
    val id: String,
    val fileName: String,
    val raw: List<List<String>>,
    val hasHeaderRow: Boolean,
    val headerRowIndex: Int = 0,
    val selectedColumns: Set<Int> = emptySet(),
    val addedAtMillis: Long = System.currentTimeMillis(),
) {
    val columnCount: Int
        get() = raw.take(200).maxOfOrNull { it.size } ?: 0

    val dataRowCount: Int
        get() {
            if (raw.isEmpty()) return 0
            return raw.indices.count { idx ->
                !(hasHeaderRow && idx == headerRowIndex) && raw[idx].any { it.isNotBlank() }
            }
        }

    fun headerTitleAt(colIdx: Int): String? {
        if (!hasHeaderRow) return null
        val row = raw.getOrNull(headerRowIndex) ?: return null
        return row.getOrNull(colIdx)?.trim()?.takeIf { it.isNotEmpty() }
    }

    fun availableColumnHeaders(): List<UniversalColumnHeader> {
        val count = columnCount
        return (0 until count).map { idx ->
            UniversalColumnHeader(
                columnIndex = idx,
                columnNumber1Based = idx + 1,
                columnLetter = TexnonezaretEngine.colName(idx),
                headerTitle = headerTitleAt(idx),
            )
        }
    }
}

data class UniversalCellMatch(
    val columnIndex: Int,
    val columnNumber1Based: Int,
    val columnLetter: String,
    val headerTitle: String?,
    val value: String,
) {
    fun locationLabel(): String = if (!headerTitle.isNullOrBlank()) {
        "Başlıq: $headerTitle · Sütun $columnLetter ($columnNumber1Based)"
    } else {
        "Başlıqsız · $columnNumber1Based-ci sütun ($columnLetter)"
    }
}

data class UniversalCellEntry(
    val columnIndex: Int,
    val columnNumber1Based: Int,
    val columnLetter: String,
    val headerTitle: String?,
    val value: String,
    val isMatched: Boolean,
)

data class UniversalSearchHit(
    val fileId: String,
    val fileName: String,
    val rowIndex0Based: Int,
    val rowNumber1Based: Int,
    val hasHeaderRow: Boolean,
    val matchedCells: List<UniversalCellMatch>,
    val allCells: List<UniversalCellEntry>,
)

data class UniversalSearchOutcome(
    val hits: List<UniversalSearchHit>,
    val totalHitsCount: Int,
    val extraHiddenCount: Int,
    val totalFilesCount: Int,
    val totalDataRowsCount: Int,
    val promptMessage: String? = null,
)

object UniversalExcelEngine {

    private val azLocale = Locale.forLanguageTag("az")

    private val headerHintRegex = Regex(
        """\b(ad|soyad|ata|ad[ıi]|kod|nömrə|nomre|s[ıi]ra|tarix|saat|məbləğ|mebleg|qiymət|qiymet|telefon|tel|mobil|ünvan|unvan|qeyd|status|vəziyyət|veziyyet|şəxs|sexs|təşkilat|teskilat|şirkət|sirket|dqn|dqş|marka|model|kateqoriya|bölmə|bolme|fayl|id|№|name|phone|date|amount|price|code|address|title|note|şəhər|seher)\b""",
        RegexOption.IGNORE_CASE,
    )

    private val dateLikeRegex = Regex("""^\d{1,4}[./-]\d{1,2}[./-]\d{2,4}.*""")
    private val phoneLikeRegex = Regex("""^\+?\d[\d\s\-()]{5,}$""")
    private val numericLikeRegex = Regex("""^-?\d+([.,]\d+)?$""")

    fun detectHeaderRow(raw: List<List<String>>): Pair<Boolean, Int> {
        if (raw.isEmpty()) return false to 0
        val firstNonEmptyIdx = raw.indexOfFirst { row -> row.any { it.isNotBlank() } }
        if (firstNonEmptyIdx < 0) return false to 0
        val candidate = raw[firstNonEmptyIdx]
        val nonBlank = candidate.map { it.trim() }.filter { it.isNotEmpty() }
        if (nonBlank.isEmpty()) return false to 0

        if (raw.size == 1) {
            return false to 0
        }

        val dataLikeInFirst = nonBlank.count { cell ->
            numericLikeRegex.matches(cell) ||
                dateLikeRegex.matches(cell) ||
                phoneLikeRegex.matches(cell) ||
                cell.any { it.isDigit() }
        }
        if (dataLikeInFirst > 0 && dataLikeInFirst * 2 >= nonBlank.size) {
            return false to 0
        }

        val hintMatches = nonBlank.count { cell ->
            cell.none { it.isDigit() } && headerHintRegex.containsMatchIn(cell)
        }
        if (hintMatches >= 1 && dataLikeInFirst == 0) {
            return true to firstNonEmptyIdx
        }

        // Compare first non-empty row against next non-empty row: headers are short non-numeric labels
        val nextRow = raw.drop(firstNonEmptyIdx + 1).firstOrNull { r -> r.any { it.isNotBlank() } }
        if (nextRow != null) {
            val nextNonBlank = nextRow.map { it.trim() }.filter { it.isNotEmpty() }
            val nextDataLike = nextNonBlank.count { cell ->
                numericLikeRegex.matches(cell) ||
                    dateLikeRegex.matches(cell) ||
                    phoneLikeRegex.matches(cell) ||
                    cell.any { it.isDigit() }
            }
            if (dataLikeInFirst == 0 && nextDataLike > 0 && nonBlank.all { it.length <= 42 }) {
                return true to firstNonEmptyIdx
            }
        }

        // If every cell in the first row is non-numeric short text without digits and there are >=2 columns, assume header row
        val allShortLabels = nonBlank.size >= 2 &&
            dataLikeInFirst == 0 &&
            nonBlank.all { it.length <= 36 }
        return if (allShortLabels && hintMatches >= 1) true to firstNonEmptyIdx else false to 0
    }

    fun collectUniqueHeaderTitles(
        files: List<ExcelFileDocument>,
        activeFileFilterId: String? = null,
    ): List<String> {
        val scopedFiles = if (activeFileFilterId != null) {
            files.filter { it.id == activeFileFilterId }
        } else {
            files
        }
        val seenFolded = LinkedHashSet<String>()
        val result = ArrayList<String>()
        for (file in scopedFiles) {
            if (!file.hasHeaderRow) continue
            val colsToInspect = if (file.selectedColumns.isNotEmpty()) {
                file.selectedColumns.sorted()
            } else {
                (0 until file.columnCount).toList()
            }
            for (c in colsToInspect) {
                val title = file.headerTitleAt(c) ?: continue
                val key = TexnonezaretEngine.foldText(title)
                if (key.isNotEmpty() && seenFolded.add(key)) {
                    result.add(title)
                }
            }
        }
        return result
    }

    fun searchAcrossFiles(
        files: List<ExcelFileDocument>,
        query: String,
        activeFileFilterId: String? = null,
        activeHeaderFilter: String? = null,
        maxResults: Int = 150,
    ): UniversalSearchOutcome {
        val scopedFiles = if (activeFileFilterId != null) {
            files.filter { it.id == activeFileFilterId }
        } else {
            files
        }
        val totalFiles = scopedFiles.size
        val totalRows = scopedFiles.sumOf { it.dataRowCount }

        if (files.isEmpty()) {
            return UniversalSearchOutcome(
                hits = emptyList(),
                totalHitsCount = 0,
                extraHiddenCount = 0,
                totalFilesCount = 0,
                totalDataRowsCount = 0,
                promptMessage = null,
            )
        }

        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            val filterNote = buildString {
                if (activeFileFilterId != null) {
                    val fName = scopedFiles.firstOrNull()?.fileName.orEmpty()
                    if (fName.isNotBlank()) append("Fayl: $fName · ")
                }
                if (!activeHeaderFilter.isNullOrBlank()) {
                    append("Başlıq: $activeHeaderFilter · ")
                }
            }
            return UniversalSearchOutcome(
                hits = emptyList(),
                totalHitsCount = 0,
                extraHiddenCount = 0,
                totalFilesCount = totalFiles,
                totalDataRowsCount = totalRows,
                promptMessage = "${filterNote}Axtarış üçün ad, nömrə, kod və ya istənilən söz yazın ($totalFiles fayl · $totalRows sətir).",
            )
        }

        val rawTokens = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        val foldedHeaderFilter = activeHeaderFilter?.trim()?.takeIf { it.isNotEmpty() }?.let {
            TexnonezaretEngine.foldText(it)
        }

        val hits = ArrayList<UniversalSearchHit>()
        var totalHits = 0

        for (file in scopedFiles) {
            val colCount = file.columnCount
            if (colCount <= 0) continue

            val baseCols = if (file.selectedColumns.isNotEmpty()) {
                (0 until colCount).filter { it in file.selectedColumns }
            } else {
                (0 until colCount).toList()
            }

            val activeCols = if (foldedHeaderFilter != null) {
                baseCols.filter { colIdx ->
                    val h = file.headerTitleAt(colIdx) ?: return@filter false
                    TexnonezaretEngine.foldText(h) == foldedHeaderFilter
                }
            } else {
                baseCols
            }

            if (activeCols.isEmpty()) continue

            for (rowIdx in file.raw.indices) {
                if (file.hasHeaderRow && rowIdx == file.headerRowIndex) continue
                val row = file.raw[rowIdx]
                if (row.all { it.isBlank() }) continue

                // All tokens must match across active columns of this row
                val matchedTokens = BooleanArray(rawTokens.size)
                val matchedColIndices = LinkedHashSet<Int>()

                for (colIdx in activeCols) {
                    val cellVal = row.getOrNull(colIdx)?.trim().orEmpty()
                    if (cellVal.isEmpty()) continue
                    val fullPhraseMatched = rawTokens.size > 1 && cellMatchesToken(cellVal, trimmed, requireWordBoundary = false)
                    if (fullPhraseMatched) {
                        matchedTokens.fill(true)
                        matchedColIndices.add(colIdx)
                    } else {
                        for (tIdx in rawTokens.indices) {
                            val tok = rawTokens[tIdx]
                            val needWord = rawTokens.size > 1 && tok.length == 1
                            if (cellMatchesToken(cellVal, tok, requireWordBoundary = needWord)) {
                                matchedTokens[tIdx] = true
                                matchedColIndices.add(colIdx)
                            }
                        }
                    }
                }

                if (matchedTokens.all { it } && matchedColIndices.isNotEmpty()) {
                    totalHits++
                    if (hits.size < maxResults) {
                        val matchedCells = matchedColIndices.map { colIdx ->
                            UniversalCellMatch(
                                columnIndex = colIdx,
                                columnNumber1Based = colIdx + 1,
                                columnLetter = TexnonezaretEngine.colName(colIdx),
                                headerTitle = file.headerTitleAt(colIdx),
                                value = row.getOrNull(colIdx)?.trim().orEmpty(),
                            )
                        }
                        val maxRowLen = maxOf(colCount, row.size)
                        val allCells = (0 until maxRowLen).mapNotNull { colIdx ->
                            val v = row.getOrNull(colIdx)?.trim().orEmpty()
                            val h = file.headerTitleAt(colIdx)
                            if (v.isEmpty() && h.isNullOrBlank()) {
                                null
                            } else {
                                UniversalCellEntry(
                                    columnIndex = colIdx,
                                    columnNumber1Based = colIdx + 1,
                                    columnLetter = TexnonezaretEngine.colName(colIdx),
                                    headerTitle = h,
                                    value = v,
                                    isMatched = colIdx in matchedColIndices,
                                )
                            }
                        }
                        hits.add(
                            UniversalSearchHit(
                                fileId = file.id,
                                fileName = file.fileName,
                                rowIndex0Based = rowIdx,
                                rowNumber1Based = rowIdx + 1,
                                hasHeaderRow = file.hasHeaderRow,
                                matchedCells = matchedCells,
                                allCells = allCells,
                            )
                        )
                    }
                }
            }
        }

        val prompt = if (totalHits == 0) {
            "“$trimmed” üzrə seçilmiş başlıq və fayllarda nəticə tapılmadı."
        } else {
            null
        }

        return UniversalSearchOutcome(
            hits = hits,
            totalHitsCount = totalHits,
            extraHiddenCount = (totalHits - hits.size).coerceAtLeast(0),
            totalFilesCount = totalFiles,
            totalDataRowsCount = totalRows,
            promptMessage = prompt,
        )
    }

    fun pickBestUniversalVoiceQuery(
        candidates: List<String>,
        files: List<ExcelFileDocument>,
    ): String {
        val cleanCandidates = candidates.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanCandidates.isEmpty()) return ""

        // 1) Prefer any candidate that actually yields results across loaded files
        for (cand in cleanCandidates) {
            if (files.isNotEmpty() && searchAcrossFiles(files, cand, maxResults = 1).totalHitsCount > 0) {
                return cand
            }
            val parsedDigits = TexnonezaretEngine.parseSpokenPlateQuery(cand)
            if (parsedDigits.isNotBlank() &&
                files.isNotEmpty() &&
                searchAcrossFiles(files, parsedDigits, maxResults = 1).totalHitsCount > 0
            ) {
                return parsedDigits
            }
        }

        // 2) Otherwise return natural recognized phrase, or parsed digits if candidate was spoken digits
        val first = cleanCandidates.first()
        val spokenParsed = TexnonezaretEngine.parseSpokenPlateQuery(first)
        val hasDigitsInParsed = spokenParsed.any { it.isDigit() }
        val foldedFirst = TexnonezaretEngine.foldText(first)
        return if (hasDigitsInParsed && spokenParsed.length <= foldedFirst.length) {
            spokenParsed
        } else {
            first
        }
    }

    private val wordSplitRegex = Regex("""[\s,;:/\\\-_()\[\].]+""")

    private fun cellMatchesToken(
        cellValue: String,
        token: String,
        requireWordBoundary: Boolean = false,
    ): Boolean {
        val rawLowerCell = cellValue.lowercase(azLocale)
        val rawLowerToken = token.lowercase(azLocale)
        if (requireWordBoundary) {
            val words = rawLowerCell.split(wordSplitRegex).filter { it.isNotEmpty() }
            if (words.any { it == rawLowerToken }) return true
            val foldedTok = TexnonezaretEngine.foldText(token)
            if (foldedTok.isNotEmpty()) {
                val foldedWords = TexnonezaretEngine.foldText(cellValue)
                    .split(wordSplitRegex)
                    .filter { it.isNotEmpty() }
                if (foldedWords.any { it == foldedTok }) return true
            }
            return false
        }
        if (rawLowerCell.contains(rawLowerToken)) return true

        val foldedToken = TexnonezaretEngine.foldText(token)
        if (foldedToken.isNotEmpty() && TexnonezaretEngine.foldText(cellValue).contains(foldedToken)) {
            return true
        }

        val normToken = TexnonezaretEngine.normPlate(token)
        if (normToken.length >= 2 && normToken.any { it.isDigit() }) {
            if (TexnonezaretEngine.normPlate(cellValue).contains(normToken)) {
                return true
            }
        }
        return false
    }
}
