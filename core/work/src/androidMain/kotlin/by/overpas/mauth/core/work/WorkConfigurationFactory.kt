package by.overpas.mauth.core.work

import androidx.work.Configuration
import dev.zacsweers.metro.Inject

@Inject
internal class WorkConfigurationFactory(private val workRunnerFactory: WorkRunnerFactory) {

    fun create(): Configuration =
        Configuration.Builder()
            .setWorkerFactory(workRunnerFactory)
            .build()
}
