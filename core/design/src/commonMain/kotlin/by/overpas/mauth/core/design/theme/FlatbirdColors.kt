package by.overpas.mauth.core.design.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

internal val LocalFlatbirdColors = flatbirdLocal(lightFlatbirdColors())

@Immutable
data class FlatbirdColors(
    val surface: Color,
    val surfaceRaised: Color,
    val surfaceSunken: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val inkInverse: Color,
    val line: Color,
    val lineStrong: Color,
    val ember: Color,
    val emberSoft: Color,
    val onEmber: Color,
    val info: Color,
    val infoSoft: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val error: Color,
    val errorSoft: Color,
    val onError: Color,
    val scrim: Color,
    val focus: Color,
)

internal fun lightFlatbirdColors(): FlatbirdColors =
    FlatbirdColors(
        surface = Color(0xFFF2E9DA),
        surfaceRaised = Color(0xFFFAF6EE),
        surfaceSunken = Color(0xFFE7DCC8),
        ink = Color(0xFF1C1A14),
        inkSecondary = Color(0xFF544F45),
        inkMuted = Color(0xFF6F6859),
        inkInverse = Color(0xFFF2E9DA),
        line = Color(0xFFD5C9B3),
        lineStrong = Color(0xFF867D6C),
        ember = Color(0xFFAB4A12),
        emberSoft = Color(0xFFF8E7D6),
        onEmber = Color(0xFFFFF4EA),
        info = Color(0xFF2A5A86),
        infoSoft = Color(0xFFDBE4EC),
        success = Color(0xFF1E6E66),
        successSoft = Color(0xFFD5E6E1),
        warning = Color(0xFF7D5200),
        warningSoft = Color(0xFFF2E1B8),
        error = Color(0xFFA32640),
        errorSoft = Color(0xFFF3D4DA),
        onError = Color(0xFFFBF0F2),
        scrim = Color(0xA61C1A14),
        focus = Color(0xFFAB4A12),
    )

internal fun darkFlatbirdColors(): FlatbirdColors =
    FlatbirdColors(
        surface = Color(0xFF1B1914),
        surfaceRaised = Color(0xFF26231D),
        surfaceSunken = Color(0xFF131210),
        ink = Color(0xFFEFE6D6),
        inkSecondary = Color(0xFFBFB6A6),
        inkMuted = Color(0xFF9C9384),
        inkInverse = Color(0xFF1B1914),
        line = Color(0xFF3B372E),
        lineStrong = Color(0xFF7B7365),
        ember = Color(0xFFF4A06A),
        emberSoft = Color(0xFF42271A),
        onEmber = Color(0xFF2B1408),
        info = Color(0xFF94BDE3),
        infoSoft = Color(0xFF212F3D),
        success = Color(0xFF84CABD),
        successSoft = Color(0xFF1C3431),
        warning = Color(0xFFE6BB63),
        warningSoft = Color(0xFF3A2F14),
        error = Color(0xFFEE8FA0),
        errorSoft = Color(0xFF3F1F27),
        onError = Color(0xFF2B0F15),
        scrim = Color(0xA6000000),
        focus = Color(0xFFF4A06A),
    )
