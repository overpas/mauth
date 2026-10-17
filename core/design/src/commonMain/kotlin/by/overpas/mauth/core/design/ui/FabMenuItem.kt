package by.overpas.mauth.core.design.ui

import org.jetbrains.compose.resources.DrawableResource

data class FabMenuItem(
    val label: String,
    val icon: DrawableResource,
    val tag: String,
    val onSelect: () -> Unit,
)
