package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.DefaultRootComponent.LockConfig
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
internal object RootProviders {

    @Provides
    @SingleIn(RootScope::class)
    fun stackNavigation(): StackNavigation<Config> =
        StackNavigation()

    @Provides
    @SingleIn(RootScope::class)
    fun slotNavigation(): SlotNavigation<LockConfig> =
        SlotNavigation()
}
