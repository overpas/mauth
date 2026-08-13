package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootGraphProviders
import by.overpas.mauth.feature.add.manual.PreviewAddManualComponent
import by.overpas.mauth.feature.main.menu.PreviewMainMenuComponent
import by.overpas.mauth.feature.otp.PreviewOtpComponent
import com.arkivanov.decompose.ComponentContext

internal class FakeDefaultRootChildFactory : RootChildFactory<Config> {

    override fun createChild(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child =
        when (config) {
            is Config.AddManual -> {
                RootComponent.Child.AddManual(
                    component = PreviewAddManualComponent(),
                )
            }

            is Config.MainMenu -> RootComponent.Child.MainMenu(
                mainMenuComponent = PreviewMainMenuComponent(),
                otpComponent = PreviewOtpComponent(),
            )
        }

    companion object {

        fun create(): RootChildFactory<Any> = FakeDefaultRootChildFactory() as RootChildFactory<Any>
    }
}
