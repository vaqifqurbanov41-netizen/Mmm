package com.aistudio.testbaza.core.domain

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.zip.ZipInputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.abs
import org.w3c.dom.Element
import org.w3c.dom.Node

data class StyledLine(
    val text: String,
    val isBold: Boolean,
)

data class ParsedQuestion(
    val questionNumber: Int,
    val category: String,
    val isExam: Boolean,
    val questionText: String,
    val allOptions: List<String>,
    val correctText: String,
    val hasConfirmedKey: Boolean,
    val visualRegion: PdfVisualRegion? = null,
)

data class ParsedQuizResult(
    val title: String,
    val questions: List<ParsedQuestion>,
)

internal data class PdfLineLayout(
    val pageIndex: Int,
    val minX: Float,
    val maxX: Float,
    val topY: Float,
    val bottomY: Float,
    val pageWidth: Float,
    val pageHeight: Float,
    val colMinX: Float,
    val colMaxX: Float,
)

internal data class StyledLineWithLayout(
    val styled: StyledLine,
    val layout: PdfLineLayout? = null,
)

object QuizDocumentParser {

    private val KEY_REGEX = Regex("""(\d{1,4})\s*[\.\-\)\:]\s*([A-Ea-eƏəА-Еа-е])(?=$|[\s,;.\)])""")
    private val SINGLE_KEY_LOOSE_REGEX = Regex("""^(\d{1,4})\s*[\.\-\)\:\s]\s*([A-Ea-eƏəА-Еа-е])[\.\)]?$""")
    private val TOC_DOT_LEADER_REGEX = Regex("""\.{4,}\s*\d*\s*$""")
    private val KEY_SECTION_HEADER_REGEX = Regex(
        """^(?:test\s+suallarının\s+cavabları|sualların\s+cavabları|(?:doğru\s+)?(?:cavablar|cavab\s+açarı|test\s+açarı|açar|answers|answer\s+key|keys))(?=$|[\s:\.\-–—]).*$""",
        RegexOption.IGNORE_CASE,
    )
    private val BACKMATTER_HEADER_REGEX = Regex(
        """^(?:ədəbiyyat|istifadə\s+olunmuş\s+ədəbiyyat|qeydlər|mündəricat|bibliography|references|notes)\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val DIFFICULTY_LABEL_REGEX = Regex(
        """^(?:asan|orta|çətin|asan\s+suallar|orta\s+suallar|çətin\s+suallar)\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val QUESTION_START_REGEX = Regex(
        """^(?:Sual\s*|№\s*)?(\d{1,4})(?:\s*[\.\)\:\№](?:\s+|(?=\p{Lu}))|\s+[-–]\s+)(.+)$""",
        RegexOption.IGNORE_CASE,
    )
    private val SUBITEM_LINE_PAIR_REGEX = Regex("""^\s*(\d{1,2})\s*[\.\)]\s+.+\s+(\d{1,2})\s*[\.\)]\s+.+$""")
    private val SUBITEM_SINGLE_TOKEN_REGEX = Regex("""\b(\d{1,2})\s*[\.\)]\s+""")
    private val STANDALONE_QNUM_REGEX = Regex("""^(?:Sual\s*)?(\d{1,4})\s*[\.\)\:\№]$""", RegexOption.IGNORE_CASE)
    private val OPTION_START_REGEX = Regex("""^(?:[\*\+✓✔•\-–]\s*)?([A-Ea-eƏəА-Еа-е])\s*(?:[\.\)\:]\s*|-\s+)(.+)$""")
    private val MISSING_PUNCT_FIRST_OPTION_REGEX = Regex("""^([A-Ea-eƏəА-Еа-е])\s+(.+)$""")
    private val BULLET_OPT_REGEX = Regex("""^[\*\+✓✔•\-–]\s+(.+)$""")
    private val INLINE_OPTION_SPLIT_REGEX = Regex("""\s+(?=[A-EƏА-Е]\)(?=\s|\d|\p{L}|\()|[a-eəа-е]\)(?:\s+|\d)|[A-Ea-eƏəА-Еа-е]\.\s+)""")
    private val BLANK_ANSWER_LINE_REGEX = Regex("""^Cavab\s*:?\s*[_\.\-–…\s]*$""", RegexOption.IGNORE_CASE)
    private val PAGE_NUMBER_REGEX = Regex("""^[\-–]?\s*\d{1,4}\s*[\-–]?$""")
    private val NUMBER_ROW_TOKEN_REGEX = Regex("""^\d{1,4}$""")
    private val LETTER_ROW_TOKEN_REGEX = Regex("""^[A-Ea-eƏəА-Еа-е]{1,2}$""")
    private val FLOATING_DIAGRAM_FRAGMENT_REGEX = Regex("""^[0-9a-zA-Z\s\?\.\,\+\-\*\/\=\(\)●■☻Ꜩ]+$""")
    private val STAR_PREFIX_REGEX = Regex("""^[\*★🎯]""")
    private val STAR_SUFFIX_REGEX = Regex("""[\*★🎯]$""")
    private val STAR_STRIP_REGEX = Regex("""^[\*★🎯]\s*|\s*[\*★🎯]$""")
    private val MARKER_START_REGEX = Regex("""^[\*\+✓✔]""")
    private val MARKER_END_REGEX = Regex("""[\*\+✓✔]+$""")
    private val BULLET_AND_MARKER_PREFIX_REGEX = Regex("""^[\*\+✓✔•\-–]\s*""")
    private val QUESTION_ENDING_REGEX = Regex("""[\?\:\.…]$""")
    private val UNSAFE_XML_DECL_REGEX = Regex("""<!(?:DOCTYPE|ENTITY)\b""", RegexOption.IGNORE_CASE)

    private val LETTER_TO_INDEX = mapOf(
        "A" to 0, "B" to 1, "C" to 2, "D" to 3, "E" to 4, "Ə" to 4,
        "А" to 0, "В" to 1, "С" to 2, "Д" to 3, "Е" to 4,
    )

    fun extractDocxLines(inputStream: InputStream): List<StyledLine> {
        var docXmlBytes: ByteArray? = null
        var numberingXmlBytes: ByteArray? = null

        ZipInputStream(inputStream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    when {
                        entry.name.equals("word/document.xml", ignoreCase = true) -> {
                            docXmlBytes = zis.readBytes()
                        }
                        entry.name.equals("word/numbering.xml", ignoreCase = true) -> {
                            numberingXmlBytes = zis.readBytes()
                        }
                    }
                }
                if (docXmlBytes != null && numberingXmlBytes != null) break
                entry = zis.nextEntry
            }
        }

