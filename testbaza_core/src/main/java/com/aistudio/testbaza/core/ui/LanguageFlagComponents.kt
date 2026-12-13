package com.aistudio.testbaza.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aistudio.testbaza.core.domain.TestBazaLanguage
import com.aistudio.testbaza.core.ui.theme.LocalTestBazaStrings
import com.aistudio.testbaza.core.ui.theme.LocalVipColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LanguageFlagBadge(
    language: TestBazaLanguage,
    modifier: Modifier = Modifier,
    width: Dp = 26.dp,
    height: Dp = 18.dp,
) {
    val vip = LocalVipColors.current
    Surface(
        modifier = modifier
            .width(width)
            .height(height),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(0.75.dp, vip.borderStrong),
        color = Color.Transparent,
    ) {
        Canvas(
            modifier = Modifier
                .width(width)
                .height(height)
                .clip(RoundedCornerShape(4.dp)),
        ) {
            val w = size.width
            val h = size.height
            when (language) {
                TestBazaLanguage.AZ -> {
                    val band = h / 3f
                    drawRect(Color(0xFF00B5E2), topLeft = Offset.Zero, size = Size(w, band))
                    drawRect(Color(0xFFEF3340), topLeft = Offset(0f, band), size = Size(w, band))
                    drawRect(Color(0xFF509E2F), topLeft = Offset(0f, band * 2f), size = Size(w, h - band * 2f))

                    val cx = w * 0.46f
                    val cy = h * 0.5f
                    val outerR = band * 0.36f
                    val innerR = band * 0.28f
                    drawCircle(Color.White, radius = outerR, center = Offset(cx, cy))
                    drawCircle(Color(0xFFEF3340), radius = innerR, center = Offset(cx + outerR * 0.25f, cy))

                    val starCenter = Offset(w * 0.56f, cy)
                    val starOuter = band * 0.19f
                    val starInner = band * 0.085f
                    val starPath = Path().apply {
                        for (i in 0 until 16) {
                            val r = if (i % 2 == 0) starOuter else starInner
                            val angle = -PI / 2.0 + i * (PI / 8.0)
                            val x = starCenter.x + (r * cos(angle)).toFloat()
                            val y = starCenter.y + (r * sin(angle)).toFloat()
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(starPath, color = Color.White)
                }

                TestBazaLanguage.EN -> {
                    drawRect(Color(0xFF012169), topLeft = Offset.Zero, size = Size(w, h))
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                        strokeWidth = h * 0.18f,
                        cap = StrokeCap.Square,
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w, 0f),
                        end = Offset(0f, h),
                        strokeWidth = h * 0.18f,
                        cap = StrokeCap.Square,
                    )
                    drawLine(
                        color = Color(0xFFC8102E),
                        start = Offset(0f, 0f),
                        end = Offset(w, h),
                        strokeWidth = h * 0.08f,
                    )
                    drawLine(
                        color = Color(0xFFC8102E),
                        start = Offset(w, 0f),
                        end = Offset(0f, h),
                        strokeWidth = h * 0.08f,
                    )
                    drawRect(Color.White, topLeft = Offset(0f, h * 0.36f), size = Size(w, h * 0.28f))
                    drawRect(Color.White, topLeft = Offset(w * 0.40f, 0f), size = Size(w * 0.20f, h))
                    drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.42f), size = Size(w, h * 0.16f))
                    drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.44f, 0f), size = Size(w * 0.12f, h))
                }

                TestBazaLanguage.RU -> {
                    val band = h / 3f
                    drawRect(Color.White, topLeft = Offset.Zero, size = Size(w, band))
                    drawRect(Color(0xFF0039A6), topLeft = Offset(0f, band), size = Size(w, band))
                    drawRect(Color(0xFFD52B1E), topLeft = Offset(0f, band * 2f), size = Size(w, h - band * 2f))
                }
            }
            drawRect(
                color = Color.Black.copy(alpha = 0.08f),
                style = Stroke(width = 1f),
            )
        }
    }
}

@Composable
fun TopBarFlagLanguageButton(
    selectedLanguage: TestBazaLanguage,
    onSelectLanguage: (TestBazaLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vip = LocalVipColors.current
    val s = LocalTestBazaStrings.current
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { expanded = true }
                .semantics { contentDescription = s.languageButtonCd }
                .testTag("header_language_flag_button"),
            shape = RoundedCornerShape(12.dp),
            color = vip.surfaceElevated,
            border = BorderStroke(1.dp, vip.border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                LanguageFlagBadge(
                    language = selectedLanguage,
                    width = 24.dp,
                    height = 17.dp,
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = s.languageButtonCd,
                    tint = vip.textSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = vip.surfaceElevated,
        ) {
            TestBazaLanguage.entries.forEach { lang ->
                val isSelected = lang == selectedLanguage
                DropdownMenuItem(
                    modifier = Modifier.testTag("header_language_option_${lang.code}"),
                    leadingIcon = {
                        LanguageFlagBadge(language = lang, width = 26.dp, height = 18.dp)
                    },
                    text = {
                        Text(
                            text = lang.nativeName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isSelected) vip.emerald else vip.textPrimary,
                        )
                    },
                    trailingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = vip.emerald,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else null,
                    onClick = {
                        expanded = false
                        onSelectLanguage(lang)
                    },
                )
            }
        }
    }
}
