package by.overpas.mauth.core.camera

import java.awt.image.BufferedImage
import javax.imageio.ImageIO

private const val BLUE_MASK = 0xFF
private const val WHITE: Byte = -1

internal class FixtureImage(name: String) {

    private val image: BufferedImage =
        requireNotNull(FixtureImage::class.java.getResourceAsStream("/$name")).use(ImageIO::read)

    val width: Int
        get() = image.width

    val height: Int
        get() = image.height

    fun luminance(stride: Int = width): ByteArray =
        ByteArray(stride * height) { index ->
            val x = index % stride
            val y = index / stride
            if (x < width) (image.getRGB(x, y) and BLUE_MASK).toByte() else WHITE
        }
}
