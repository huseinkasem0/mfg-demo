package com.hk.mfgdemo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hk.mfgdemo.resources.Res
import com.hk.mfgdemo.resources.ibm_plex_sans_arabic_medium
import com.hk.mfgdemo.resources.ibm_plex_sans_arabic_regular
import com.hk.mfgdemo.resources.ibm_plex_sans_arabic_semibold
import com.hk.mfgdemo.resources.readex_pro_semibold
import org.jetbrains.compose.resources.Font

private val MfgColorScheme = darkColorScheme(
    primary = MfgColors.Yellow,
    onPrimary = MfgColors.OnYellow,
    background = MfgColors.Background,
    onBackground = MfgColors.Text,
    surface = MfgColors.Card,
    onSurface = MfgColors.Text,
    onSurfaceVariant = MfgColors.TextMuted,
    outlineVariant = MfgColors.Divider,
    error = MfgColors.Error,
)

@Composable
private fun mfgTypography(): Typography {
    val body = FontFamily(
        Font(Res.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
        Font(Res.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
        Font(Res.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    )
    val numbers = FontFamily(Font(Res.font.readex_pro_semibold, FontWeight.SemiBold))

    return Typography(
        displayLarge = TextStyle(fontFamily = numbers, fontWeight = FontWeight.SemiBold, fontSize = 50.sp, lineHeight = 60.sp, letterSpacing = (-1).sp),
        headlineLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 48.sp),
        headlineMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 38.sp),
        headlineSmall = TextStyle(fontFamily = numbers, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 30.sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 28.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 26.sp),
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 20.sp),
    )
}

@Composable
fun MfgTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MfgColorScheme,
        typography = mfgTypography(),
        content = content,
    )
}
