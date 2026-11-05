package by.overpas.mauth.core.qrimage

private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val CHANNEL_MASK = 0xFF
private const val OPAQUE = 0xFF

internal fun IntArray.flattenedOnWhite(): IntArray =
    IntArray(size) { index ->
        val pixel = this[index]
        val alpha = pixel ushr ALPHA_SHIFT
        if (alpha == OPAQUE) {
            pixel
        } else {
            val red = onWhite(pixel shr RED_SHIFT and CHANNEL_MASK, alpha)
            val green = onWhite(pixel shr GREEN_SHIFT and CHANNEL_MASK, alpha)
            val blue = onWhite(pixel and CHANNEL_MASK, alpha)
            OPAQUE shl ALPHA_SHIFT or (red shl RED_SHIFT) or (green shl GREEN_SHIFT) or blue
        }
    }

private fun onWhite(
    channel: Int,
    alpha: Int,
): Int =
    (channel * alpha + OPAQUE * (OPAQUE - alpha)) / OPAQUE
