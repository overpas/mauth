package by.overpas.mauth.core.work.di

import by.overpas.mauth.core.work.JvmWorkScheduler
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object JvmWorkProviders {

    @Provides
    internal fun scheduler(jvmWorkScheduler: JvmWorkScheduler): WorkScheduler =
        jvmWorkScheduler
}
