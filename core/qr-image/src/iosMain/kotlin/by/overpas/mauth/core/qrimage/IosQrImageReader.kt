package by.overpas.mauth.core.qrimage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import platform.UIKit.UIImage
import platform.Vision.VNBarcodeObservation
import platform.Vision.VNBarcodeSymbologyQR
import platform.Vision.VNDetectBarcodesRequest
import platform.Vision.VNImageRequestHandler

@OptIn(ExperimentalForeignApi::class)
internal class IosQrImageReader(private val dispatcher: CoroutineDispatcher) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            val cgImage = (image as? IosPickedImage)?.data?.let { data -> UIImage(data = data) }?.CGImage
            if (cgImage == null) {
                QrImageReadResult.Unreadable
            } else {
                val request = VNDetectBarcodesRequest().apply {
                    symbologies = listOf(VNBarcodeSymbologyQR)
                }
                VNImageRequestHandler(cGImage = cgImage, options = emptyMap<Any?, Any?>())
                    .performRequests(listOf(request), error = null)
                val texts = request.results.orEmpty()
                    .filterIsInstance<VNBarcodeObservation>()
                    .mapNotNull { observation -> observation.payloadStringValue }
                if (texts.isEmpty()) QrImageReadResult.NoCode else QrImageReadResult.Codes(texts)
            }
        }
}
