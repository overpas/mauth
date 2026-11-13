package by.overpas.mauth.core.camera

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

internal class QrFrameAnalyzer(
    private val decoder: QrFrameDecoder,
    private val onCodeRead: (String) -> Unit,
) : ImageAnalysis.Analyzer {

    override fun analyze(image: ImageProxy) {
        image.use { frame ->
            val plane = frame.planes[0]
            val buffer = plane.buffer
            val luminance = ByteArray(frame.width * frame.height)
            for (row in 0..<frame.height) {
                buffer.position(row * plane.rowStride)
                buffer.get(luminance, row * frame.width, frame.width)
            }
            decoder.decode(
                luminance = luminance,
                width = frame.width,
                height = frame.height,
            ).onSuccess(onCodeRead)
        }
    }
}
