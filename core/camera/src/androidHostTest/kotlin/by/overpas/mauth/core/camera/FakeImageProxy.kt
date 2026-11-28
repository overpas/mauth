package by.overpas.mauth.core.camera

import android.graphics.Rect
import android.media.Image
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageInfo
import androidx.camera.core.ImageProxy
import java.nio.ByteBuffer

internal class FakeImageProxy(
    private val width: Int,
    private val height: Int,
    private val stride: Int,
    data: ByteArray,
) : ImageProxy {

    private val plane = object : ImageProxy.PlaneProxy {
        private val buffer = ByteBuffer.wrap(data)

        override fun getRowStride(): Int =
            stride

        override fun getPixelStride(): Int =
            1

        override fun getBuffer(): ByteBuffer =
            buffer
    }

    override fun close() =
        Unit

    override fun getCropRect(): Rect =
        Rect(0, 0, width, height)

    override fun setCropRect(rect: Rect?) =
        Unit

    override fun getFormat(): Int =
        0

    override fun getHeight(): Int =
        height

    override fun getWidth(): Int =
        width

    override fun getPlanes(): Array<ImageProxy.PlaneProxy> =
        arrayOf(plane)

    override fun getImageInfo(): ImageInfo =
        error("not needed")

    @ExperimentalGetImage
    override fun getImage(): Image? =
        null
}
