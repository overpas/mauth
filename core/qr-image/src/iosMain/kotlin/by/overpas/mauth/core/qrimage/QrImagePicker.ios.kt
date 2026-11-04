package by.overpas.mauth.core.qrimage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.Foundation.valueForKey
import platform.Photos.PHPhotoLibrary
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerViewController
import platform.UIKit.UIApplication
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

@Composable
actual fun rememberQrImagePicker(onResult: (PickedImage?) -> Unit): () -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    val delegate = remember { ImagePickerDelegate { image -> currentOnResult(image) } }
    return remember(delegate) {
        {
            val configuration = PHPickerConfiguration(PHPhotoLibrary.sharedPhotoLibrary()).apply {
                filter = PHPickerFilter.imagesFilter
                selectionLimit = 1
            }
            val presenter = topViewController()
            if (presenter == null) {
                currentOnResult(null)
            } else {
                val picker = PHPickerViewController(configuration)
                picker.delegate = delegate
                presenter.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

private fun topViewController(): UIViewController? {
    val scene = (UIApplication.sharedApplication.valueForKey("connectedScenes") as? Set<*>)
        ?.filterIsInstance<UIWindowScene>()
        ?.firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
    val window = scene?.keyWindow ?: scene?.windows?.firstOrNull() as? UIWindow
    var controller = window?.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}
