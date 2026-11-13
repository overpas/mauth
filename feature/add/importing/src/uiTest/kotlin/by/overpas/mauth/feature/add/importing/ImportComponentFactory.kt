package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.feature.add.importing.di.ImportGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineDispatcher

class ImportComponentFactory(
    private val dispatcher: CoroutineDispatcher,
    private val otpDb: FakeOtpDb,
    private val navigator: ImportNavigator,
) {

    fun create(cameraAccess: FakeCameraAccess = FakeCameraAccess()): ImportComponent =
        createGraphFactory<ImportGraph.Factory>()
            .create(
                dependencies = FakeImportAppDependencies(
                    mainDispatcher = dispatcher,
                    computationDispatcher = dispatcher,
                    otpDb = otpDb,
                    cameraAccess = cameraAccess,
                ),
                rootDependencies = FakeImportRootDependencies(importNavigator = navigator),
            )
            .componentFactory
            .create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
}