        val docBytes = docXmlBytes ?: return emptyList()
        val numberingModel = numberingXmlBytes?.let { bytes ->
            runCatching { parseDocxNumberingXml(ByteArrayInputStream(bytes)) }.getOrNull()
        }
        return parseDocxDocumentXml(ByteArrayInputStream(docBytes), numberingModel)
    }

    private fun createSafeDocumentBuilderFactory(): DocumentBuilderFactory =
        DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
            runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
            runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            runCatching { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
        }

    private fun parseSafeXmlDocument(xmlStream: InputStream): org.w3c.dom.Document {
        val rawBytes = xmlStream.readBytes()
        val headerSample = String(rawBytes, 0, minOf(rawBytes.size, 4096), Charsets.UTF_8)
        if (UNSAFE_XML_DECL_REGEX.containsMatchIn(headerSample)) {
            throw SecurityException("Etibarsız XML sənədi (DOCTYPE/ENTITY icazəli deyil).")
        }
        val factory = createSafeDocumentBuilderFactory()
        return factory.newDocumentBuilder().parse(ByteArrayInputStream(rawBytes))
    }

    internal fun parseDocxDocumentXml(
        xmlStream: InputStream,
        numberingModel: DocxNumberingModel? = null,
    ): List<StyledLine> {
        val doc = parseSafeXmlDocument(xmlStream)
        val paragraphs = doc.getElementsByTagName("w:p")
        val lines = mutableListOf<StyledLine>()
        val counters = mutableMapOf<Pair<String, String>, Int>()

        for (pIdx in 0 until paragraphs.length) {
            val pNode = paragraphs.item(pIdx) as? Element ?: continue
            val segments = mutableListOf<Pair<String, Int>>() // text + boldChars
            val currentText = StringBuilder()
            var currentBoldChars = 0

            fun flushSegment() {
                val cleaned = currentText.toString()
                    .replace('\u00A0', ' ')
                    .replace(Regex("""\s+"""), " ")
                    .trim()
                if (cleaned.isNotEmpty()) {
                    segments.add(cleaned to currentBoldChars)
                }
                currentText.clear()
                currentBoldChars = 0
            }

            fun visitParagraphChild(node: Node, parentIsDeleted: Boolean) {
                if (parentIsDeleted || node.nodeType != Node.ELEMENT_NODE) return
                val el = node as Element
                when (el.tagName) {
                    "w:del", "m:oMath", "m:oMathPara" -> return
                    "w:r" -> {
                        val isBold = isRunBold(el)
                        val rChildren = el.childNodes
                        for (cIdx in 0 until rChildren.length) {
                            val child = rChildren.item(cIdx)
                            if (child.nodeType != Node.ELEMENT_NODE) continue
                            val cEl = child as Element
                            when (cEl.tagName) {
                                "w:t" -> {
                                    val txt = cEl.textContent.orEmpty()
                                    if (txt.isNotEmpty()) {
                                        currentText.append(txt)
                                        if (isBold) {
                                            currentBoldChars += txt.trim().length
                                        }
                                    }
                                }
                                "w:tab" -> currentText.append(' ')
                                "w:br", "w:cr" -> flushSegment()
                            }
                        }
                    }
                    else -> {
                        val children = el.childNodes
                        for (cIdx in 0 until children.length) {
                            visitParagraphChild(children.item(cIdx), parentIsDeleted = false)
                        }
                    }
                }
            }

            val pChildren = pNode.childNodes
            for (cIdx in 0 until pChildren.length) {
                visitParagraphChild(pChildren.item(cIdx), parentIsDeleted = false)
            }
            flushSegment()

            if (segments.isEmpty()) continue

            val autoPrefix = numberingModel?.let { model ->
                extractParagraphNumberingPrefix(pNode, model, counters)
            }.orEmpty()

            segments.forEachIndexed { segIdx, (segText, boldChars) ->
                val finalText = if (segIdx == 0 && autoPrefix.isNotEmpty() && !startsWithQuestionOrOptionLabel(segText)) {
                    "$autoPrefix$segText"
                } else {
                    segText
                }
                val isBold = boldChars > 0 && (boldChars.toFloat() / maxOf(1, segText.length).toFloat()) >= 0.45f
                lines.add(StyledLine(text = finalText, isBold = isBold))
            }
        }
        return lines
    }

    private fun startsWithQuestionOrOptionLabel(text: String): Boolean =
        QUESTION_START_REGEX.matches(text) ||
            STANDALONE_QNUM_REGEX.matches(text) ||
            OPTION_START_REGEX.matches(text)

    private fun isRunBold(runEl: Element): Boolean {
        val children = runEl.childNodes
        for (i in 0 until children.length) {
            val child = children.item(i)
            if (child.nodeType != Node.ELEMENT_NODE) continue
            val cEl = child as Element
            if (cEl.tagName == "w:rPr") {
                val rPrChildren = cEl.childNodes
                for (j in 0 until rPrChildren.length) {
                    val prop = rPrChildren.item(j)
                    if (prop.nodeType != Node.ELEMENT_NODE) continue
                    val pEl = prop as Element
                    if (pEl.tagName == "w:b" || pEl.tagName == "w:bCs") {
                        val valAttr = pEl.getAttribute("w:val").orEmpty()
                        if (valAttr != "0" && !valAttr.equals("false", ignoreCase = true)) {
                            return true
                        }
                    }
                }
            }
        }
        return false
    }

    internal data class DocxLevelDef(
        val numFmt: String,
        val lvlText: String,
        val start: Int,
    )

    internal data class DocxNumberingModel(
        val numToAbstract: Map<String, String>,
        val abstractLevels: Map<Pair<String, String>, DocxLevelDef>,
    )

    private fun parseDocxNumberingXml(xmlStream: InputStream): DocxNumberingModel {
        val doc = parseSafeXmlDocument(xmlStream)
        val numToAbstract = mutableMapOf<String, String>()
        val abstractLevels = mutableMapOf<Pair<String, String>, DocxLevelDef>()

        val nums = doc.getElementsByTagName("w:num")
        for (i in 0 until nums.length) {
            val numEl = nums.item(i) as? Element ?: continue
            val numId = numEl.getAttribute("w:numId")
            val absList = numEl.getElementsByTagName("w:abstractNumId")
            val absId = (absList.item(0) as? Element)?.getAttribute("w:val").orEmpty()
            if (numId.isNotBlank() && absId.isNotBlank()) {
                numToAbstract[numId] = absId
            }
        }

        val abstractNums = doc.getElementsByTagName("w:abstractNum")
        for (i in 0 until abstractNums.length) {
            val absEl = abstractNums.item(i) as? Element ?: continue
            val absId = absEl.getAttribute("w:abstractNumId")
            val lvls = absEl.getElementsByTagName("w:lvl")
            for (j in 0 until lvls.length) {
                val lvlEl = lvls.item(j) as? Element ?: continue
                val ilvl = lvlEl.getAttribute("w:ilvl").ifBlank { "0" }
                val numFmt = (lvlEl.getElementsByTagName("w:numFmt").item(0) as? Element)
                    ?.getAttribute("w:val").orEmpty()
                val lvlText = (lvlEl.getElementsByTagName("w:lvlText").item(0) as? Element)
                    ?.getAttribute("w:val").orEmpty()
                val start = (lvlEl.getElementsByTagName("w:start").item(0) as? Element)
                    ?.getAttribute("w:val")?.toIntOrNull() ?: 1
                if (absId.isNotBlank()) {
                    abstractLevels[absId to ilvl] = DocxLevelDef(numFmt, lvlText, start)
                }
            }
        }

        return DocxNumberingModel(numToAbstract, abstractLevels)
    }

    private fun extractParagraphNumberingPrefix(
        pNode: Element,
        model: DocxNumberingModel,
        counters: MutableMap<Pair<String, String>, Int>,
    ): String {
        val pPrList = pNode.getElementsByTagName("w:pPr")
        if (pPrList.length == 0) return ""
        val pPr = pPrList.item(0) as? Element ?: return ""
        val numPrList = pPr.getElementsByTagName("w:numPr")
        if (numPrList.length == 0) return ""
        val numPr = numPrList.item(0) as? Element ?: return ""
        val numId = (numPr.getElementsByTagName("w:numId").item(0) as? Element)
            ?.getAttribute("w:val").orEmpty()
        if (numId.isBlank() || numId == "0") return ""
        val ilvl = (numPr.getElementsByTagName("w:ilvl").item(0) as? Element)
            ?.getAttribute("w:val").orEmpty().ifBlank { "0" }

        val absId = model.numToAbstract[numId] ?: return ""
        val def = model.abstractLevels[absId to ilvl] ?: return ""
        val key = numId to ilvl
        val nextVal = (counters[key] ?: (def.start - 1)) + 1
        counters[key] = nextVal

        // Reset deeper levels for same numId
        val ilvlInt = ilvl.toIntOrNull() ?: 0
        counters.keys.filter { it.first == numId && (it.second.toIntOrNull() ?: 0) > ilvlInt }
            .forEach { counters.remove(it) }

        return when (def.numFmt) {
            "decimal" -> "$nextVal. "
            "upperLetter" -> {
                val idx = (nextVal - 1).coerceIn(0, 25)
                "${('A' + idx)}) "
            }
            "lowerLetter" -> {
                val idx = (nextVal - 1).coerceIn(0, 25)
                "${('a' + idx)}) "
            }
            "bullet" -> "• "
            else -> ""
        }
    }

    private data class PdfExtractionPayload(
        val lines: List<StyledLineWithLayout>,
        val pageVisuals: Map<Int, PdfPageVisualData>,
        val filteredPrimitives: Map<Int, List<PdfGraphicPrimitive>>,
    )

    fun extractPdfLines(context: Context?, inputStream: InputStream): List<StyledLine> =
        extractPdfPayload(context, inputStream).lines.map { it.styled }

    fun extractAndParsePdf(
        context: Context?,
        inputStream: InputStream,
        title: String,
        rule: AnswerRule,
    ): Result<ParsedQuizResult> {
        val payload = extractPdfPayload(context, inputStream)
        if (payload.lines.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(
                    "Bu PDF faylı skan olunmuş şəkil formatındadır (mətn qatı yoxdur). Mətn əsaslı PDF seçin və ya sualları 'Mətn Yapışdır' bölməsinə əlavə edin."
                )
            )
        }
        return parseStructuredLinesInternal(
            lines = payload.lines,
            title = title,
            rule = rule,
            pageVisuals = payload.pageVisuals,
            filteredPrimitives = payload.filteredPrimitives,
        )
    }

    private fun extractPdfPayload(context: Context?, inputStream: InputStream): PdfExtractionPayload {
        if (context != null) {
            PDFBoxResourceLoader.init(context.applicationContext)
        }
        return PDDocument.load(inputStream).use { document ->
            val totalPages = document.numberOfPages
            if (totalPages <= 0) {
                return@use PdfExtractionPayload(emptyList(), emptyMap(), emptyMap())
            }

            val stripper = BoldAwarePdfStripper()
            stripper.sortByPosition = true

            var succeededPages = 0
            var lastError: Exception? = null
            val pageVisualList = mutableListOf<PdfPageVisualData>()

            for (pageNum in 1..totalPages) {
                val pageIdx = pageNum - 1
                try {
                    val page = document.getPage(pageIdx)
                    val cropBox = page.cropBox ?: page.mediaBox
                    val rot = ((page.rotation % 360) + 360) % 360
                    val dispW = if (rot == 90 || rot == 270) cropBox.height else cropBox.width
                    val dispH = if (rot == 90 || rot == 270) cropBox.width else cropBox.height
                    stripper.setCurrentPageContext(pageIdx, dispW.coerceAtLeast(1f), dispH.coerceAtLeast(1f))
                    stripper.startPage = pageNum
                    stripper.endPage = pageNum
                    stripper.getText(document)
                    succeededPages++
                    runCatching {
                        pageVisualList.add(PdfVisualAnalyzer.collectPageVisualData(pageIdx, page))
                    }
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    lastError = e
                    // Salvage any text rows parsed before a mid-page stream error
                    if (stripper.flushCurrentPageIfNeeded()) {
                        succeededPages++
                    }
                }
            }

            val finalLines = stripper.buildCleanLinesWithLayout()
            if (finalLines.isEmpty() && succeededPages == 0 && lastError != null) {
                throw IllegalArgumentException(
                    "Bu PDF faylının mətn qatı zədələnib və ya dəstəklənməyən sıxılma formatındadır (${lastError.cause?.message ?: lastError.message ?: "oxuma xətası"}).",
                    lastError,
                )
            }
            val pageVisualMap = pageVisualList.associateBy { it.pageIndex }
            val filteredMap = PdfVisualAnalyzer.filterNonWatermarkPrimitives(pageVisualList)
            PdfExtractionPayload(
                lines = finalLines,
                pageVisuals = pageVisualMap,
                filteredPrimitives = filteredMap,
            )
        }
    }

    fun extractTxtLines(inputStream: InputStream): List<StyledLine> =
        inputStream.bufferedReader(Charsets.UTF_8).useLines { seq ->
            seq.map { StyledLine(text = it.trim(), isBold = false) }
                .filter { it.text.isNotEmpty() }
                .toList()
        }

    fun parseRawText(rawText: String, title: String, rule: AnswerRule): Result<ParsedQuizResult> {
        if (rawText.isBlank()) {
            return Result.failure(IllegalArgumentException("Zəhmət olmasa əvvəlcə test mətnini xanaya yapışdırın."))
        }
        val lines = rawText.lines().map { StyledLine(text = it.trim(), isBold = false) }
        return parseStructuredLines(lines, title.ifBlank { "Yapışdırılmış Test Bazası" }, rule)
    }

    fun parseStructuredLines(
        lines: List<StyledLine>,
        title: String,
        rule: AnswerRule,
    ): Result<ParsedQuizResult> = parseStructuredLinesInternal(
        lines = lines.map { StyledLineWithLayout(styled = it, layout = null) },
        title = title,
        rule = rule,
        pageVisuals = emptyMap(),
        filteredPrimitives = emptyMap(),
    )

    private fun parseStructuredLinesInternal(
        lines: List<StyledLineWithLayout>,
        title: String,
        rule: AnswerRule,
        pageVisuals: Map<Int, PdfPageVisualData>,
        filteredPrimitives: Map<Int, List<PdfGraphicPrimitive>>,
    ): Result<ParsedQuizResult> {
        val cleanLines = lines.mapNotNull { entry ->
            val cleaned = entry.styled.text.replace('\u00A0', ' ').trim()
            if (cleaned.isEmpty()) null else entry.copy(styled = entry.styled.copy(text = cleaned))
        }
        if (cleanLines.size < 2) {
            return Result.failure(IllegalArgumentException("Faylda kifayət qədər mətn tapılmadı."))
        }

        val keySections = mutableListOf(MutableKeySection(title = ""))
        var keyStartIdx = cleanLines.size
        val scanStart = maxOf(0, cleanLines.size / 2)
        var inExplicitKeySection = false
        var pendingTabularNumbers: List<Int>? = null

        fun currentKeySection(): MutableKeySection = keySections.last()

        fun ensureSectionForNumber(qNum: Int) {
            val sec = currentKeySection()
            if (qNum == 1 && sec.answers.isNotEmpty()) {
                keySections.add(MutableKeySection(title = ""))
            }
        }

        for (i in scanStart until cleanLines.size) {
            val txt = cleanLines[i].styled.text
            if (TOC_DOT_LEADER_REGEX.containsMatchIn(txt)) {
                pendingTabularNumbers = null
                continue
            }
            if (BACKMATTER_HEADER_REGEX.matches(txt)) {
                pendingTabularNumbers = null
                if (i < keyStartIdx) keyStartIdx = i
                if (inExplicitKeySection) break
                continue
            }
            if (KEY_SECTION_HEADER_REGEX.matches(txt)) {
                inExplicitKeySection = true
                pendingTabularNumbers = null
                if (i < keyStartIdx) keyStartIdx = i
                continue
            }

            val matches = KEY_REGEX.findAll(txt).toList()
            if (matches.size >= 3) {
                pendingTabularNumbers = null
                if (i < keyStartIdx) keyStartIdx = i
                for (m in matches) {
                    val qNum = m.groupValues[1].toIntOrNull()
                    val letter = normalizeAnswerLetter(m.groupValues[2])
                    if (qNum != null && letter != null) {
                        ensureSectionForNumber(qNum)
                        currentKeySection().answers[qNum] = letter
                    }
                }
                continue
            }

            if (inExplicitKeySection) {
                // Tabular key format: a row of integers followed by a row of answer letters
                val tokens = txt.split(Regex("""\s+""")).filter { it.isNotBlank() }
                if (tokens.isNotEmpty() && tokens.all { NUMBER_ROW_TOKEN_REGEX.matches(it) }) {
                    val nums = tokens.mapNotNull { it.toIntOrNull() }
                    val lastNum = currentKeySection().answers.keys.maxOrNull() ?: 0
                    val isValidNumberRow = nums.size >= 2 ||
                        (nums.size == 1 && (nums[0] == 1 || nums[0] == lastNum + 1))
                    if (isValidNumberRow) {
                        if (nums.first() == 1 && currentKeySection().answers.isNotEmpty()) {
                            keySections.add(MutableKeySection(title = ""))
                        }
                        pendingTabularNumbers = nums
                        continue
                    }
                }

                if (pendingTabularNumbers != null &&
                    tokens.isNotEmpty() &&
                    tokens.all { LETTER_ROW_TOKEN_REGEX.matches(it) }
                ) {
                    val nums = pendingTabularNumbers!!
                    val pairCount = minOf(nums.size, tokens.size)
                    for (idx in 0 until pairCount) {
                        val letter = normalizeAnswerLetter(tokens[idx].take(1))
                        if (letter != null) {
                            currentKeySection().answers[nums[idx]] = letter
                        }
                    }
                    pendingTabularNumbers = null
                    continue
                }
                pendingTabularNumbers = null

                val looseM = SINGLE_KEY_LOOSE_REGEX.matchEntire(txt)
                if (looseM != null) {
                    val qNum = looseM.groupValues[1].toIntOrNull()
                    val letter = normalizeAnswerLetter(looseM.groupValues[2])
                    if (qNum != null && letter != null) {
                        ensureSectionForNumber(qNum)
                        currentKeySection().answers[qNum] = letter
                    }
                } else if (matches.isNotEmpty()) {
                    for (m in matches) {
                        val qNum = m.groupValues[1].toIntOrNull()
                        val letter = normalizeAnswerLetter(m.groupValues[2])
                        if (qNum != null && letter != null) {
                            ensureSectionForNumber(qNum)
                            currentKeySection().answers[qNum] = letter
                        }
                    }
                } else if (!PAGE_NUMBER_REGEX.matches(txt) && txt.length in 4..120) {
                    // Chapter/section heading inside the answer key
                    val normalizedTitle = normalizeSectionTitle(txt)
                    if (normalizedTitle.isNotEmpty()) {
                        val sec = currentKeySection()
                        if (sec.answers.isEmpty()) {
                            sec.title = normalizedTitle
                        } else {
                            keySections.add(MutableKeySection(title = normalizedTitle))
                        }
                    }
                }
            }
        }

        val populatedKeySections = keySections.filter { it.answers.isNotEmpty() }
        val flatAnswerKeyMap = populatedKeySections.singleOrNull()?.answers
            ?: populatedKeySections.flatMap { it.answers.entries }.associate { it.key to it.value }
        val useMultiSectionKeys = populatedKeySections.size > 1

        val contentLines = cleanLines.subList(0, keyStartIdx)
        val parsedQuestions = mutableListOf<ParsedQuestion>()
        var currentQ: MutableParsedQuestion? = null
        var autoIdCounter = 1
        var currentSectionIdx = 0
        var lastQuestionNumSeen: Int? = null
        var pendingSectionTitle = ""
        val pendingPreQuestionLayouts = mutableListOf<PdfLineLayout>()
        var prevFinalizedLayouts: List<PdfLineLayout> = emptyList()
        val claimedRegions = mutableListOf<PdfVisualRegion>()

        fun resolveSectionIndexForNewQuestion(qNum: Int): Int {
            if (!useMultiSectionKeys) return 0
            val titleMatchIdx = if (pendingSectionTitle.isNotEmpty()) {
                findMatchingKeySectionIndex(
                    sectionTitle = pendingSectionTitle,
                    keySections = populatedKeySections,
                    minIndex = currentSectionIdx,
                )
            } else {
                null
            }
            if (titleMatchIdx != null) {
                currentSectionIdx = titleMatchIdx
            } else if (lastQuestionNumSeen != null && qNum < lastQuestionNumSeen!! && lastQuestionNumSeen!! >= 5) {
                if (currentSectionIdx + 1 < populatedKeySections.size) {
                    currentSectionIdx++
                }
            }
            pendingSectionTitle = ""
            return currentSectionIdx
        }

        fun promoteUnlabeledOptionsToStemIfNeeded(qObj: MutableParsedQuestion) {
            if (qObj.rawOptions.isEmpty() || qObj.usesExplicitOptionLabels) return
            if (qObj.rawOptions.any { it.isExplicitLabel || it.isBulletOrMarker }) return
            val promotedText = qObj.rawOptions.joinToString("\n") { it.text }
            qObj.qText = if (qObj.qText.isBlank()) promotedText else "${qObj.qText}\n$promotedText"
            qObj.stemLayouts.addAll(qObj.optionLayouts)
            qObj.rawOptions.clear()
            qObj.optionLayouts.clear()
            qObj.lastOptionPageIndex = null
            qObj.lastOptionWasInlineMulti = false
        }

        fun addExplicitOption(
            qObj: MutableParsedQuestion,
            rawPart: String,
            optLabelRaw: String,
            optBodyRaw: String,
            isBold: Boolean,
            layout: PdfLineLayout?,
        ) {
            val hasM = MARKER_START_REGEX.containsMatchIn(rawPart) || MARKER_END_REGEX.containsMatchIn(optBodyRaw)
            val cleanT = optBodyRaw.replace(MARKER_END_REGEX, "").trim()
            val labelIdx = normalizeAnswerLetter(optLabelRaw)?.let { LETTER_TO_INDEX[it] }
            qObj.rawOptions.add(
                RawOption(
                    text = cleanT,
                    isBold = isBold,
                    hasMarker = hasM,
                    labelIndex = labelIdx,
                    isExplicitLabel = true,
                    isBulletOrMarker = false,
                )
            )
            if (layout != null) {
                qObj.optionLayouts.add(layout)
                qObj.lastOptionPageIndex = layout.pageIndex
            }
        }

        fun reorderColumnarOptionsIfDistinct(qObj: MutableParsedQuestion) {
            if (!qObj.usesExplicitOptionLabels || qObj.rawOptions.size < 3) return
            val indices = qObj.rawOptions.map { it.labelIndex }
            if (indices.any { it == null }) return
            val nonNull = indices.filterNotNull()
            if (nonNull.toSet().size != nonNull.size) return
            var alreadyOrdered = true
            for (k in 1 until nonNull.size) {
                if (nonNull[k] < nonNull[k - 1]) {
                    alreadyOrdered = false
                    break
                }
            }
            if (!alreadyOrdered) {
                val sorted = qObj.rawOptions.sortedBy { it.labelIndex ?: Int.MAX_VALUE }
                qObj.rawOptions.clear()
                qObj.rawOptions.addAll(sorted)
            }
        }

        fun finalizeQuestion(qObj: MutableParsedQuestion?, nextQuestionFirstLayout: PdfLineLayout? = null) {
            if (qObj == null) return

            val visualRegion = resolveVisualRegionForQuestion(
                qObj = qObj,
                nextQuestionFirstLayout = nextQuestionFirstLayout,
                prevFinalizedLayouts = prevFinalizedLayouts,
                claimedRegions = claimedRegions,
                pageVisuals = pageVisuals,
                filteredPrimitives = filteredPrimitives,
            )
            if (visualRegion != null) {
                claimedRegions.add(visualRegion)
            }

            if (qObj.rawOptions.isEmpty() &&
                qObj.hasExplicitQuestionNumber &&
                qObj.qText.isNotBlank() &&
                visualRegion != null &&
                visualRegion.hasRasterImage
            ) {
                QuizEngine.VISUAL_PLACEHOLDER_OPTIONS.forEachIndexed { idx, label ->
                    qObj.rawOptions.add(
                        RawOption(
                            text = label,
                            isBold = false,
                            hasMarker = false,
                            labelIndex = idx,
                            isExplicitLabel = true,
                            isBulletOrMarker = false,
                        )
                    )
                }
                qObj.usesExplicitOptionLabels = true
                qObj.isVisualPlaceholder = true
            }

            if (qObj.rawOptions.size < 2) {
                val combinedLayouts = qObj.stemLayouts + qObj.optionLayouts
                if (combinedLayouts.isNotEmpty()) {
                    prevFinalizedLayouts = combinedLayouts
                }
                return
            }

            reorderColumnarOptionsIfDistinct(qObj)

            var detectedIdx = 0
            var hasConfirmedKey = false

            val keyLetter = if (useMultiSectionKeys) {
                populatedKeySections.getOrNull(qObj.sectionIdx)?.answers?.get(qObj.id)
            } else {
                flatAnswerKeyMap[qObj.id]
            }
            val mappedIdx = if (keyLetter != null) LETTER_TO_INDEX[keyLetter] else null
            if (mappedIdx != null && mappedIdx < qObj.rawOptions.size) {
                detectedIdx = mappedIdx
                hasConfirmedKey = true
            } else if (!qObj.isVisualPlaceholder) {
                when (rule) {
                    AnswerRule.BOLD -> {
                        val bIdx = qObj.rawOptions.indexOfFirst { it.isBold }
                        if (bIdx != -1) {
                            detectedIdx = bIdx
                            hasConfirmedKey = true
                        }
                    }
                    AnswerRule.MARKER -> {
                        val mIdx = qObj.rawOptions.indexOfFirst { it.hasMarker }
                        if (mIdx != -1) {
                            detectedIdx = mIdx
                            hasConfirmedKey = true
                        }
                    }
                    AnswerRule.AUTO -> {
                        val mIdx = qObj.rawOptions.indexOfFirst { it.hasMarker }
                        val boldCount = qObj.rawOptions.count { it.isBold }
                        val bIdx = qObj.rawOptions.indexOfFirst { it.isBold }
                        if (mIdx != -1) {
                            detectedIdx = mIdx
                            hasConfirmedKey = true
                        } else if (bIdx != -1 && boldCount == 1) {
                            detectedIdx = bIdx
                            hasConfirmedKey = true
                        }
                    }
                    AnswerRule.FIRST -> {
                        detectedIdx = 0
                        hasConfirmedKey = true
                    }
                }
            }

            val cleanOpts = qObj.rawOptions.map { it.text.trim() }
            val correctText = cleanOpts[detectedIdx]
            parsedQuestions.add(
                ParsedQuestion(
                    questionNumber = qObj.id,
                    category = title,
                    isExam = qObj.isExam,
                    questionText = qObj.qText.trim(),
                    allOptions = cleanOpts,
                    correctText = correctText,
                    hasConfirmedKey = hasConfirmedKey,
                    visualRegion = visualRegion,
                )
            )
            val combinedLayouts = qObj.stemLayouts + qObj.optionLayouts
            if (combinedLayouts.isNotEmpty()) {
                prevFinalizedLayouts = combinedLayouts
            }
        }

        for (entry in contentLines) {
            val line = entry.styled
            val lineLayout = entry.layout
            val txt = line.text
            if (TOC_DOT_LEADER_REGEX.containsMatchIn(txt)) continue
            if (DIFFICULTY_LABEL_REGEX.matches(txt)) continue
            if (BLANK_ANSWER_LINE_REGEX.matches(txt)) continue

            val inlineOptParts = txt.split(INLINE_OPTION_SPLIT_REGEX)
            val qMatch = QUESTION_START_REGEX.matchEntire(txt)
            val standaloneNumMatch = STANDALONE_QNUM_REGEX.matchEntire(txt)
            val optMatch = OPTION_START_REGEX.matchEntire(txt)

            // Detect inline or continuing numbered sub-list inside an open question (e.g., "1) MS Word 2) Winzip ..." or "4. burulmuş cüt 5. radiokanal")
            val subPairMatch = SUBITEM_LINE_PAIR_REGEX.matchEntire(txt)
            val subPairFirst = subPairMatch?.groupValues?.get(1)?.toIntOrNull()
            val subPairSecond = subPairMatch?.groupValues?.get(2)?.toIntOrNull()
            val isSubListInsideOpenQuestion = currentQ != null &&
                currentQ.rawOptions.isEmpty() &&
                optMatch == null &&
                (
                    (subPairFirst != null && subPairSecond != null && (subPairFirst == 1 || (currentQ.lastSubItemNum > 0 && subPairFirst == currentQ.lastSubItemNum + 1))) ||
                        (
                            qMatch != null &&
                                qMatch.groupValues[1].toIntOrNull()?.let { num ->
                                    (num == 1 && txt.contains("1)") && currentQ!!.qText.endsWith(":")) ||
                                        (currentQ!!.lastSubItemNum > 0 && num == currentQ!!.lastSubItemNum + 1)
                                } == true
                            )
                    )

            if (isSubListInsideOpenQuestion) {
                currentQ!!.qText = "${currentQ.qText}\n$txt"
                if (lineLayout != null) currentQ.stemLayouts.add(lineLayout)
                val maxSubOnLine = SUBITEM_SINGLE_TOKEN_REGEX.findAll(txt)
                    .mapNotNull { it.groupValues[1].toIntOrNull() }
                    .maxOrNull()
                if (maxSubOnLine != null) {
                    currentQ.lastSubItemNum = maxOf(currentQ.lastSubItemNum, maxSubOnLine)
                }
                continue
            }

            // First check missing punctuation after A in inline option row, e.g.:
            // "A söz, zəhmət B) zəhmət, saz C) söz, hörmət D) zəhmət, hörmət E) kəlam,söz"
            val missingPunctFirstOptMatch = if (currentQ != null &&
                !currentQ.usesExplicitOptionLabels &&
                optMatch == null &&
                inlineOptParts.size >= 2 &&
                inlineOptParts.drop(1).all { OPTION_START_REGEX.matches(it.trim()) }
            ) {
                val firstM = MISSING_PUNCT_FIRST_OPTION_REGEX.matchEntire(inlineOptParts[0].trim())
                val secondM = OPTION_START_REGEX.matchEntire(inlineOptParts[1].trim())
                val firstIdx = firstM?.groupValues?.get(1)?.let { normalizeAnswerLetter(it) }?.let { LETTER_TO_INDEX[it] }
                val secondIdx = secondM?.groupValues?.get(1)?.let { normalizeAnswerLetter(it) }?.let { LETTER_TO_INDEX[it] }
                if (firstM != null && firstIdx == 0 && secondIdx == 1) firstM else null
            } else {
                null
            }

            if (qMatch != null && optMatch == null) {
                finalizeQuestion(currentQ, nextQuestionFirstLayout = lineLayout)
                val qNum = qMatch.groupValues[1].toIntOrNull() ?: autoIdCounter++
                autoIdCounter = maxOf(autoIdCounter, qNum + 1)
                val secIdx = resolveSectionIndexForNewQuestion(qNum)
                lastQuestionNumSeen = qNum
                var qBody = qMatch.groupValues[2].trim()
                val qInlineParts = qBody.split(INLINE_OPTION_SPLIT_REGEX)
                val nextQ = MutableParsedQuestion(
                    id = qNum,
                    sectionIdx = secIdx,
                    qText = "",
                    isExam = false,
                    hasExplicitQuestionNumber = true,
                )
                if (pendingPreQuestionLayouts.isNotEmpty()) {
                    nextQ.stemLayouts.addAll(pendingPreQuestionLayouts)
                    pendingPreQuestionLayouts.clear()
                }
                if (qInlineParts.size >= 2 && OPTION_START_REGEX.matches(qInlineParts[1].trim())) {
                    qBody = qInlineParts[0].trim()
                    nextQ.usesExplicitOptionLabels = true
                    for (part in qInlineParts.drop(1)) {
                        val subM = OPTION_START_REGEX.matchEntire(part.trim()) ?: continue
                        addExplicitOption(
                            qObj = nextQ,
                            rawPart = part.trim(),
                            optLabelRaw = subM.groupValues[1],
                            optBodyRaw = subM.groupValues[2],
                            isBold = line.isBold,
                            layout = lineLayout,
                        )
                    }
                    nextQ.lastOptionWasInlineMulti = nextQ.rawOptions.size >= 2
                }
                val isStarred = STAR_PREFIX_REGEX.containsMatchIn(qBody) || STAR_SUFFIX_REGEX.containsMatchIn(qBody)
                nextQ.qText = qBody.replace(STAR_STRIP_REGEX, "").trim()
                nextQ.isExam = isStarred
                if (lineLayout != null) {
                    nextQ.stemLayouts.add(lineLayout)
                }
                currentQ = nextQ
            } else if (standaloneNumMatch != null && optMatch == null) {
                finalizeQuestion(currentQ, nextQuestionFirstLayout = lineLayout)
                val qNum = standaloneNumMatch.groupValues[1].toIntOrNull() ?: autoIdCounter++
                autoIdCounter = maxOf(autoIdCounter, qNum + 1)
                val secIdx = resolveSectionIndexForNewQuestion(qNum)
                lastQuestionNumSeen = qNum
                val nextQ = MutableParsedQuestion(
                    id = qNum,
                    sectionIdx = secIdx,
                    qText = "",
                    isExam = false,
                    hasExplicitQuestionNumber = true,
                )
                if (pendingPreQuestionLayouts.isNotEmpty()) {
                    nextQ.stemLayouts.addAll(pendingPreQuestionLayouts)
                    pendingPreQuestionLayouts.clear()
                }
                if (lineLayout != null) {
                    nextQ.stemLayouts.add(lineLayout)
                }
                currentQ = nextQ
            } else if (currentQ != null && missingPunctFirstOptMatch != null) {
                promoteUnlabeledOptionsToStemIfNeeded(currentQ)
                currentQ.usesExplicitOptionLabels = true
                addExplicitOption(
                    qObj = currentQ,
                    rawPart = inlineOptParts[0].trim(),
                    optLabelRaw = missingPunctFirstOptMatch.groupValues[1],
                    optBodyRaw = missingPunctFirstOptMatch.groupValues[2],
                    isBold = line.isBold,
                    layout = lineLayout,
                )
                for (part in inlineOptParts.drop(1)) {
                    val subM = OPTION_START_REGEX.matchEntire(part.trim()) ?: continue
                    addExplicitOption(
                        qObj = currentQ,
                        rawPart = part.trim(),
                        optLabelRaw = subM.groupValues[1],
                        optBodyRaw = subM.groupValues[2],
                        isBold = line.isBold,
                        layout = lineLayout,
                    )
                }
                currentQ.lastOptionWasInlineMulti = inlineOptParts.size > 1
            } else if (currentQ != null && optMatch != null) {
                promoteUnlabeledOptionsToStemIfNeeded(currentQ)
                currentQ.usesExplicitOptionLabels = true
                if (inlineOptParts.size > 1) {
                    var addedOnRow = 0
                    for (part in inlineOptParts) {
                        val subM = OPTION_START_REGEX.matchEntire(part.trim()) ?: continue
                        addExplicitOption(
                            qObj = currentQ,
                            rawPart = part.trim(),
                            optLabelRaw = subM.groupValues[1],
                            optBodyRaw = subM.groupValues[2],
                            isBold = line.isBold,
                            layout = lineLayout,
                        )
                        addedOnRow++
                    }
                    currentQ.lastOptionWasInlineMulti = addedOnRow >= 2
                } else {
                    addExplicitOption(
                        qObj = currentQ,
                        rawPart = txt,
                        optLabelRaw = optMatch.groupValues[1],
                        optBodyRaw = optMatch.groupValues[2],
                        isBold = line.isBold,
                        layout = lineLayout,
                    )
                    currentQ.lastOptionWasInlineMulti = false
                }
            } else if (currentQ != null && currentQ.rawOptions.isEmpty()) {
                if (lineLayout != null) currentQ.stemLayouts.add(lineLayout)
                if (currentQ.qText.isBlank()) {
                    val isStarred = STAR_PREFIX_REGEX.containsMatchIn(txt) || STAR_SUFFIX_REGEX.containsMatchIn(txt)
                    currentQ.qText = txt.replace(STAR_STRIP_REGEX, "").trim()
                    if (isStarred) currentQ.isExam = true
                } else {
                    val prevEndsQuestion = QUESTION_ENDING_REGEX.containsMatchIn(currentQ.qText)
                    if (prevEndsQuestion && txt.length < 250) {
                        val hasBullet = txt.startsWith("•") || BULLET_OPT_REGEX.matches(txt)
                        val hasM = MARKER_START_REGEX.containsMatchIn(txt) ||
                            txt.startsWith("•") ||
                            MARKER_END_REGEX.containsMatchIn(txt)
                        val cleanT = txt
                            .replace(BULLET_AND_MARKER_PREFIX_REGEX, "")
                            .replace(MARKER_END_REGEX, "")
                            .trim()
                        currentQ.rawOptions.add(
                            RawOption(
                                text = cleanT,
                                isBold = line.isBold,
                                hasMarker = hasM,
                                labelIndex = null,
                                isExplicitLabel = false,
                                isBulletOrMarker = hasBullet || MARKER_START_REGEX.containsMatchIn(txt),
                            )
                        )
                        if (lineLayout != null) {
                            currentQ.optionLayouts.add(lineLayout)
                            currentQ.lastOptionPageIndex = lineLayout.pageIndex
                        }
                    } else {
                        currentQ.qText = "${currentQ.qText} $txt"
                    }
                }
            } else if (currentQ != null && currentQ.rawOptions.isNotEmpty()) {
                val bulletM = BULLET_OPT_REGEX.matchEntire(txt)
                if (currentQ.usesExplicitOptionLabels && bulletM == null) {
                    val hasInlineRightOptions = inlineOptParts.size >= 2 &&
                        inlineOptParts.drop(1).all { OPTION_START_REGEX.matches(it.trim()) }
                    val crossedPageBoundary = lineLayout != null &&
                        currentQ.lastOptionPageIndex != null &&
                        lineLayout.pageIndex != currentQ.lastOptionPageIndex
                    val isFloatingNextQuestionFragment = !hasInlineRightOptions &&
                        currentQ.rawOptions.size >= 4 &&
                        txt.length <= 28 &&
                        !txt.contains(',') &&
                        (
                            (crossedPageBoundary && (txt.length <= 3 || (FLOATING_DIAGRAM_FRAGMENT_REGEX.matches(txt) && txt.any { it.isDigit() || it == '?' }))) ||
                                (currentQ.lastOptionWasInlineMulti && FLOATING_DIAGRAM_FRAGMENT_REGEX.matches(txt) && txt.any { it.isDigit() || it == '?' })
                            )

                    if (hasInlineRightOptions) {
                        val leftStemPart = inlineOptParts[0].trim()
                        if (leftStemPart.isNotEmpty()) {
                            currentQ.qText = if (currentQ.qText.isBlank()) leftStemPart else "${currentQ.qText}\n$leftStemPart"
                        }
                        if (lineLayout != null) {
                            currentQ.stemLayouts.add(lineLayout)
                        }
                        var addedOnRow = 0
                        for (part in inlineOptParts.drop(1)) {
                            val subM = OPTION_START_REGEX.matchEntire(part.trim()) ?: continue
                            addExplicitOption(
                                qObj = currentQ,
                                rawPart = part.trim(),
                                optLabelRaw = subM.groupValues[1],
                                optBodyRaw = subM.groupValues[2],
                                isBold = line.isBold,
                                layout = lineLayout,
                            )
                            addedOnRow++
                        }
                        currentQ.lastOptionWasInlineMulti = addedOnRow >= 2
                    } else if (isFloatingNextQuestionFragment) {
                        if (lineLayout != null) {
                            pendingPreQuestionLayouts.add(lineLayout)
                        }
                    } else if (line.isBold &&
                        useMultiSectionKeys &&
                        findMatchingKeySectionIndex(
                            sectionTitle = normalizeSectionTitle(txt),
                            keySections = populatedKeySections,
                            minIndex = currentSectionIdx + 1,
                        ) != null
                    ) {
                        finalizeQuestion(currentQ, nextQuestionFirstLayout = lineLayout)
                        currentQ = null
                        pendingSectionTitle = normalizeSectionTitle(txt)
                        pendingPreQuestionLayouts.clear()
                    } else {
                        // Wrapped continuation line of the previous labeled option
                        val lastOpt = currentQ.rawOptions.last()
                        val hasM = lastOpt.hasMarker || MARKER_END_REGEX.containsMatchIn(txt)
                        val cleanAppend = txt.replace(MARKER_END_REGEX, "").trim()
                        lastOpt.text = "${lastOpt.text} $cleanAppend".trim()
                        lastOpt.hasMarker = hasM
                        if (lineLayout != null) {
                            currentQ.optionLayouts.add(lineLayout)
                            currentQ.lastOptionPageIndex = lineLayout.pageIndex
                        }
                        currentQ.lastOptionWasInlineMulti = false
                    }
                } else if (currentQ.rawOptions.size < 5) {
                    val rawOptStr = bulletM?.groupValues?.get(1) ?: txt
                    val hasM = MARKER_START_REGEX.containsMatchIn(txt) || MARKER_END_REGEX.containsMatchIn(rawOptStr)
                    val cleanT = rawOptStr.replace(MARKER_END_REGEX, "").trim()
                    currentQ.rawOptions.add(
                        RawOption(
                            text = cleanT,
                            isBold = line.isBold,
                            hasMarker = hasM,
                            labelIndex = null,
                            isExplicitLabel = false,
                            isBulletOrMarker = bulletM != null || MARKER_START_REGEX.containsMatchIn(txt),
                        )
                    )
                    if (lineLayout != null) {
                        currentQ.optionLayouts.add(lineLayout)
                        currentQ.lastOptionPageIndex = lineLayout.pageIndex
                    }
                }
            } else if (currentQ == null && (txt.endsWith("?") || txt.endsWith(":"))) {
                val qNum = autoIdCounter++
                val secIdx = resolveSectionIndexForNewQuestion(qNum)
                val nextQ = MutableParsedQuestion(
                    id = qNum,
                    sectionIdx = secIdx,
                    qText = txt,
                    isExam = false,
                    hasExplicitQuestionNumber = false,
                )
                if (pendingPreQuestionLayouts.isNotEmpty()) {
                    nextQ.stemLayouts.addAll(pendingPreQuestionLayouts)
                    pendingPreQuestionLayouts.clear()
                }
                if (lineLayout != null) {
                    nextQ.stemLayouts.add(lineLayout)
                }
                currentQ = nextQ
            } else if (currentQ == null && line.isBold && txt.length in 4..120) {
                val normalized = normalizeSectionTitle(txt)
                if (normalized.isNotEmpty()) {
                    pendingSectionTitle = normalized
                }
                pendingPreQuestionLayouts.clear()
            }
        }

        finalizeQuestion(currentQ, nextQuestionFirstLayout = null)

        if (parsedQuestions.isEmpty()) {
            val sample = cleanLines.take(4).joinToString(" | ") { it.styled.text }.take(140)
            return Result.failure(
                IllegalArgumentException(
                    "Suallar tanınmadı. Oxunan başlanğıc: [$sample...]. Sualların '1. Sual?' və variantların 'A) ...' formatında olduğunu yoxlayın."
                )
            )
        }

        return Result.success(ParsedQuizResult(title = title, questions = parsedQuestions))
    }

    private fun resolveVisualRegionForQuestion(
        qObj: MutableParsedQuestion,
        nextQuestionFirstLayout: PdfLineLayout?,
        prevFinalizedLayouts: List<PdfLineLayout>,
        claimedRegions: List<PdfVisualRegion>,
        pageVisuals: Map<Int, PdfPageVisualData>,
        filteredPrimitives: Map<Int, List<PdfGraphicPrimitive>>,
    ): PdfVisualRegion? {
        if (qObj.stemLayouts.isEmpty() || pageVisuals.isEmpty()) return null

        val hasMathFormulaCues = qObj.qText.any { ch ->
            ch == '=' || ch == '+' || ch == '☻' || ch == '●' || ch == '■' || ch == 'Ꜩ'
        }

        val candidatePages = qObj.stemLayouts.map { it.pageIndex }.distinct()
        for (pageIdx in candidatePages) {
            val pageVisual = pageVisuals[pageIdx] ?: continue
            val prims = filteredPrimitives[pageIdx].orEmpty()
            if (prims.isEmpty()) continue

            val pageStem = qObj.stemLayouts.filter { it.pageIndex == pageIdx }
            if (pageStem.isEmpty()) continue
            val pageOpts = qObj.optionLayouts.filter { it.pageIndex == pageIdx }

            val colMinX = pageStem.minOf { it.colMinX }
            val colMaxX = pageStem.maxOf { it.colMaxX }
            val stemTop = pageStem.minOf { it.topY }
            val stemBottom = pageStem.maxOf { it.bottomY }

            val minOptTop = pageOpts.minOfOrNull { it.topY }
            val optionsStrictlyBelow = if (minOptTop != null) {
                minOptTop >= stemBottom - 4f && minOptTop > pageStem.first().bottomY + 6f
            } else {
                false
            }

            // When options sit beside the stem on the same rows (e.g. Q27 tabular column), skip visual crop
            // so answer options are never baked into a question image.
            if (pageOpts.isNotEmpty() && !optionsStrictlyBelow) {
                continue
            }

            val prevBottomOnSameCol = prevFinalizedLayouts
                .filter { prev ->
                    prev.pageIndex == pageIdx &&
                        prev.maxX >= colMinX - 8f &&
                        prev.minX <= colMaxX + 8f &&
                        prev.bottomY <= stemTop + 4f
                }
                .maxOfOrNull { it.bottomY }

            val pageW = pageVisual.displayWidth.coerceAtLeast(1f)
            val pageH = pageVisual.displayHeight.coerceAtLeast(1f)

            val prevClaimedBottom = claimedRegions
                .filter { cr ->
                    cr.pageIndex == pageIdx &&
                        (cr.rightNorm * pageW) >= colMinX - 8f &&
                        (cr.leftNorm * pageW) <= colMaxX + 8f &&
                        (cr.bottomNorm * pageH) <= stemTop + 14f
                }
                .maxOfOrNull { it.bottomNorm * pageH }

            val regionTopLimit = maxOf(
                prevBottomOnSameCol?.plus(2f) ?: 0f,
                prevClaimedBottom?.plus(2f) ?: 0f,
                (stemTop - 18f).coerceAtLeast(0f),
            )

            val regionBottomLimit = when {
                minOptTop != null -> (minOptTop - 3f).coerceAtLeast(stemBottom)
                nextQuestionFirstLayout != null &&
                    nextQuestionFirstLayout.pageIndex == pageIdx &&
                    nextQuestionFirstLayout.maxX >= colMinX - 8f &&
                    nextQuestionFirstLayout.minX <= colMaxX + 8f -> {
                    (nextQuestionFirstLayout.topY - 6f).coerceAtLeast(stemBottom + 10f)
                }
                else -> pageVisual.displayHeight * 0.94f
            }

            if (regionBottomLimit <= regionTopLimit + 6f) continue

            val primsInRegion = prims.filter { prim ->
                val overlapsHoriz = prim.right >= colMinX - 8f && prim.left <= colMaxX + 8f
                if (!overlapsHoriz) return@filter false
                if (prim.height <= 3f) {
                    prim.bottom >= regionTopLimit && prim.top <= regionBottomLimit
                } else {
                    val oTop = maxOf(prim.top, regionTopLimit)
                    val oBot = minOf(prim.bottom, regionBottomLimit)
                    val oH = (oBot - oTop).coerceAtLeast(0f)
                    oH >= prim.height * 0.5f
                }
            }

            if (!PdfVisualAnalyzer.hasSignificantVisualContent(
                    primitivesInRegion = primsInRegion,
                    optionsStartBelowRegion = optionsStrictlyBelow,
                    hasMathOrSpecialGlyphs = hasMathFormulaCues,
                )
            ) {
                continue
            }

            val hasRasterImage = primsInRegion.any {
                it.kind == PdfGraphicPrimitive.Kind.IMAGE && !it.isRotated && it.width >= 28f && it.height >= 22f
            }

            val rasterPrims = primsInRegion.filter {
                it.kind == PdfGraphicPrimitive.Kind.IMAGE && !it.isRotated && it.width >= 28f && it.height >= 22f
            }

            val cropLeft: Float
            val cropTop: Float
            val cropRight: Float
            val cropBottom: Float

            if (hasRasterImage && pageOpts.isEmpty() && rasterPrims.isNotEmpty()) {
                cropLeft = (rasterPrims.minOf { it.left } - 8f).coerceIn(0f, pageW)
                cropTop = (rasterPrims.minOf { it.top } - 8f).coerceIn(regionTopLimit, regionBottomLimit)
                cropRight = (rasterPrims.maxOf { it.right } + 8f).coerceIn(cropLeft + 4f, pageW)
                cropBottom = (rasterPrims.maxOf { it.bottom } + 8f).coerceIn(cropTop + 4f, regionBottomLimit)
            } else {
                val hasGeometryOrGrid = primsInRegion.any { it.kind == PdfGraphicPrimitive.Kind.STROKE_SHAPE } ||
                    primsInRegion.count { minOf(it.width, it.height) <= 3.5f && maxOf(it.width, it.height) >= 8f } >= 4

                if (!hasGeometryOrGrid) {
                    // Formula / stacked fraction block (e.g., Q7): frame full stem lines
                    cropLeft = (pageStem.minOf { it.minX } - 8f).coerceIn(0f, pageW)
                    cropTop = (stemTop - 8f).coerceIn(regionTopLimit, regionBottomLimit)
                    cropRight = (maxOf(pageStem.maxOf { it.maxX }, primsInRegion.maxOf { it.right }) + 10f)
                        .coerceIn(cropLeft + 4f, pageW)
                    cropBottom = (maxOf(stemBottom, primsInRegion.maxOf { it.bottom }) + 8f)
                        .coerceIn(cropTop + 4f, regionBottomLimit)
                } else {
                    val pMinX = primsInRegion.minOf { it.left }
                    val pMaxX = primsInRegion.maxOf { it.right }
                    val pMinY = primsInRegion.minOf { it.top }
                    val pMaxY = primsInRegion.maxOf { it.bottom }

                    val overlappingDiagramText = pageStem.filter { lineBox ->
                        lineBox.bottomY >= pMinY - 16f &&
                            lineBox.topY <= pMaxY + 20f &&
                            lineBox.maxX >= pMinX - 40f &&
                            lineBox.minX <= pMaxX + 40f
                    }

                    val combinedLeft = minOf(pMinX - 24f, overlappingDiagramText.minOfOrNull { it.minX - 10f } ?: pMinX)
                    val combinedRight = maxOf(pMaxX + 24f, overlappingDiagramText.maxOfOrNull { it.maxX + 10f } ?: pMaxX)
                    val combinedTop = minOf(pMinY - 14f, overlappingDiagramText.minOfOrNull { it.topY - 6f } ?: pMinY)
                    val combinedBottom = maxOf(pMaxY + 18f, overlappingDiagramText.maxOfOrNull { it.bottomY + 6f } ?: pMaxY)

                    cropLeft = combinedLeft.coerceIn((colMinX - 8f).coerceAtLeast(0f), pageW)
                    cropRight = combinedRight.coerceIn(cropLeft + 8f, (colMaxX + 8f).coerceAtMost(pageW))
                    cropTop = combinedTop.coerceIn(regionTopLimit, regionBottomLimit)
                    cropBottom = combinedBottom.coerceIn(cropTop + 8f, regionBottomLimit)
                }
            }

            if ((cropRight - cropLeft) >= 16f && (cropBottom - cropTop) >= 12f) {
                return PdfVisualRegion(
                    pageIndex = pageIdx,
                    leftNorm = (cropLeft / pageW).coerceIn(0f, 0.99f),
                    topNorm = (cropTop / pageH).coerceIn(0f, 0.99f),
                    rightNorm = (cropRight / pageW).coerceIn(0.01f, 1f),
                    bottomNorm = (cropBottom / pageH).coerceIn(0.01f, 1f),
                    hasRasterImage = hasRasterImage,
                )
            }
        }
        return null
    }

    private fun normalizeAnswerLetter(raw: String): String? {
        val upper = raw.trim().uppercase()
        return if (upper in LETTER_TO_INDEX) upper else null
    }

    private fun normalizeSectionTitle(raw: String): String =
        raw.lowercase()
            .replace(Regex("""^\d{1,3}\s*[\.\)]\s*"""), "")
            .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()

    private fun findMatchingKeySectionIndex(
        sectionTitle: String,
        keySections: List<MutableKeySection>,
        minIndex: Int,
    ): Int? {
        if (sectionTitle.isBlank()) return null
        val queryWords = sectionTitle.split(' ').filter { it.length >= 3 }.toSet()
        if (queryWords.isEmpty()) return null
        var bestIdx: Int? = null
        var bestScore = 0
        for (idx in minIndex until keySections.size) {
            val candidate = keySections[idx].title
            if (candidate.isBlank()) continue
            if (candidate == sectionTitle || candidate.contains(sectionTitle) || sectionTitle.contains(candidate)) {
                return idx
            }
            val candidateWords = candidate.split(' ').filter { it.length >= 3 }.toSet()
            val overlap = queryWords.intersect(candidateWords).size
            if (overlap >= 2 && overlap > bestScore) {
                bestScore = overlap
                bestIdx = idx
            }
        }
        return bestIdx
    }

    private class MutableKeySection(
        var title: String,
        val answers: MutableMap<Int, String> = mutableMapOf(),
    )

    private data class RawOption(
        var text: String,
        val isBold: Boolean,
        var hasMarker: Boolean,
        val labelIndex: Int? = null,
        val isExplicitLabel: Boolean = true,
        val isBulletOrMarker: Boolean = false,
    )

    private class MutableParsedQuestion(
        val id: Int,
        val sectionIdx: Int,
        var qText: String,
        var isExam: Boolean,
        val hasExplicitQuestionNumber: Boolean = true,
        var usesExplicitOptionLabels: Boolean = false,
        var lastSubItemNum: Int = 0,
        val rawOptions: MutableList<RawOption> = mutableListOf(),
        val stemLayouts: MutableList<PdfLineLayout> = mutableListOf(),
        val optionLayouts: MutableList<PdfLineLayout> = mutableListOf(),
        var lastOptionPageIndex: Int? = null,
        var lastOptionWasInlineMulti: Boolean = false,
        var isVisualPlaceholder: Boolean = false,
    )

    private class BoldAwarePdfStripper : PDFTextStripper() {
        private val rawPages = mutableListOf<List<PageLineEntry>>()
        private val currentPageItems = mutableListOf<PdfWordItem>()
        private var pageActive = false
        private var currentPageIndex = 0
        private var currentPageWidth = 595f
        private var currentPageHeight = 842f

        fun setCurrentPageContext(pageIndex: Int, pageWidth: Float, pageHeight: Float) {
            currentPageIndex = pageIndex
            currentPageWidth = pageWidth.coerceAtLeast(1f)
            currentPageHeight = pageHeight.coerceAtLeast(1f)
        }

        override fun startPage(page: com.tom_roush.pdfbox.pdmodel.PDPage) {
            super.startPage(page)
            currentPageItems.clear()
            pageActive = true
        }

        override fun writeString(text: String?, textPositions: MutableList<TextPosition>?) {
            if (textPositions.isNullOrEmpty()) return
            for (pos in textPositions) {
                val dirDeg = ((pos.dir % 360f) + 360f) % 360f
                val mod90 = dirDeg % 90f
                if (mod90 in 10f..80f) continue

                val ch = pos.unicode ?: continue
                val x = pos.xDirAdj
                val y = pos.yDirAdj
                val w = pos.widthDirAdj.coerceAtLeast(0f)
                val fontSize = pos.fontSizeInPt.takeIf { it > 0f } ?: 10f
                val fontName = pos.font?.name?.lowercase().orEmpty()
                val descriptor = pos.font?.fontDescriptor
                val isBold = fontName.contains("bold") ||
                    fontName.contains("black") ||
                    fontName.contains("heavy") ||
                    fontName.contains("semibold") ||
                    fontName.contains("demibold") ||
                    fontName.contains("bd") ||
                    (descriptor?.fontWeight ?: 0f) >= 600f ||
                    descriptor?.isForceBold == true

                currentPageItems.add(
                    PdfWordItem(
                        x = x,
                        y = y,
                        str = ch,
                        isBold = isBold,
                        width = w,
                        fontSize = fontSize,
                    )
                )
            }
        }

        override fun endPage(page: com.tom_roush.pdfbox.pdmodel.PDPage) {
            flushRowsToPageList()
            super.endPage(page)
        }

        fun flushCurrentPageIfNeeded(): Boolean {
            if (!pageActive && currentPageItems.isEmpty()) return false
            val hadItems = currentPageItems.isNotEmpty()
            flushRowsToPageList()
            return hadItems
        }

        private fun flushRowsToPageList() {
            pageActive = false
            if (currentPageItems.isEmpty()) return

            val pageItems = currentPageItems.toList()
            currentPageItems.clear()

            val fullRows = groupItemsIntoRows(pageItems)
            if (fullRows.isEmpty()) return
            val topPageY = fullRows.first().y
            val bottomPageY = fullRows.last().y

            val orderedRows = buildColumnAwareRows(pageItems, fullRows)
            val pageEntries = mutableListOf<PageLineEntry>()
            val lastOrderedIdx = orderedRows.lastIndex

            orderedRows.forEachIndexed { idx, row ->
                val cleanTxt = row.text
                if (cleanTxt.isNotEmpty()) {
                    val isEdge = abs(row.y - topPageY) <= 4.5f ||
                        abs(row.y - bottomPageY) <= 4.5f ||
                        idx == 0 ||
                        idx == lastOrderedIdx
                    if (!(isEdge && PAGE_NUMBER_REGEX.matches(cleanTxt))) {
                        pageEntries.add(
                            PageLineEntry(
                                line = StyledLine(text = cleanTxt, isBold = row.isBold),
                                layout = row.layout,
                                isEdgeRow = isEdge,
                            )
                        )
                    }
                }
            }
            if (pageEntries.isNotEmpty()) {
                rawPages.add(pageEntries)
            }
        }

        private fun buildColumnAwareRows(
            pageItems: List<PdfWordItem>,
            fullRows: List<PdfRow>,
        ): List<RenderedRow> {
            val splitInfo = detectVerticalSplit(pageItems, fullRows)
            if (splitInfo == null) {
                return renderColumnItems(pageItems, colMinX = 0f, colMaxX = currentPageWidth)
            }

            val spanningRows = splitInfo.spanningRowIndices.map { idx -> fullRows[idx] }
            val topSpanY = fullRows.filterIndexed { idx, _ -> idx !in splitInfo.spanningRowIndices }
                .minOfOrNull { it.y } ?: Float.MAX_VALUE
            val bottomSpanY = fullRows.filterIndexed { idx, _ -> idx !in splitInfo.spanningRowIndices }
                .maxOfOrNull { it.y } ?: Float.MIN_VALUE

            val spanningSet = splitInfo.spanningRowIndices
            val nonSpanningItems = mutableListOf<PdfWordItem>()
            fullRows.forEachIndexed { idx, row ->
                if (idx !in spanningSet) {
                    nonSpanningItems.addAll(row.items)
                }
            }

            val leftItems = nonSpanningItems.filter { (it.x + it.width / 2f) < splitInfo.splitX }
            val rightItems = nonSpanningItems.filter { (it.x + it.width / 2f) >= splitInfo.splitX }

            val leftRendered = renderColumnItems(leftItems, colMinX = 0f, colMaxX = splitInfo.splitX)
            val rightRendered = renderColumnItems(rightItems, colMinX = splitInfo.splitX, colMaxX = currentPageWidth)

            if (!isSemanticMultiColumnSplit(leftRendered, rightRendered, spanningRows.size)) {
                return renderColumnItems(pageItems, colMinX = 0f, colMaxX = currentPageWidth)
            }

            val topHeaders = spanningRows
                .filter { it.y <= topSpanY }
                .mapNotNull { renderRow(it, colMinX = 0f, colMaxX = currentPageWidth) }
            val bottomFooters = spanningRows
                .filter { it.y > topSpanY && it.y >= bottomSpanY }
                .mapNotNull { renderRow(it, colMinX = 0f, colMaxX = currentPageWidth) }

            return buildList {
                addAll(topHeaders)
                addAll(leftRendered)
                addAll(rightRendered)
                addAll(bottomFooters)
            }
        }

        private fun isSemanticMultiColumnSplit(
            leftRows: List<RenderedRow>,
            rightRows: List<RenderedRow>,
            spanningCount: Int,
        ): Boolean {
            if (leftRows.size < 2 || rightRows.size < 2) return false
            if (spanningCount > 2) return false

            val leftTexts = leftRows.map { it.text }
            val rightTexts = rightRows.map { it.text }

            // Never split a tabular numeric/letter answer-key page vertically by mistake
            val leftTabular = leftTexts.count { isTabularKeyRow(it) }
            val rightTabular = rightTexts.count { isTabularKeyRow(it) }
            if (leftTabular >= 2 && rightTabular >= 2) return false

            val rightHasQuestions = rightTexts.any {
                QUESTION_START_REGEX.matches(it) || STANDALONE_QNUM_REGEX.matches(it)
            }
            if (rightHasQuestions) return true

            // Also handle pages where column 1 ended with a question stem and column 2 starts with its options/continuation
            val rightHasSubstantialNonOptionLines = rightTexts.count {
                it.length >= 12 && !OPTION_START_REGEX.matches(it)
            } >= 2
            val leftHasQuestions = leftTexts.any {
                QUESTION_START_REGEX.matches(it) || STANDALONE_QNUM_REGEX.matches(it)
            }
            return leftHasQuestions && rightHasSubstantialNonOptionLines
        }

        private fun isTabularKeyRow(text: String): Boolean {
            val tokens = text.split(Regex("""\s+""")).filter { it.isNotBlank() }
            if (tokens.size < 2) return false
            return tokens.all { NUMBER_ROW_TOKEN_REGEX.matches(it) } ||
                tokens.all { LETTER_ROW_TOKEN_REGEX.matches(it) }
        }

        private fun detectVerticalSplit(
            pageItems: List<PdfWordItem>,
            fullRows: List<PdfRow>,
        ): VerticalSplitInfo? {
            val visible = pageItems.filter { it.str.isNotBlank() }
            if (visible.size < 12 || fullRows.size < 5) return null

            val minX = visible.minOf { it.x }
            val maxX = visible.maxOf { it.x + it.width }
            val span = maxX - minX
            if (span < 180f) return null

            // Build merged horizontal intervals per row so intra-line word spaces (~2-7pt) don't look like column gutters
            val rowIntervals = fullRows.map { row ->
                val sorted = row.items.filter { it.str.isNotBlank() }.sortedBy { it.x }
                val merged = mutableListOf<Pair<Float, Float>>()
                for (item in sorted) {
                    val s = item.x
                    val e = (item.x + item.width).coerceAtLeast(s + 1f)
                    if (merged.isEmpty()) {
                        merged.add(s to e)
                    } else {
                        val last = merged.last()
                        if (s - last.second <= 9.5f) {
                            merged[merged.lastIndex] = last.first to maxOf(last.second, e)
                        } else {
                            merged.add(s to e)
                        }
                    }
                }
                merged
            }

            val leftBound = minX + span * 0.25f
            val rightBound = maxX - span * 0.25f
            if (rightBound - leftBound < 20f) return null

            val maxAllowedCrossing = maxOf(1, (fullRows.size * 0.06f).toInt())

            fun findWidestGutter(crossingLimit: Int): Pair<Float, Float>? {
                var bestStart = -1f
                var bestEnd = -1f
                var curStart = -1f
                var x = leftBound
                while (x <= rightBound) {
                    var crossings = 0
                    for (intervals in rowIntervals) {
                        if (intervals.any { (s, e) -> x > s && x < e }) {
                            crossings++
                            if (crossings > crossingLimit) break
                        }
                    }
                    if (crossings <= crossingLimit) {
                        if (curStart < 0f) curStart = x
                        if (x - curStart > bestEnd - bestStart) {
                            bestStart = curStart
                            bestEnd = x
                        }
                    } else {
                        curStart = -1f
                    }
                    x += 2f
                }
                return if (bestStart >= 0f && (bestEnd - bestStart) >= 10f) {
                    bestStart to bestEnd
                } else null
            }

            val gutter = findWidestGutter(0) ?: findWidestGutter(maxAllowedCrossing) ?: return null
            val splitX = (gutter.first + gutter.second) / 2f

            val spanningIndices = mutableSetOf<Int>()
            rowIntervals.forEachIndexed { idx, intervals ->
                if (intervals.any { (s, e) -> splitX > s && splitX < e }) {
                    spanningIndices.add(idx)
                }
            }
            return VerticalSplitInfo(splitX = splitX, spanningRowIndices = spanningIndices)
        }

        private fun groupItemsIntoRows(items: List<PdfWordItem>): List<PdfRow> {
            if (items.isEmpty()) return emptyList()
            val sortedByY = items.sortedBy { it.y }
            val rows = mutableListOf<PdfRow>()
            for (item in sortedByY) {
                val existingRow = rows.lastOrNull { row ->
                    val threshold = maxOf(4.2f, maxOf(item.fontSize, row.dominantFontSize) * 0.48f)
                    abs(item.y - row.y) <= threshold
                }
                if (existingRow != null) {
                    existingRow.items.add(item)
                    if (item.str.isNotBlank() && item.fontSize > existingRow.dominantFontSize) {
                        existingRow.dominantFontSize = item.fontSize
                    }
                } else {
                    rows.add(
                        PdfRow(
                            y = item.y,
                            dominantFontSize = item.fontSize,
                            items = mutableListOf(item),
                        )
                    )
                }
            }
            return rows
        }

        private fun renderColumnItems(
            items: List<PdfWordItem>,
            colMinX: Float,
            colMaxX: Float,
        ): List<RenderedRow> {
            if (items.isEmpty()) return emptyList()
            val rows = groupItemsIntoRows(items).toMutableList()
            mergeStackedFractions(rows, colMinX, colMaxX)
            return rows.mapNotNull { renderRow(it, colMinX, colMaxX) }
        }

        private fun mergeStackedFractions(rows: MutableList<PdfRow>, colMinX: Float, colMaxX: Float) {
            var i = 0
            while (i + 2 < rows.size) {
                val rNum = rows[i]
                val rMid = rows[i + 1]
                val rDen = rows[i + 2]

                val numRendered = renderRow(rNum, colMinX, colMaxX)
                val denRendered = renderRow(rDen, colMinX, colMaxX)
                if (numRendered != null &&
                    denRendered != null &&
                    numRendered.text.matches(Regex("""^\d{1,3}$""")) &&
                    denRendered.text.matches(Regex("""^\d{1,3}$"""))
                ) {
                    val numItems = rNum.items.filter { it.str.isNotBlank() }
                    val denItems = rDen.items.filter { it.str.isNotBlank() }
                    val midItems = rMid.items.filter { it.str.isNotBlank() }

                    if (numItems.isNotEmpty() && denItems.isNotEmpty() && midItems.isNotEmpty()) {
                        val numMinX = numItems.minOf { it.x }
                        val numMaxX = numItems.maxOf { it.x + it.width }
                        val denMinX = denItems.minOf { it.x }
                        val denMaxX = denItems.maxOf { it.x + it.width }
                        val midMinX = midItems.minOf { it.x }

                        val alignedHoriz = abs((numMinX + numMaxX) / 2f - (denMinX + denMaxX) / 2f) <= 14f
                        val verticalFit = (rMid.y - rNum.y) in 1.5f..15f && (rDen.y - rNum.y) in 6f..25f
                        val sitsInsideMidLine = midMinX < numMinX - 14f

                        if (alignedHoriz && verticalFit && sitsInsideMidLine) {
                            rMid.items.add(
                                PdfWordItem(
                                    x = numMinX,
                                    y = rMid.y,
                                    str = "${numRendered.text}/${denRendered.text}",
                                    isBold = rMid.items.any { it.isBold },
                                    width = maxOf(numMaxX - numMinX, denMaxX - denMinX),
                                    fontSize = rMid.dominantFontSize,
                                )
                            )
                            rows.removeAt(i + 2)
                            rows.removeAt(i)
                            continue
                        }
                    }
                }
                i++
            }
        }

        private fun renderRow(row: PdfRow, colMinX: Float, colMaxX: Float): RenderedRow? {
            if (row.items.isEmpty()) return null
            val sortedItems = row.items.sortedBy { it.x }
            val sb = StringBuilder()
            var boldChars = 0
            var lastEndX: Float? = null
            for (it in sortedItems) {
                if (it.str.isBlank()) {
                    if (sb.isNotEmpty() && !sb.endsWith(" ")) {
                        sb.append(' ')
                    }
                    lastEndX = it.x + it.width
                    continue
                }
                val spaceThreshold = maxOf(1.5f, it.fontSize * 0.18f)
                if (lastEndX != null && (it.x - lastEndX) > spaceThreshold && !sb.endsWith(" ") && !it.str.startsWith(" ")) {
                    sb.append(' ')
                }
                sb.append(it.str)
                if (it.isBold) {
                    boldChars += it.str.trim().length
                }
                lastEndX = it.x + it.width
            }
            val cleanTxt = sb.toString().replace(Regex("""\s+"""), " ").trim()
            if (cleanTxt.isEmpty()) return null
            val isBold = boldChars > 0 && (boldChars.toFloat() / cleanTxt.length.toFloat()) >= 0.45f

            val visibleItems = sortedItems.filter { it.str.isNotBlank() }
            val minX = visibleItems.minOfOrNull { it.x } ?: colMinX
            val maxX = visibleItems.maxOfOrNull { it.x + it.width } ?: colMaxX
            val topY = visibleItems.minOfOrNull { it.y - maxOf(it.fontSize, 8f) } ?: row.y
            val bottomY = visibleItems.maxOfOrNull { it.y + maxOf(it.fontSize * 0.3f, 3f) } ?: row.y
            val layout = PdfLineLayout(
                pageIndex = currentPageIndex,
                minX = minX,
                maxX = maxX,
                topY = topY,
                bottomY = bottomY,
                pageWidth = currentPageWidth,
                pageHeight = currentPageHeight,
                colMinX = colMinX,
                colMaxX = colMaxX,
            )
            return RenderedRow(y = row.y, text = cleanTxt, isBold = isBold, layout = layout)
        }

        fun buildCleanLinesWithLayout(): List<StyledLineWithLayout> {
            val edgePatternCounts = mutableMapOf<String, Int>()
            for (page in rawPages) {
                val seenOnPage = mutableSetOf<String>()
                for (entry in page) {
                    if (entry.isEdgeRow) {
                        val sig = normalizeEdgeHeaderSignature(entry.line.text)
                        if (sig.isNotEmpty() && seenOnPage.add(sig)) {
                            edgePatternCounts[sig] = (edgePatternCounts[sig] ?: 0) + 1
                        }
                    }
                }
            }

            val result = mutableListOf<StyledLineWithLayout>()
            for (page in rawPages) {
                for (entry in page) {
                    if (entry.isEdgeRow) {
                        val sig = normalizeEdgeHeaderSignature(entry.line.text)
                        val repeatCount = edgePatternCounts[sig] ?: 0
                        if (repeatCount >= 3 && !QUESTION_START_REGEX.matches(entry.line.text) && !OPTION_START_REGEX.matches(entry.line.text)) {
                            continue
                        }
                    }
                    result.add(StyledLineWithLayout(styled = entry.line, layout = entry.layout))
                }
            }
            return result
        }

        private fun normalizeEdgeHeaderSignature(text: String): String =
            text.replace(Regex("""\d+"""), "#").replace(Regex("""\s+"""), " ").trim().lowercase()

        private data class VerticalSplitInfo(
            val splitX: Float,
            val spanningRowIndices: Set<Int>,
        )

        private data class RenderedRow(
            val y: Float,
            val text: String,
            val isBold: Boolean,
            val layout: PdfLineLayout,
        )

        private data class PageLineEntry(
            val line: StyledLine,
            val layout: PdfLineLayout,
            val isEdgeRow: Boolean,
        )

        private data class PdfWordItem(
            val x: Float,
            val y: Float,
            val str: String,
            val isBold: Boolean,
            val width: Float,
            val fontSize: Float,
        )

        private class PdfRow(
            val y: Float,
            var dominantFontSize: Float,
            val items: MutableList<PdfWordItem>,
        )
    }
}

