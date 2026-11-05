package by.overpas.mauth.core.qrimage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGImageRef
import platform.CoreGraphics.CGImageRelease
import platform.CoreImage.CIDetector
import platform.CoreImage.CIDetectorAccuracy
import platform.CoreImage.CIDetectorAccuracyHigh
import platform.CoreImage.CIDetectorTypeQRCode
import platform.CoreImage.CIImage
import platform.CoreImage.CIQRCodeFeature
import platform.Vision.VNBarcodeObservation
import platform.Vision.VNBarcodeSymbologyQR
import platform.Vision.VNDetectBarcodesRequest
import platform.Vision.VNImageRequestHandler

@OptIn(ExperimentalForeignApi::class)
internal class IosQrImageReader(private val dispatcher: CoroutineDispatcher) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            val data = (image as? IosPickedImage)?.data
            val cgImage = data?.let(ImageThumbnail::create)
            if (cgImage == null) {
                QrImageReadResult.Unreadable
            } else {
                try {
                    detect(cgImage)
                } finally {
                    CGImageRelease(cgImage)
                }
            }
        }

    private fun detect(cgImage: CGImageRef): QrImageReadResult {
        val request = VNDetectBarcodesRequest().apply {
            symbologies = listOf(VNBarcodeSymbologyQR)
        }
        val isPerformed = VNImageRequestHandler(cGImage = cgImage, options = emptyMap<Any?, Any?>())
            .performRequests(listOf(request), error = null)
        val visionTexts = if (isPerformed) {
            request.results.orEmpty()
                .filterIsInstance<VNBarcodeObservation>()
                .mapNotNull { observation -> observation.payloadStringValue }
        } else {
            emptyList()
        }
        val texts = visionTexts.ifEmpty { cgImage.detectedTexts() }
        return if (texts.isEmpty()) QrImageReadResult.NoCode else QrImageReadResult.Codes(texts)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun CGImageRef.detectedTexts(): List<String> =
    CIDetector.detectorOfType(
        type = CIDetectorTypeQRCode,
        context = null,
        options = mapOf(CIDetectorAccuracy to CIDetectorAccuracyHigh),
    )
        ?.featuresInImage(CIImage(cGImage = this))
        .orEmpty()
        .filterIsInstance<CIQRCodeFeature>()
        .mapNotNull { feature -> feature.messageString }
