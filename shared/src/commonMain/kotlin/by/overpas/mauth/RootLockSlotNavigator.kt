package by.overpas.mauth

import by.overpas.mauth.RootLockNavigationStore.LockConfig
import by.overpas.mauth.di.RootScope
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.dismiss
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal interface RootLockNavigator {

    fun show()

    fun hide()
}

@Inject
@ContributesBinding(RootScope::class)
internal class RootLockSlotNavigator(private val slotNavigation: SlotNavigation<LockConfig>) :
    RootLockNavigator {

    override fun show() {
        slotNavigation.activate(LockConfig)
    }

    override fun hide() {
        slotNavigation.dismiss()
    }
}

internal fun RootLockNavigator.showWhen(isShown: Boolean) {
    if (isShown) show() else hide()
}
