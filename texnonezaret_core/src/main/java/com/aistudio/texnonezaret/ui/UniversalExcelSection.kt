package com.aistudio.texnonezaret.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.texnonezaret.domain.ExcelFileDocument
import com.aistudio.texnonezaret.domain.UniversalSearchHit
import com.aistudio.texnonezaret.ui.theme.LocalTexnoColors

private val universalPhoneRegex = Regex("""^\+?[\d\s\-()]{7,}$""")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UniversalExcelFilesCard(
    state: SearchUiState,
    localMessage: String?,
    onRequestAddExcelFiles: () -> Unit,
    onClearAllFiles: () -> Unit,
    onToggleManagedFilesExpanded: () -> Unit,
    onRemoveFile: (String) -> Unit,
    onToggleFileHasHeaders: (String, Boolean) -> Unit,
    onSetFileHeaderRowIndex: (String, Int) -> Unit,
    onToggleFileColumnSelection: (String, Int) -> Unit,
    onClearFileColumnSelection: (String) -> Unit,
) {
    val extra = LocalTexnoColors.current
    val totalRows = state.excelFiles.sumOf { it.dataRowCount }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extra.surface,
        border = BorderStroke(1.dp, if (extra.isVip) extra.brand.copy(alpha = 0.45f) else extra.line),
        shadowElevation = if (extra.isVip) 2.dp else 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = onRequestAddExcelFiles,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extra.brand,
                        contentColor = extra.brandInk,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("universal_add_excel_btn"),
                ) {
                    if (state.isLoadingFile) {
                        CircularProgressIndicator(
                            color = extra.brandInk,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Filled.TableChart,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Excel əlavə et", fontWeight = FontWeight.Bold)
                }

                Column(modifier = Modifier.weight(1f)) {
                    val infoText = if (state.excelFiles.isNotEmpty()) {
                        "${state.excelFiles.size} fayl · $totalRows sətir"
                    } else {
                        "Fayl seçilməyib"
                    }
                    Text(
                        text = infoText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (state.excelFiles.isNotEmpty()) extra.ink else extra.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("universal_loaded_count_text"),
                    )
                    Text(
                        text = if (state.excelFiles.isEmpty()) {
                            "Bir və ya bir neçə Excel / CSV faylı seçin"
                        } else {
                            "Başlıqlı və ya başlıqsız cədvəllər aktivdir"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (state.excelFiles.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearAllFiles,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, extra.line),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("universal_clear_files_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Hamısını təmizlə",
                            tint = extra.muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            val bannerMsg = state.fileError ?: localMessage ?: state.statusBanner
            if (!bannerMsg.isNullOrBlank()) {
                val isErr = state.fileError != null
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isErr) extra.badBg else extra.okBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = bannerMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isErr) extra.badText else extra.okText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            if (state.excelFiles.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleManagedFilesExpanded)
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("toggle_universal_files_btn"),
                ) {
                    Icon(
                        imageVector = if (state.managedFilesExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = extra.brand,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yüklənmiş fayllar və başlıqlar (${state.excelFiles.size})",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = extra.ink,
                    )
                }

                AnimatedVisibility(visible = state.managedFilesExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.excelFiles.forEach { doc ->
                            UniversalFileConfigCard(
                                doc = doc,
                                onRemoveFile = { onRemoveFile(doc.id) },
                                onToggleHasHeaders = { hasHeaders ->
                                    onToggleFileHasHeaders(doc.id, hasHeaders)
                                },
                                onSetHeaderRowIndex = { rowIdx ->
                                    onSetFileHeaderRowIndex(doc.id, rowIdx)
                                },
                                onToggleColumn = { colIdx ->
                                    onToggleFileColumnSelection(doc.id, colIdx)
                                },
                                onClearColumnSelection = {
                                    onClearFileColumnSelection(doc.id)
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UniversalFileConfigCard(
    doc: ExcelFileDocument,
    onRemoveFile: () -> Unit,
    onToggleHasHeaders: (Boolean) -> Unit,
    onSetHeaderRowIndex: (Int) -> Unit,
    onToggleColumn: (Int) -> Unit,
    onClearColumnSelection: () -> Unit,
) {
    val extra = LocalTexnoColors.current
    val columns = doc.availableColumnHeaders()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = extra.bg,
        border = BorderStroke(1.dp, extra.line),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("excel_file_card_${doc.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Description,
                        contentDescription = null,
                        tint = extra.brand,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = doc.fileName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = extra.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${doc.dataRowCount} sətir · ${doc.columnCount} sütun",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.muted,
                        )
                    }
                }
                IconButton(
                    onClick = onRemoveFile,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("remove_excel_file_${doc.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Faylı sil",
                        tint = extra.badText,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (doc.hasHeaderRow) "Başlıq sətri aktivdir" else "Başlıqsız cədvəl (Sütun/Sıra)",
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.ink,
                    )
                    Text(
                        text = if (doc.hasHeaderRow) {
                            "Axtarış nəticəsi seçilmiş başlıq adları ilə çıxacaq"
                        } else {
                            "Nəticə sütun və sıra nömrəsi ilə göstəriləcək"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                }
                Switch(
                    checked = doc.hasHeaderRow,
                    onCheckedChange = onToggleHasHeaders,
                    modifier = Modifier.testTag("switch_has_headers_${doc.id}"),
                )
            }

            if (doc.hasHeaderRow && doc.raw.size > 1) {
                val maxHeaderRowCandidate = minOf(5, doc.raw.size)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "Başlıq sətri:",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                    for (rIdx in 0 until maxHeaderRowCandidate) {
                        FilterChip(
                            selected = doc.headerRowIndex == rIdx,
                            onClick = { onSetHeaderRowIndex(rIdx) },
                            label = { Text("${rIdx + 1}-ci sətir") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extra.brand,
                                selectedLabelColor = extra.brandInk,
                            ),
                        )
                    }
                }
            }

            if (columns.isNotEmpty()) {
                Text(
                    text = if (doc.hasHeaderRow) "Axtarılacaq başlıqlar:" else "Axtarılacaq sütunlar:",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.muted,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = doc.selectedColumns.isEmpty(),
                        onClick = onClearColumnSelection,
                        label = { Text("Hamısı") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                    columns.forEach { col ->
                        val isSelected = col.columnIndex in doc.selectedColumns
                        FilterChip(
                            selected = isSelected,
                            onClick = { onToggleColumn(col.columnIndex) },
                            label = {
                                Text(
                                    text = col.displayChipLabel(),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extra.brand,
                                selectedLabelColor = extra.brandInk,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UniversalSearchControlsCard(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onLaunchVoiceSearch: () -> Unit,
    onSelectGlobalFileFilter: (String?) -> Unit,
    onSelectGlobalHeaderFilter: (String?) -> Unit,
) {
    val extra = LocalTexnoColors.current

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = state.universalQuery,
            onValueChange = onQueryChange,
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = extra.brand,
                )
            },
            trailingIcon = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (state.universalQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Təmizlə",
                            )
                        }
                    }
                    IconButton(
                        onClick = onLaunchVoiceSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("universal_voice_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Səslə axtar",
                            tint = extra.brand,
                        )
                    }
                }
            },
            placeholder = {
                Text("Axtarış üçün istənilən söz, ad və ya nömrə yazın...")
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = extra.surface,
                unfocusedContainerColor = extra.surface,
                focusedBorderColor = extra.brand,
                unfocusedBorderColor = if (extra.isVip) extra.brand.copy(alpha = 0.5f) else extra.line,
                focusedTextColor = extra.ink,
                unfocusedTextColor = extra.ink,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("universal_search_input"),
        )

        if (state.excelFiles.size > 1) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = state.activeFileFilterId == null,
                    onClick = { onSelectGlobalFileFilter(null) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("Bütün fayllar (${state.excelFiles.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = extra.brand,
                        selectedLabelColor = extra.brandInk,
                    ),
                )
                state.excelFiles.forEach { file ->
                    FilterChip(
                        selected = state.activeFileFilterId == file.id,
                        onClick = {
                            onSelectGlobalFileFilter(
                                if (state.activeFileFilterId == file.id) null else file.id
                            )
                        },
                        label = {
                            Text(
                                text = file.fileName,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                }
            }
        }

        if (state.availableGlobalHeaders.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    selected = state.activeHeaderFilter == null,
                    onClick = { onSelectGlobalHeaderFilter(null) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.ViewColumn,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text("Bütün başlıqlar") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = extra.brand,
                        selectedLabelColor = extra.brandInk,
                    ),
                )
                state.availableGlobalHeaders.forEach { title ->
                    val selected = state.activeHeaderFilter == title
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSelectGlobalHeaderFilter(if (selected) null else title)
                        },
                        label = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
fun UniversalSearchHitCard(
    hit: UniversalSearchHit,
    onCallPhone: (String) -> Unit,
    onCopiedNotice: (String) -> Unit,
) {
    val extra = LocalTexnoColors.current
    val clipboard = LocalClipboardManager.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extra.surface,
        border = BorderStroke(1.dp, if (extra.isVip) extra.brand.copy(alpha = 0.45f) else extra.line),
        shadowElevation = if (extra.isVip) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("universal_hit_${hit.fileId}_${hit.rowNumber1Based}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            // File & row number pills
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extra.bg,
                        border = BorderStroke(1.dp, extra.line),
                    ) {
                        Text(
                            text = hit.fileName,
                            style = MaterialTheme.typography.labelMedium,
                            color = extra.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extra.brand.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = "${hit.rowNumber1Based}-ci sıra",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = extra.brand,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                IconButton(
                    onClick = {
                        val summary = hit.matchedCells.joinToString("\n") { m ->
                            "${m.locationLabel()} · ${hit.rowNumber1Based}-ci sıra: ${m.value}"
                        }
                        clipboard.setText(AnnotatedString(summary))
                        onCopiedNotice("Nəticə kopyalandı.")
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "Nəticəni kopyala",
                        tint = extra.muted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Highlighted matched header OR column/row coordinate boxes
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                hit.matchedCells.forEach { match ->
                    Surface(
                        onClick = {
                            clipboard.setText(AnnotatedString(match.value))
                            onCopiedNotice("“${match.value}” kopyalandı.")
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = extra.okBg,
                        border = BorderStroke(1.dp, extra.brand.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            val badgeText = if (!match.headerTitle.isNullOrBlank()) {
                                "Başlıq: ${match.headerTitle}  ·  Sütun ${match.columnLetter} (${match.columnNumber1Based})  ·  ${hit.rowNumber1Based}-ci sıra"
                            } else {
                                "Başlıqsız  ·  ${match.columnNumber1Based}-ci sütun (${match.columnLetter})  ·  ${hit.rowNumber1Based}-ci sıra"
                            }
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.okText,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = match.value,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = extra.ink,
                            )
                        }
                    }
                }
            }

            if (hit.allCells.isNotEmpty()) {
                HorizontalDivider(color = extra.line, thickness = 1.dp)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    hit.allCells.forEach { cell ->
                        val label = if (!cell.headerTitle.isNullOrBlank()) {
                            cell.headerTitle
                        } else {
                            "${cell.columnNumber1Based}-ci sütun (${cell.columnLetter})"
                        }
                        val displayVal = cell.value.ifBlank { "—" }
                        val isPhone = universalPhoneRegex.matches(cell.value.trim())

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (cell.isMatched) FontWeight.Bold else FontWeight.Normal,
                                color = if (cell.isMatched) extra.brand else extra.muted,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(126.dp),
                            )
                            if (isPhone) {
                                Surface(
                                    onClick = { onCallPhone(cell.value) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = extra.okBg.copy(alpha = 0.65f),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Phone,
                                            contentDescription = "Zəng et",
                                            tint = extra.brand,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = displayVal,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = extra.brand,
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = displayVal,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (cell.isMatched) FontWeight.Bold else FontWeight.Medium,
                                    color = extra.ink,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
