package by.overpas.mauth

import by.overpas.mauth.feature.otp.OtpComponent
import by.overpas.mauth.feature.otp.OtpState
import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.MutableStateFlow

class FakeDefaultRootChildFactory : RootChildFactory<Any> {

    override fun invoke(
        config: Any,
        componentContext: ComponentContext
    ): RootComponent.Child =
        RootComponent.Child.MainMenu(
            otpComponent = object : OtpComponent {

                override val state = MutableStateFlow(OtpState(""))
            }
        )
}
