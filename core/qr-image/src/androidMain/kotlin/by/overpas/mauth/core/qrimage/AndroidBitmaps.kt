package by.overpas.mauth.core.qrimage

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.IOException

private const val MAX_SIDE = 2048

internal fun ContentResolver.decodeSampledBitmap(uri: Uri): Bitmap? =
    try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream, null, bounds) }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(maxOf(bounds.outWidth, bounds.outHeight))
        }
        openInputStream(uri)?.use { stream -> BitmapFactory.decodeStream(stream, null, options) }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }

private fun sampleSize(longestSide: Int): Int {
    var sampleSize = 1
    while (longestSide / sampleSize > MAX_SIDE) {
        sampleSize *= 2
    }
    return sampleSize
}
