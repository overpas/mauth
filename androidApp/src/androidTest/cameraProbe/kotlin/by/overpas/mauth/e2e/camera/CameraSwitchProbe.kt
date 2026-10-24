package by.overpas.mauth.e2e.camera

import android.Manifest
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import by.overpas.mauth.e2e.BackCamera
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.Executors

private const val TAG = "CameraProbe"
private const val SWITCHES = 12
private const val DARK_LUMA = 60
private const val BRIGHT_LUMA = 190
private const val NANOS_PER_MILLI = 1_000_000L
private const val SETTLE_NANOS = 1_000_000_000L
private const val RATE_NANOS = 3_000_000_000L
private const val DECODE_FRAMES = 90

class CameraSwitchProbe {

    @get:Rule
    val cameraPermissionRule: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.CAMERA)

    @Test
    fun analysisStreamFollowsCameraImage() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val frames = ProbeFrames()
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analysis.setAnalyzer(analysisExecutor, frames)
        val provider = ProcessCameraProvider.getInstance(context).get()
        val owner = ProbeLifecycleOwner()
        instrumentation.runOnMainSync {
            owner.resume()
            provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, analysis)
        }
        try {
            BackCamera.show("white.png")
            generateSequence { frames.awaitFrame() }.first { it.meanLuma > BRIGHT_LUMA }

            val rateStart = SystemClock.elapsedRealtimeNanos()
            val rateFrames = generateSequence { frames.awaitFrame() }
                .takeWhile { it.arrivalNanos - rateStart < RATE_NANOS }
                .toList()
            val first = rateFrames.first()
            Log.i(
                TAG,
                "frames ${first.width}x${first.height} rotation ${first.rotationDegrees}: " +
                    "${rateFrames.size} in ${RATE_NANOS / NANOS_PER_MILLI} ms",
            )

            repeat(SWITCHES) { index ->
                val isDark = index % 2 == 0
                val image = if (isDark) "black.png" else "white.png"
                val requested = SystemClock.elapsedRealtimeNanos()
                BackCamera.show(image)
                val acknowledged = SystemClock.elapsedRealtimeNanos()
                val framesUntilSwitch = buildList {
                    do {
                        val frame = frames.awaitFrame()
                        add(frame)
                        val isSwitched = if (isDark) frame.meanLuma < DARK_LUMA else frame.meanLuma > BRIGHT_LUMA
                    } while (!isSwitched)
                }
                val switched = framesUntilSwitch.last()
                val oldFramesAfterAck = framesUntilSwitch.dropLast(1).count { it.arrivalNanos > acknowledged }
                Log.i(
                    TAG,
                    "switch $index to $image: relay ${(acknowledged - requested) / NANOS_PER_MILLI} ms, " +
                        "first new frame ${(switched.arrivalNanos - requested) / NANOS_PER_MILLI} ms after request, " +
                        "${(switched.arrivalNanos - acknowledged) / NANOS_PER_MILLI} ms after ack, " +
                        "old frames after ack $oldFramesAfterAck, " +
                        "luma ${switched.meanLuma}",
                )
            }

            BackCamera.show("grid.png")
            val gridShown = SystemClock.elapsedRealtimeNanos()
            val grid = generateSequence { frames.awaitFrame() }.first { it.arrivalNanos - gridShown > SETTLE_NANOS }
            val directory = File(context.filesDir, "camera-probe").apply { mkdirs() }
            grid.writePng(File(directory, "grid-frame.png"))
            Log.i(TAG, "grid frame ${grid.width}x${grid.height} saved to ${directory.absolutePath}")

            listOf("switch-b.png", "switch-b-centre.png", "switch-b.png").forEach { image ->
                val requested = SystemClock.elapsedRealtimeNanos()
                BackCamera.show(image)
                frames.clear()
                val reader = MultiFormatReader().apply {
                    setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
                }
                val decoded = generateSequence { frames.awaitFrame() }
                    .take(DECODE_FRAMES)
                    .withIndex()
                    .firstNotNullOfOrNull { (index, frame) ->
                        val source = PlanarYUVLuminanceSource(
                            frame.luminance,
                            frame.width,
                            frame.height,
                            0,
                            0,
                            frame.width,
                            frame.height,
                            false,
                        )
                        try {
                            val text = reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
                            "frame $index, ${(frame.arrivalNanos - requested) / NANOS_PER_MILLI} ms after request: $text"
                        } catch (_: NotFoundException) {
                            null
                        } finally {
                            reader.reset()
                        }
                    }
                Log.i(TAG, "decode $image: ${decoded ?: "nothing in $DECODE_FRAMES frames"}")
            }
        } finally {
            instrumentation.runOnMainSync {
                provider.unbindAll()
                owner.destroy()
            }
            analysisExecutor.shutdown()
            BackCamera.show(BackCamera.DEFAULT_IMAGE)
        }
    }
}
