package by.overpas.mauth.core.design.ui

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.theme.FlatbirdTheme

@Composable
fun FlatbirdSwitch(
    isChecked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
) {
    val colors = FlatbirdTheme.colors
    Switch(
        checked = isChecked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = isEnabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.inkInverse,
            checkedTrackColor = colors.ink,
            checkedBorderColor = colors.ink,
            uncheckedThumbColor = colors.inkSecondary,
            uncheckedTrackColor = colors.surfaceSunken,
            uncheckedBorderColor = colors.lineStrong,
        ),
    )
}
