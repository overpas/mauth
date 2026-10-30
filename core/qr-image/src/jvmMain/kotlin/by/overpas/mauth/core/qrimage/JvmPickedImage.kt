package by.overpas.mauth.core.qrimage

import io.github.vinceglb.filekit.PlatformFile
import java.io.IOException

internal class JvmPickedImage(private val file: PlatformFile) : PickedImage {

    fun readBytes(): ByteArray? =
        try {
            file.file.readBytes()
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            null
        }
}
