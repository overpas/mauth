package by.overpas.mauth.core.design.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

private const val TABULAR_NUMBERS = "tnum"

internal val DefaultFlatbirdTypography: FlatbirdTypography =
    FlatbirdTypography(
        display = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 40.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.02).em,
        ),
        title1 = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.015).em,
        ),
        title2 = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.01).em,
        ),
        title3 = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        body = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Normal,
        ),
        bodyStrong = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        bodySmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
        ),
        caption = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.01.em,
        ),
        label = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.02.em,
        ),
        button = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        code = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
        ),
        numeral = TextStyle(
            fontFamily = FontFamily.Default,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.015).em,
            fontFeatureSettings = TABULAR_NUMBERS,
        ),
    )

internal val LocalFlatbirdTypography = flatbirdLocal(DefaultFlatbirdTypography)

@Immutable
data class FlatbirdTypography(
    val display: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val bodySmall: TextStyle,
    val caption: TextStyle,
    val label: TextStyle,
    val button: TextStyle,
    val code: TextStyle,
    val numeral: TextStyle,
) {

    internal fun toMaterialTypography(): Typography =
        Typography(
            displayLarge = display,
            displayMedium = title1,
            displaySmall = title1,
            headlineLarge = title1,
            headlineMedium = title2,
            headlineSmall = title2,
            titleLarge = title2,
            titleMedium = title3,
            titleSmall = bodyStrong,
            bodyLarge = body,
            bodyMedium = bodySmall,
            bodySmall = caption,
            labelLarge = button,
            labelMedium = label,
            labelSmall = caption,
        )
}
