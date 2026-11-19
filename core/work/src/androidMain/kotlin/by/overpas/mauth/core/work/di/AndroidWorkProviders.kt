package by.overpas.mauth.core.work.di

import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.work.WorkManager
import by.overpas.mauth.core.work.AndroidWorkScheduler
import by.overpas.mauth.core.work.BackgroundWork
import by.overpas.mauth.core.work.WorkConfigurationFactory
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.Dispatchers

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidWorkProviders {

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun manager(
        context: Context,
        configurationFactory: WorkConfigurationFactory,
    ): WorkManager {
        WorkManager.initialize(context, configurationFactory.create())
        return WorkManager.getInstance(context)
    }

    @Provides
    @SingleIn(AppScope::class)
    internal fun scheduler(
        workManager: WorkManager,
        works: Set<BackgroundWork>,
    ): WorkScheduler =
        AndroidWorkScheduler(
            workManager = workManager,
            works = works,
            processLifecycle = ProcessLifecycleOwner.get().lifecycle,
            dispatcher = Dispatchers.Default,
        )
}
