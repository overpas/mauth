package by.overpas.mauth.core.design.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable

internal val DefaultFlatbirdMotion: FlatbirdMotion =
    FlatbirdMotion(
        durationQuick = 120,
        durationBase = 200,
        durationSlow = 320,
        easeStandard = CubicBezierEasing(a = 0.2f, b = 0f, c = 0f, d = 1f),
        easeExit = CubicBezierEasing(a = 0.4f, b = 0f, c = 1f, d = 1f),
        isReduced = false,
    )

internal val LocalFlatbirdMotion = flatbirdLocal(DefaultFlatbirdMotion)

@Immutable
data class FlatbirdMotion(
    val durationQuick: Int,
    val durationBase: Int,
    val durationSlow: Int,
    val easeStandard: Easing,
    val easeExit: Easing,
    val isReduced: Boolean,
)
