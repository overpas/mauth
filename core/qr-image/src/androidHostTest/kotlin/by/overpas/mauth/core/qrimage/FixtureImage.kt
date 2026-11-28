package by.overpas.mauth.core.qrimage

import java.awt.image.BufferedImage
import javax.imageio.ImageIO

internal class FixtureImage(name: String) {

    private val image: BufferedImage =
        requireNotNull(FixtureImage::class.java.getResourceAsStream("/$name")).use(ImageIO::read)

    val width: Int
        get() = image.width

    val height: Int
        get() = image.height

    fun pixels(): IntArray =
        image.getRGB(0, 0, width, height, null, 0, width)
}
