package by.overpas.mauth.core.camera.access

data class CameraAccessState(
    val step: CameraAccessStep? = null,
    val isAccessRequested: Boolean = false,
)
