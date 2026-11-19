package by.overpas.mauth.core.work.di

import by.overpas.mauth.core.work.BackgroundWork
import by.overpas.mauth.core.work.IosWorkScheduler
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.Dispatchers

@BindingContainer
@ContributesTo(AppScope::class)
object IosWorkProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun scheduler(works: Set<BackgroundWork>): WorkScheduler =
        IosWorkScheduler(
            works = works,
            dispatcher = Dispatchers.Default,
        )
}
