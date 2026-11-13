package by.overpas.mauth.core.qrimage

import platform.Foundation.NSData
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

private const val IMAGE_TYPE = "public.image"

internal class ImagePickerDelegate(private val onResult: (PickedImage?) -> Unit) :
    NSObject(),
    PHPickerViewControllerDelegateProtocol {

    override fun picker(
        picker: PHPickerViewController,
        didFinishPicking: List<*>,
    ) {
        picker.dismissViewControllerAnimated(true, completion = null)
        val provider = didFinishPicking
            .filterIsInstance<PHPickerResult>()
            .firstOrNull()
            ?.itemProvider
        if (provider == null) {
            onResult(null)
        } else {
            provider.loadDataRepresentationForTypeIdentifier(IMAGE_TYPE) { data: NSData?, _ ->
                dispatch_async(dispatch_get_main_queue()) { onResult(IosPickedImage(data)) }
            }
        }
    }
}
