import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject
import org.gradle.process.ExecOperations

interface EmulatorCameraExtension {
    val adb: RegularFileProperty
    val backImage: RegularFileProperty
}

abstract class EmulatorCameraImageTask @Inject constructor(
    private val execOperations: ExecOperations,
) : DefaultTask() {

    @get:InputFile
    abstract val image: RegularFileProperty

    @get:InputFile
    abstract val adb: RegularFileProperty

    @TaskAction
    fun setBackCameraImage() {
        adb("devices").lines()
            .map { it.split('\t') }
            .filter { it.size == 2 && it[0].startsWith("emulator-") && it[1] == "device" }
            .forEach { setBackCameraImage(it[0]) }
    }

    private fun setBackCameraImage(serial: String) {
        val avdDir = File(adb("-s", serial, "emu", "avd", "path").lineSequence().first().trim())
        val discovery = File(adb("-s", serial, "emu", "avd", "discoverypath").lineSequence().first().trim())
        val source = image.get().asFile
        val digest = MessageDigest.getInstance("SHA-256").digest(source.readBytes())
        val target = avdDir.resolve("camera-back-${digest.joinToString("") { "%02x".format(it) }.take(16)}.png")
        if (!target.exists()) source.copyTo(target)
        val environment = avdDir.resolve("environment.ini")
        val sceneMode = "scene.mode = imagefile:${target.absolutePath}"
        val lines = if (environment.exists()) environment.readLines() else emptyList()
        val updated = if (lines.any { it.startsWith("scene.mode") }) {
            lines.map { if (it.startsWith("scene.mode")) sceneMode else it }
        } else {
            lines + sceneMode
        }
        environment.writeText(updated.joinToString("\n", postfix = "\n"))
        if (!reloadEnvironment(discovery)) {
            logger.warn(
                "Emulator $serial did not load ${avdDir.resolve("environment.ini")} at launch. " +
                    "Restart it once with the back camera set to virtualscene to show $source.",
            )
        }
    }

    private fun reloadEnvironment(discovery: File): Boolean {
        val config = discovery.readLines().associate { it.substringBefore('=') to it.substringAfter('=') }
        val port = config["grpc.port"] ?: return false
        val token = config["grpc.token"] ?: return false
        val headers = temporaryDir.resolve("headers.txt")
        val request = temporaryDir.resolve("request.bin")
        val response = temporaryDir.resolve("response.bin")
        try {
            headers.writeText("authorization: Bearer $token\ncontent-type: application/grpc\nte: trailers\n")
            request.writeBytes(ByteArray(GRPC_FRAME_HEADER_SIZE))
            response.delete()
            execOperations.exec {
                commandLine(
                    "curl", "-s", "--http2-prior-knowledge", "-H", "@${headers.path}",
                    "--data-binary", "@${request.path}", "-o", response.path,
                    "http://127.0.0.1:$port/android.emulation.control.incubating.VirtualSceneService/reloadEnvironment",
                )
                isIgnoreExitValue = true
            }
            return response.exists() && response.readBytes().drop(GRPC_FRAME_HEADER_SIZE) == RELOAD_SUCCESS
        } finally {
            headers.delete()
        }
    }

    private fun adb(vararg args: String): String {
        val output = ByteArrayOutputStream()
        execOperations.exec {
            commandLine(adb.get().asFile.path, *args)
            standardOutput = output
            isIgnoreExitValue = true
        }
        return output.toString()
    }

    private companion object {
        const val GRPC_FRAME_HEADER_SIZE = 5
        val RELOAD_SUCCESS = listOf<Byte>(8, 1)
    }
}

val emulatorCamera = extensions.create<EmulatorCameraExtension>("emulatorCamera")

val setEmulatorCameraImage = tasks.register<EmulatorCameraImageTask>("setEmulatorCameraImage") {
    image = emulatorCamera.backImage
    adb = emulatorCamera.adb
}

tasks.matching { it.name.startsWith("connected") && it.name.endsWith("AndroidTest") }.configureEach {
    dependsOn(setEmulatorCameraImage)
}
