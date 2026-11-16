package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import io.github.alexzhirkevich.qrose.QroseEncoders
import io.github.alexzhirkevich.qrose.matrix.QR

private const val QUIET_ZONE_MODULES = 4
private val DarkModule = Color(0xFF000000)
private val LightGround = Color(0xFFFFFFFF)

@Composable
fun FlatbirdQrCode(
    text: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val matrix = remember(text) { QroseEncoders.QR().encode(text) }
    Canvas(
        modifier = modifier
            .size(Dimens.qrCode)
            .clip(FlatbirdTheme.shapes.large)
            .background(LightGround)
            .semantics { this.contentDescription = contentDescription },
    ) {
        val totalModules = matrix.width + 2 * QUIET_ZONE_MODULES
        val moduleSize = (size.minDimension / totalModules).toInt().coerceAtLeast(1)
        val origin = (size.minDimension - moduleSize * totalModules) / 2f
        val moduleExtent = Size(moduleSize.toFloat(), moduleSize.toFloat())
        for (row in 0..<matrix.height) {
            for (column in 0..<matrix.width) {
                if (matrix[column, row]) {
                    drawRect(
                        color = DarkModule,
                        topLeft = Offset(
                            x = origin + (column + QUIET_ZONE_MODULES) * moduleSize,
                            y = origin + (row + QUIET_ZONE_MODULES) * moduleSize,
                        ),
                        size = moduleExtent,
                    )
                }
            }
        }
    }
}
