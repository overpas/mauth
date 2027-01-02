package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.SideEffect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_app_icon
import org.jetbrains.compose.resources.painterResource
import kotlin.math.abs
import kotlin.test.assertEquals

private const val GRID = 1024
private const val TOLERANCE = 0.03f

private val paper = Color(0xFFF2E9DA)
private val ink = Color(0xFF1C1A14)
private val ember = Color(0xFFAB4A12)
private val faintInk = Color(0xFFCBC4B6)

private val solidPoints = listOf(
    IntOffset(x = 512, y = 360) to paper,
    IntOffset(x = 382, y = 512) to ink,
    IntOffset(x = 512, y = 512) to ink,
    IntOffset(x = 642, y = 512) to ink,
    IntOffset(x = 222, y = 512) to ember,
    IntOffset(x = 752, y = 272) to faintInk,
    IntOffset(x = 0, y = 0) to Color.Transparent,
    IntOffset(x = 1023, y = 1023) to Color.Transparent,
)

private val gapPoints = listOf(
    IntOffset(x = 447, y = 512),
    IntOffset(x = 577, y = 512),
)

object AppIconPage {

    private lateinit var pixels: PixelMap

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(size: Int) {
        setContent {
            val painter = painterResource(Res.drawable.ic_app_icon)
            SideEffect {
                pixels = drawToPixels(painter = painter, size = size)
            }
        }
        waitForIdle()
    }

    fun assertIconIsClear() {
        val wrongSolidPoints = solidPoints.filter { (point, expected) ->
            val actual = pixelAt(point)
            maxOf(
                abs(actual.red - expected.red),
                abs(actual.green - expected.green),
                abs(actual.blue - expected.blue),
                abs(actual.alpha - expected.alpha),
            ) > TOLERANCE
        }
        val wrongGapPoints = gapPoints.filter { point ->
            val actual = pixelAt(point)
            abs(actual.red - paper.red) >= abs(actual.red - ink.red)
        }

        assertEquals(
            expected = emptyList(),
            actual = wrongSolidPoints.map { it.first } + wrongGapPoints,
            message = "Wrong colors at ${pixels.width} px",
        )
    }

    private fun drawToPixels(
        painter: Painter,
        size: Int,
    ): PixelMap {
        val bitmap = ImageBitmap(size, size)
        val area = Size(size.toFloat(), size.toFloat())
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(bitmap),
            size = area,
        ) {
            with(painter) { draw(area) }
        }
        return bitmap.toPixelMap()
    }

    private fun pixelAt(point: IntOffset): Color =
        pixels[point.x * pixels.width / GRID, point.y * pixels.height / GRID]
}
