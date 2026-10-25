package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.camera.access.CameraAccessStoreFactory
import by.overpas.mauth.feature.add.importing.session.ImportSessionStoreFactory
import dev.zacsweers.metro.Inject

@Inject
internal data class ImportStoreFactories(
    val session: ImportSessionStoreFactory,
    val cameraAccess: CameraAccessStoreFactory,
)
