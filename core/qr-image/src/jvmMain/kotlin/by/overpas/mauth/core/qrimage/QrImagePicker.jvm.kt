package by.overpas.mauth.core.qrimage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher

private val imageExtensions = setOf("png", "jpg", "jpeg", "webp")

@Composable
actual fun rememberQrImagePicker(onResult: (PickedImage?) -> Unit): () -> Unit {
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.File(extensions = imageExtensions),
        mode = FileKitMode.Single,
        onResult = { file -> onResult(file?.let(::JvmPickedImage)) },
    )
    return remember(launcher) {
        { launcher.launch() }
    }
}
