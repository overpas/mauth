package by.overpas.mauth.di

import by.overpas.mauth.RootLockNavigationStore.LockConfig
import com.arkivanov.decompose.router.slot.SlotNavigation
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
internal object RootProviders {

    @Provides
    @SingleIn(RootScope::class)
    fun slotNavigation(): SlotNavigation<LockConfig> =
        SlotNavigation()
}
