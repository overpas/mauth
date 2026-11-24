package by.overpas.mauth.core.work

import androidx.work.Configuration
import dev.zacsweers.metro.Inject

@Inject
internal class WorkConfigurationFactory(
    private val backgroundWorkerFactory: BackgroundWorkerFactory,
) {

    fun create(): Configuration =
        Configuration.Builder()
            .setWorkerFactory(backgroundWorkerFactory)
            .build()
}
