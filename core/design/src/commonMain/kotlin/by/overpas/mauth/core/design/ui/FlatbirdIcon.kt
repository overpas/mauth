package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.Dp
import by.overpas.mauth.core.design.theme.Dimens
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun FlatbirdIcon(
    icon: DrawableResource,
    modifier: Modifier = Modifier,
    tone: FlatbirdTone = FlatbirdTone.Secondary,
    size: Dp = Dimens.icon,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(icon),
        contentDescription = contentDescription,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(tone.color()),
    )
}
