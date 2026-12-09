package com.aistudio.texnonezaret.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.texnonezaret.data.PhotoStampConfig
import com.aistudio.texnonezaret.data.TntPhotoWatermarkFormatter
import com.aistudio.texnonezaret.ui.theme.LocalTexnoColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoStampSettingsDialog(
    initialConfig: PhotoStampConfig,
    brandBadge: String,
    onSave: (PhotoStampConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    val extra = LocalTexnoColors.current
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }

    val previewSegments = remember(draft, brandBadge) {
        val sampleNote = if (draft.showCustomNote) {
            draft.defaultCustomNote.trim().ifBlank { "Qeyd nümunəsi" }
        } else {
            ""
        }
        TntPhotoWatermarkFormatter.buildPreviewSegments(
            stampConfig = draft,
            badgeText = brandBadge,
            timestampText = "09/12/2026 14:35:08",
            coordinatesStripText = "40.40926, 49.86709",
            customNote = sampleNote,
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.PhotoCamera,
                contentDescription = null,
                tint = extra.brand,
                modifier = Modifier.size(28.dp),
            )
        },
        title = {
            Text(
                text = "Şəkil alt yazısı ayarları",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "Çəkilən və əlavə edilən şəkillərin aşağı zolağında hansı məlumatların yazılacağını seçin:",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.muted,
                )

                // Live dark strip preview
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0A0C10),
                    border = BorderStroke(1.dp, extra.brand.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stamp_preview_bar"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "Şəkil alt zolağı önbaxışı",
                            fontSize = 10.sp,
                            color = Color(0xFF9BA3B4),
                        )
                        if (previewSegments.isEmpty()) {
                            Text(
                                text = "Alt yazı söndürülüb — şəkil təmiz saxlanacaq",
                                fontSize = 12.sp,
                                color = Color(0xFFD4AF37),
                                fontWeight = FontWeight.Medium,
                            )
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                previewSegments.forEachIndexed { idx, seg ->
                                    val isBadge = draft.showBadge && idx == previewSegments.lastIndex
                                    Text(
                                        text = seg,
                                        color = if (isBadge) Color(0xFFD4AF37) else Color.White,
                                        fontFamily = if (!isBadge) FontFamily.Monospace else FontFamily.SansSerif,
                                        fontWeight = if (isBadge) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(end = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick presets
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val allOn = draft.showDate && draft.showTime && draft.showCoordinates && draft.showCustomNote && draft.showBadge
                    val timeOnly = !draft.showDate && draft.showTime && !draft.showCoordinates && !draft.showCustomNote && !draft.showBadge
                    val dateAndTime = draft.showDate && draft.showTime && !draft.showCoordinates && !draft.showCustomNote && !draft.showBadge
                    val clean = !draft.hasAnyBottomStamp

                    FilterChip(
                        selected = allOn,
                        onClick = {
                            draft = draft.copy(
                                showDate = true,
                                showTime = true,
                                showCoordinates = true,
                                showCustomNote = true,
                                showBadge = true,
                            )
                        },
                        label = { Text("Tam damğa", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                    FilterChip(
                        selected = timeOnly,
                        onClick = {
                            draft = draft.copy(
                                showDate = false,
                                showTime = true,
                                showCoordinates = false,
                                showCustomNote = false,
                                showBadge = false,
                            )
                        },
                        label = { Text("Yalnız saat", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                    FilterChip(
                        selected = dateAndTime,
                        onClick = {
                            draft = draft.copy(
                                showDate = true,
                                showTime = true,
                                showCoordinates = false,
                                showCustomNote = false,
                                showBadge = false,
                            )
                        },
                        label = { Text("Tarix + Saat", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                    FilterChip(
                        selected = clean,
                        onClick = {
                            draft = draft.copy(
                                showDate = false,
                                showTime = false,
                                showCoordinates = false,
                                showCustomNote = false,
                                showBadge = false,
                            )
                        },
                        label = { Text("Damğasız", style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = extra.brand,
                            selectedLabelColor = extra.brandInk,
                        ),
                    )
                }

                StampToggleRow(
                    icon = Icons.Filled.Today,
                    title = "Tarix (gg/aa/iiii)",
                    subtitle = "Çəkiliş günü, ay və il",
                    checked = draft.showDate,
                    onCheckedChange = { draft = draft.copy(showDate = it) },
                    testTag = "stamp_toggle_date",
                )
                StampToggleRow(
                    icon = Icons.Filled.Schedule,
                    title = "Dəqiq saat (ss:dd:sn)",
                    subtitle = "Şəklin çəkildiyi vaxt",
                    checked = draft.showTime,
                    onCheckedChange = { draft = draft.copy(showTime = it) },
                    testTag = "stamp_toggle_time",
                )
                StampToggleRow(
                    icon = Icons.Filled.LocationOn,
                    title = "GPS koordinatları",
                    subtitle = "Enlik və uzunluq dəqiq koordinatları",
                    checked = draft.showCoordinates,
                    onCheckedChange = { draft = draft.copy(showCoordinates = it) },
                    testTag = "stamp_toggle_coords",
                )
                StampToggleRow(
                    icon = Icons.Filled.EditNote,
                    title = "Əlavə qeyd / etiket",
                    subtitle = "Axtarışdan və ya standart qeyddən gələn yazı",
                    checked = draft.showCustomNote,
                    onCheckedChange = { draft = draft.copy(showCustomNote = it) },
                    testTag = "stamp_toggle_note",
                )
                StampToggleRow(
                    icon = Icons.Filled.Shield,
                    title = "Tətbiq nişanı ($brandBadge)",
                    subtitle = "Alt zolağın sağ küncündə nişan",
                    checked = draft.showBadge,
                    onCheckedChange = { draft = draft.copy(showBadge = it) },
                    testTag = "stamp_toggle_badge",
                )

                if (draft.showCustomNote) {
                    OutlinedTextField(
                        value = draft.defaultCustomNote,
                        onValueChange = { incoming ->
                            draft = draft.copy(defaultCustomNote = incoming.take(64))
                        },
                        label = { Text("Standart alt qeyd (istəyə bağlı)") },
                        placeholder = { Text("Məs: Anbar №2 və ya Müfəttiş adı") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = extra.brand,
                            unfocusedBorderColor = extra.line,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stamp_default_note_input"),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = extra.brand,
                    contentColor = extra.brandInk,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("stamp_save_btn"),
            ) {
                Text("Yadda saxla")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("Ləğv et")
            }
        },
    )
}

@Composable
private fun StampToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val extra = LocalTexnoColors.current
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(10.dp),
        color = extra.bg,
        border = BorderStroke(1.dp, if (checked) extra.brand.copy(alpha = 0.55f) else extra.line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) extra.brand else extra.muted,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = extra.ink,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}
