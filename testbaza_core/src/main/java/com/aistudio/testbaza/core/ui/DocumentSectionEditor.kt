package com.aistudio.testbaza.core.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aistudio.testbaza.core.domain.QuizBank
import com.aistudio.testbaza.core.domain.QuizEngine
import com.aistudio.testbaza.core.domain.QuizQuestion
import com.aistudio.testbaza.core.ui.theme.LocalTestBazaStrings
import com.aistudio.testbaza.core.ui.theme.LocalVipColors

@Composable
fun EditModeChoiceDialog(
    question: QuizQuestion,
    onEditInApp: () -> Unit,
    onEditInDocument: () -> Unit,
    onDismiss: () -> Unit,
) {
    val vip = LocalVipColors.current
    val s = LocalTestBazaStrings.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = vip.surface,
            border = BorderStroke(1.2.dp, vip.goldBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${s.questionWord} #${question.questionNumber} — ${s.editChoiceTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            color = vip.gold,
                        )
                        Text(
                            text = s.editChoiceSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = vip.textSecondary,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("edit_choice_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = s.closeCd,
                            tint = vip.textSecondary,
                        )
                    }
                }

                EditChoiceOptionCard(
                    icon = Icons.Default.Edit,
                    title = s.editInAppTitle,
                    subtitle = s.editInAppSubtitle,
                    accent = vip.emerald,
                    bgColor = vip.emeraldSoft,
                    borderColor = vip.emeraldBorder,
                    testTag = "edit_choice_in_app_button",
                    onClick = {
                        onDismiss()
                        onEditInApp()
                    },
                )

                EditChoiceOptionCard(
                    icon = Icons.Default.Description,
                    title = s.editInDocTitle,
                    subtitle = s.editInDocSubtitle,
                    accent = vip.gold,
                    bgColor = vip.goldSoft,
                    borderColor = vip.goldBorder,
                    testTag = "edit_choice_in_doc_button",
                    onClick = {
                        onDismiss()
                        onEditInDocument()
                    },
                )
            }
        }
    }
}

@Composable
private fun EditChoiceOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    bgColor: Color,
    borderColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    val vip = LocalVipColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = vip.textPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = vip.textSecondary,
                )
            }
        }
    }
}

@Composable
fun DocumentSectionEditorDialog(
    question: QuizQuestion,
    allQuestions: List<QuizQuestion>,
    activeBank: QuizBank?,
    onApplySectionEdit: (String) -> Unit,
    onApplyFullDocumentEdit: (String) -> Unit,
    onReloadFromSourceFile: () -> Unit,
    onShowError: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val vip = LocalVipColors.current
    val s = LocalTestBazaStrings.current
    val context = LocalContext.current

    var editFullDocument by remember { mutableStateOf(false) }
    var sectionText by remember(question.rowId) {
        mutableStateOf(QuizEngine.formatQuestionAsDocumentText(question))
    }
    var fullText by remember(activeBank?.id, allQuestions.size) {
        mutableStateOf(QuizEngine.formatBankAsDocumentText(allQuestions))
    }

    val hasSourceFile = !activeBank?.sourceUri.isNullOrBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = vip.surface,
                border = BorderStroke(1.2.dp, vip.goldBorder),
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${s.docEditorTitle} — #${question.questionNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                color = vip.gold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = activeBank?.title ?: s.appTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = vip.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("doc_editor_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = s.closeCd,
                                tint = vip.textSecondary,
                            )
                        }
                    }

                    if (hasSourceFile) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val rawUri = activeBank?.sourceUri ?: return@OutlinedButton
                                    val uri = Uri.parse(rawUri)
                                    val mime = activeBank.sourceMimeType?.takeIf { it.isNotBlank() }
                                    val editIntent = Intent(Intent.ACTION_EDIT).apply {
                                        if (mime != null) setDataAndType(uri, mime) else data = uri
                                        addFlags(
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                        )
                                    }
                                    val opened = runCatching { context.startActivity(editIntent) }.isSuccess
                                    if (!opened) {
                                        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                            if (mime != null) setDataAndType(uri, mime) else data = uri
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        val viewed = runCatching { context.startActivity(viewIntent) }.isSuccess
                                        if (!viewed) {
                                            onShowError(s.docEditorNoExternalApp)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("doc_editor_open_external_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, vip.goldBorder),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.OpenInNew,
                                    contentDescription = s.docEditorOpenFileButton,
                                    tint = vip.gold,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = s.docEditorOpenFileButton,
                                    color = vip.gold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onReloadFromSourceFile()
                                },
                                modifier = Modifier
                                    .weight(0.9f)
                                    .heightIn(min = 48.dp)
                                    .testTag("doc_editor_reload_file_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, vip.emeraldBorder),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = s.docEditorReloadFileButton,
                                    tint = vip.emerald,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    text = s.docEditorReloadFileButton,
                                    color = vip.emerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Text(
                            text = s.docEditorNoFileLinked,
                            style = MaterialTheme.typography.bodySmall,
                            color = vip.textSecondary,
                        )
                    }

                    HorizontalDivider(color = vip.border)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilterChip(
                            selected = !editFullDocument,
                            onClick = { editFullDocument = false },
                            label = { Text("${s.docEditorSelectedTab} (#${question.questionNumber})") },
                            modifier = Modifier.testTag("doc_editor_tab_section"),
                        )
                        FilterChip(
                            selected = editFullDocument,
                            onClick = { editFullDocument = true },
                            label = { Text("${s.docEditorFullTab} (${allQuestions.size})") },
                            modifier = Modifier.testTag("doc_editor_tab_full"),
                        )
                    }

                    Text(
                        text = if (editFullDocument) s.docEditorFullHint else s.docEditorSectionHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = vip.gold,
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .heightIn(min = 220.dp, max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        OutlinedTextField(
                            value = if (editFullDocument) fullText else sectionText,
                            onValueChange = { updated ->
                                if (editFullDocument) fullText = updated else sectionText = updated
                            },
                            shape = RoundedCornerShape(14.dp),
                            minLines = 7,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 210.dp)
                                .testTag("doc_editor_text_input"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, vip.borderStrong),
                        ) {
                            Text(s.cancelAction)
                        }

                        Button(
                            onClick = {
                                if (editFullDocument) {
                                    onApplyFullDocumentEdit(fullText)
                                } else {
                                    onApplySectionEdit(sectionText)
                                }
                                onDismiss()
                            },
                            enabled = if (editFullDocument) fullText.isNotBlank() else sectionText.isNotBlank(),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 48.dp)
                                .testTag("doc_editor_save_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = vip.emerald,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = s.docEditorSaveButton,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(
                                text = s.docEditorSaveButton,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
