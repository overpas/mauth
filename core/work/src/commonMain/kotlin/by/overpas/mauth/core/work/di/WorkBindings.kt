package by.overpas.mauth.core.work.di

import by.overpas.mauth.core.work.BackgroundWork
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Multibinds

@ContributesTo(AppScope::class)
interface WorkBindings {

    @Multibinds(allowEmpty = true)
    val works: Set<BackgroundWork>
}
