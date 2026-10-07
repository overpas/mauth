package by.overpas.mauth.core.design.theme

import androidx.compose.runtime.Composable
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
internal actual fun isReduceMotionEnabled(): Boolean =
    UIAccessibilityIsReduceMotionEnabled()
