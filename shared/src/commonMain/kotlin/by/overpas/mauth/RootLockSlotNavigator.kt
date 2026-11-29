package by.overpas.mauth

import by.overpas.mauth.di.LockChildBuilder
import by.overpas.mauth.di.RootScope
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

internal interface RootLockNavigator {

    val lock: Value<ChildSlot<*, RootComponent.Child.Lock>>

    fun show()

    fun hide()
}

@Inject
@SingleIn(RootScope::class)
@ContributesBinding(RootScope::class)
internal class RootLockSlotNavigator(
    componentContext: ComponentContext,
    lockChildBuilder: LockChildBuilder,
    private val slotNavigation: SlotNavigation<LockConfig>,
) : RootLockNavigator {

    override val lock: Value<ChildSlot<*, RootComponent.Child.Lock>> =
        componentContext.childSlot(
            source = slotNavigation,
            serializer = null,
            initialConfiguration = { null },
            key = "lock",
            childFactory = { _, childContext ->
                lockChildBuilder.build(childContext)
            },
        )

    override fun show() {
        slotNavigation.activate(LockConfig)
    }

    override fun hide() {
        slotNavigation.dismiss()
    }

    internal data object LockConfig
}
