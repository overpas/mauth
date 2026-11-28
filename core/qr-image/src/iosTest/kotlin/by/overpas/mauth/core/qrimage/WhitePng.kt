package by.overpas.mauth.core.qrimage

import kotlinx.cinterop.ExperimentalForeignApi
import platform.CoreGraphics.CGImageGetHeight
import platform.CoreGraphics.CGImageGetWidth
import platform.CoreGraphics.CGImageRef
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.UIKit.UIColor
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat

@OptIn(ExperimentalForeignApi::class)
internal object WhitePng {

    fun data(
        width: Double,
        height: Double,
    ): NSData {
        val format = UIGraphicsImageRendererFormat().apply { scale = 1.0 }
        val renderer = UIGraphicsImageRenderer(size = CGSizeMake(width, height), format = format)
        return renderer.PNGDataWithActions { context ->
            UIColor.whiteColor.setFill()
            context?.fillRect(CGRectMake(0.0, 0.0, width, height))
        }
    }

    fun CGImageRef?.releasedSides(): Pair<Int, Int> =
        try {
            CGImageGetWidth(this).toInt() to CGImageGetHeight(this).toInt()
        } finally {
            CGImageRelease(this)
        }
}
