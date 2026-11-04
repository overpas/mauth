package by.overpas.mauth.core.qrimage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import platform.CoreFoundation.CFDataRef
import platform.CoreFoundation.CFDictionaryCreateMutable
import platform.CoreFoundation.CFDictionarySetValue
import platform.CoreFoundation.CFNumberCreate
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.kCFBooleanTrue
import platform.CoreFoundation.kCFNumberIntType
import platform.CoreFoundation.kCFTypeDictionaryKeyCallBacks
import platform.CoreFoundation.kCFTypeDictionaryValueCallBacks
import platform.CoreGraphics.CGImageRef
import platform.CoreGraphics.CGImageRelease
import platform.CoreImage.CIDetector
import platform.CoreImage.CIDetectorAccuracy
import platform.CoreImage.CIDetectorAccuracyHigh
import platform.CoreImage.CIDetectorTypeQRCode
import platform.CoreImage.CIImage
import platform.CoreImage.CIQRCodeFeature
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.ImageIO.CGImageSourceCreateThumbnailAtIndex
import platform.ImageIO.CGImageSourceCreateWithData
import platform.ImageIO.CGImageSourceRef
import platform.ImageIO.kCGImageSourceCreateThumbnailFromImageAlways
import platform.ImageIO.kCGImageSourceCreateThumbnailWithTransform
import platform.ImageIO.kCGImageSourceThumbnailMaxPixelSize
import platform.Vision.VNBarcodeObservation
import platform.Vision.VNBarcodeSymbologyQR
import platform.Vision.VNDetectBarcodesRequest
import platform.Vision.VNImageRequestHandler

@OptIn(ExperimentalForeignApi::class)
internal class IosQrImageReader(private val dispatcher: CoroutineDispatcher) : QrImageReader {

    override suspend fun read(image: PickedImage): QrImageReadResult =
        withContext(dispatcher) {
            val data = (image as? IosPickedImage)?.data
            val cgImage = data?.let { thumbnail(it) }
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
private fun thumbnail(data: NSData): CGImageRef? {
    val cfData = CFBridgingRetain(data) as CFDataRef?
    val source = CGImageSourceCreateWithData(cfData, null)
    CFRelease(cfData)
    return source?.let { imageSource ->
        try {
            thumbnailOf(imageSource)
        } finally {
            CFRelease(imageSource)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun thumbnailOf(source: CGImageSourceRef): CGImageRef? =
    memScoped {
        val maxSide = alloc<IntVar>().apply { value = MAX_IMAGE_SIDE }
        val maxSideNumber = CFNumberCreate(null, kCFNumberIntType, maxSide.ptr)
        val options = CFDictionaryCreateMutable(
            null,
            3,
            kCFTypeDictionaryKeyCallBacks.ptr,
            kCFTypeDictionaryValueCallBacks.ptr,
        )
        CFDictionarySetValue(options, kCGImageSourceCreateThumbnailFromImageAlways, kCFBooleanTrue)
        CFDictionarySetValue(options, kCGImageSourceCreateThumbnailWithTransform, kCFBooleanTrue)
        CFDictionarySetValue(options, kCGImageSourceThumbnailMaxPixelSize, maxSideNumber)
        try {
            CGImageSourceCreateThumbnailAtIndex(source, 0u, options)
        } finally {
            CFRelease(options)
            CFRelease(maxSideNumber)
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
