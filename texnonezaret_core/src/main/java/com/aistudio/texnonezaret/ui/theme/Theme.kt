package com.aistudio.texnonezaret.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aistudio.texnonezaret.data.ThemeMode

@Immutable
data class TexnoColors(
    val bg: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val line: Color,
    val brand: Color,
    val brandInk: Color,
    val plateBg: Color,
    val plateLine: Color,
    val okText: Color,
    val okBg: Color,
    val warnText: Color,
    val warnBg: Color,
    val badText: Color,
    val badBg: Color,
    val isVip: Boolean = false,
)

private val LightTexnoColors = TexnoColors(
    bg = Color(0xFFEEF0E6),
    surface = Color(0xFFFBFBF6),
    ink = Color(0xFF1D2A1C),
    muted = Color(0xFF5B6A56),
    line = Color(0xFFC9CFBA),
    brand = Color(0xFF2F5D34),
    brandInk = Color(0xFFFFFFFF),
    plateBg = Color(0xFFFFFFFF),
    plateLine = Color(0xFF1F3B8A),
    okText = Color(0xFF1D6B34),
    okBg = Color(0xFFDCEFD9),
    warnText = Color(0xFF7A5200),
    warnBg = Color(0xFFFBE9B4),
    badText = Color(0xFFA3201A),
    badBg = Color(0xFFF8D9D5),
)

private val DarkTexnoColors = TexnoColors(
    bg = Color(0xFF151B14),
    surface = Color(0xFF1E271D),
    ink = Color(0xFFE8EDDF),
    muted = Color(0xFF9FAE98),
    line = Color(0xFF364233),
    brand = Color(0xFF7FC287),
    brandInk = Color(0xFF10200F),
    plateBg = Color(0xFFF4F4EE),
    plateLine = Color(0xFF7D9CF0),
    okText = Color(0xFF8FD69B),
    okBg = Color(0xFF1F3A24),
    warnText = Color(0xFFF1CA6A),
    warnBg = Color(0xFF40320F),
    badText = Color(0xFFF2A49E),
    badBg = Color(0xFF46201D),
)

private val LightVipColors = TexnoColors(
    bg = Color(0xFFF4F1EA),
    surface = Color(0xFFFFFDF9),
    ink = Color(0xFF13161F),
    muted = Color(0xFF606470),
    line = Color(0xFFDDD3BC),
    brand = Color(0xFF9C7516),
    brandInk = Color(0xFFFFFFFF),
    plateBg = Color(0xFFFFFFFF),
    plateLine = Color(0xFF9C7516),
    okText = Color(0xFF1E6B47),
    okBg = Color(0xFFDFF3E8),
    warnText = Color(0xFF7C5600),
    warnBg = Color(0xFFFBF0CC),
    badText = Color(0xFFA62626),
    badBg = Color(0xFFFADDDD),
    isVip = true,
)

private val DarkVipColors = TexnoColors(
    bg = Color(0xFF0B0D13),
    surface = Color(0xFF151923),
    ink = Color(0xFFF5F1E6),
    muted = Color(0xFF9CA2B2),
    line = Color(0xFF2D303C),
    brand = Color(0xFFD4AF37),
    brandInk = Color(0xFF12141B),
    plateBg = Color(0xFF1B202D),
    plateLine = Color(0xFFD4AF37),
    okText = Color(0xFF7ADCA7),
    okBg = Color(0xFF142D23),
    warnText = Color(0xFFF1CA6A),
    warnBg = Color(0xFF332811),
    badText = Color(0xFFF29B9B),
    badBg = Color(0xFF3A1B1D),
    isVip = true,
)

val LocalTexnoColors = staticCompositionLocalOf { LightTexnoColors }

private val LightColorScheme = lightColorScheme(
    primary = LightTexnoColors.brand,
    onPrimary = LightTexnoColors.brandInk,
    secondary = LightTexnoColors.plateLine,
    onSecondary = Color.White,
    background = LightTexnoColors.bg,
    onBackground = LightTexnoColors.ink,
    surface = LightTexnoColors.surface,
    onSurface = LightTexnoColors.ink,
    surfaceVariant = Color(0xFFE6EAD9),
    onSurfaceVariant = LightTexnoColors.muted,
    outline = LightTexnoColors.line,
    error = LightTexnoColors.badText,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTexnoColors.brand,
    onPrimary = DarkTexnoColors.brandInk,
    secondary = DarkTexnoColors.plateLine,
    onSecondary = Color(0xFF0A1430),
    background = DarkTexnoColors.bg,
    onBackground = DarkTexnoColors.ink,
    surface = DarkTexnoColors.surface,
    onSurface = DarkTexnoColors.ink,
    surfaceVariant = Color(0xFF283326),
    onSurfaceVariant = DarkTexnoColors.muted,
    outline = DarkTexnoColors.line,
    error = DarkTexnoColors.badText,
    onError = Color(0xFF2C0B09),
)

private val LightVipColorScheme = lightColorScheme(
    primary = LightVipColors.brand,
    onPrimary = LightVipColors.brandInk,
    secondary = Color(0xFF263044),
    onSecondary = Color.White,
    background = LightVipColors.bg,
    onBackground = LightVipColors.ink,
    surface = LightVipColors.surface,
    onSurface = LightVipColors.ink,
    surfaceVariant = Color(0xFFEDE7D8),
    onSurfaceVariant = LightVipColors.muted,
    outline = LightVipColors.line,
    error = LightVipColors.badText,
    onError = Color.White,
)

private val DarkVipColorScheme = darkColorScheme(
    primary = DarkVipColors.brand,
    onPrimary = DarkVipColors.brandInk,
    secondary = Color(0xFFE5C76B),
    onSecondary = Color(0xFF14161F),
    background = DarkVipColors.bg,
    onBackground = DarkVipColors.ink,
    surface = DarkVipColors.surface,
    onSurface = DarkVipColors.ink,
    surfaceVariant = Color(0xFF1D2230),
    onSurfaceVariant = DarkVipColors.muted,
    outline = DarkVipColors.line,
    error = DarkVipColors.badText,
    onError = Color(0xFF2C0B09),
)

private val TexnoTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    ),
)

@Composable
fun TexnonezaretTheme(
    themeMode: ThemeMode,
    useVipTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val extra = if (useVipTheme) {
        if (dark) DarkVipColors else LightVipColors
    } else {
        if (dark) DarkTexnoColors else LightTexnoColors
    }
    val scheme = if (useVipTheme) {
        if (dark) DarkVipColorScheme else LightVipColorScheme
    } else {
        if (dark) DarkColorScheme else LightColorScheme
    }

    CompositionLocalProvider(LocalTexnoColors provides extra) {
        MaterialTheme(
            colorScheme = scheme,
            typography = TexnoTypography,
            content = content,
        )
    }
}
