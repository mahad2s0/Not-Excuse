package com.notexcuse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val NotoSansBengaliFontFamily = FontFamily(
    Font(R.font.noto_sans_bengali, FontWeight.Normal)
)

object NeColors {
    val Background = Color(0xFF0A0E17)
    val Surface = Color(0xFF121826)
    val SurfaceElevated = Color(0xFF1A2234)
    val SurfaceBorder = Color(0xFF26324A)

    val Emerald = Color(0xFF10B981)
    val EmeraldDark = Color(0xFF059669)
    val EmeraldSoft = Color(0xFF064E3B)

    val LockedRed = Color(0xFFEF4444)
    val LockedRedSoft = Color(0xFF450A0A)

    val WarningOrange = Color(0xFFF59E0B)
    val WarningOrangeSoft = Color(0xFF451A03)

    val EmergencyBlue = Color(0xFF38BDF8)
    val EmergencyBlueSoft = Color(0xFF0C4A6E)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
}

private val NotExcuseDarkColorScheme = darkColorScheme(
    primary = NeColors.Emerald,
    onPrimary = Color(0xFF022C22),
    primaryContainer = NeColors.EmeraldSoft,
    onPrimaryContainer = Color(0xFF6EE7B7),
    secondary = NeColors.EmergencyBlue,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = NeColors.EmergencyBlueSoft,
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = NeColors.WarningOrange,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = NeColors.WarningOrangeSoft,
    onTertiaryContainer = Color(0xFFFDE68A),
    background = NeColors.Background,
    onBackground = NeColors.TextPrimary,
    surface = NeColors.Surface,
    onSurface = NeColors.TextPrimary,
    surfaceVariant = NeColors.SurfaceElevated,
    onSurfaceVariant = NeColors.TextSecondary,
    error = NeColors.LockedRed,
    onError = Color(0xFFFFFFFF),
    errorContainer = NeColors.LockedRedSoft,
    onErrorContainer = Color(0xFFFECACA),
    outline = NeColors.SurfaceBorder
)

private val NotExcuseTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)

@Composable
fun NotExcuseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NotExcuseDarkColorScheme,
        typography = NotExcuseTypography,
        content = content
    )
}
