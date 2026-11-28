package by.overpas.mauth.core.qrimage

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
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
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.ImageIO.CGImageSourceCreateThumbnailAtIndex
import platform.ImageIO.CGImageSourceCreateWithData
import platform.ImageIO.CGImageSourceRef
import platform.ImageIO.kCGImageSourceCreateThumbnailFromImageAlways
import platform.ImageIO.kCGImageSourceCreateThumbnailWithTransform
import platform.ImageIO.kCGImageSourceThumbnailMaxPixelSize

@OptIn(ExperimentalForeignApi::class)
internal object ImageThumbnail {

    fun create(data: NSData): CGImageRef? {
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
            CFDictionarySetValue(
                options,
                kCGImageSourceCreateThumbnailFromImageAlways,
                kCFBooleanTrue,
            )
            CFDictionarySetValue(
                options,
                kCGImageSourceCreateThumbnailWithTransform,
                kCFBooleanTrue,
            )
            CFDictionarySetValue(options, kCGImageSourceThumbnailMaxPixelSize, maxSideNumber)
            try {
                CGImageSourceCreateThumbnailAtIndex(source, 0u, options)
            } finally {
                CFRelease(options)
                CFRelease(maxSideNumber)
            }
        }
}
