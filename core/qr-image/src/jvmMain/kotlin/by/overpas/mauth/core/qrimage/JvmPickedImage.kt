package by.overpas.mauth.core.qrimage

import io.github.vinceglb.filekit.PlatformFile

internal class JvmPickedImage(private val file: PlatformFile) : PickedImage {

    fun readBytes(): Result<ByteArray> =
        runCatching { file.file.readBytes() }
}
