package by.overpas.mauth.core.qrimage

internal const val MAX_IMAGE_SIDE = 2048

internal data class ImageSize(
    val width: Int,
    val height: Int,
)

internal fun ImageSize.fitted(maxSide: Int = MAX_IMAGE_SIDE): ImageSize {
    val longestSide = maxOf(width, height)
    return if (longestSide <= maxSide) {
        this
    } else {
        ImageSize(
            width = scaledSide(side = width, longestSide = longestSide, maxSide = maxSide),
            height = scaledSide(side = height, longestSide = longestSide, maxSide = maxSide),
        )
    }
}

private fun scaledSide(
    side: Int,
    longestSide: Int,
    maxSide: Int,
): Int =
    (side.toLong() * maxSide / longestSide).toInt().coerceAtLeast(1)
