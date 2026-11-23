package by.overpas.mauth.core.camera.access

sealed interface CameraAccessOutcome {

    data class Granted(val requestKey: String) : CameraAccessOutcome

    data object EnterManually : CameraAccessOutcome
}
