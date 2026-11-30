package by.overpas.mauth

import by.overpas.mauth.feature.lock.AppLockSettingsNavigator
import by.overpas.mauth.main.MainFlowComponent
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value

internal class FakeMainFlowComponent : MainFlowComponent {

    override val stack: Value<ChildStack<*, MainFlowComponent.Child>> = MutableValue(
        ChildStack(
            configuration = Unit,
            instance = MainFlowComponent.Child.AppLockSettings(
                FakeAppLockSettingsComponent(
                    navigator = object : AppLockSettingsNavigator {
                        override fun close() =
                            Unit
                    },
                ),
            ),
        ),
    )
}
