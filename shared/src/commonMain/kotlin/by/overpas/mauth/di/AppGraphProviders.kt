package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootChildFactory
import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.add.manual.di.AddManualAppDependencies
import by.overpas.mauth.feature.add.manual.di.AddManualGraph
import by.overpas.mauth.feature.main.menu.di.MainMenuAppDependencies
import by.overpas.mauth.feature.main.menu.di.MainMenuGraph
import by.overpas.mauth.feature.otp.di.OtpDependencies
import by.overpas.mauth.feature.otp.di.OtpGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import kotlin.reflect.KClass

internal interface AppGraphProviders :
    RootDependencies,
    OtpDependencies,
    MainMenuAppDependencies,
    AddManualAppDependencies {

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.MainMenu::class)
    @SingleIn(AppScope::class)
    fun mainMenuChildBuilder(): RootChildBuilder =
        RootChildBuilder { componentContext, rootGraphProviders ->
            RootComponent.Child.MainMenu(
                component = createGraphFactory<MainMenuGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
                otpComponent = createGraphFactory<OtpGraph.Factory>()
                    .create(
                        dependencies = this,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @IntoMap
    @ClassKey(DefaultRootComponent.Config.AddManual::class)
    @SingleIn(AppScope::class)
    fun addManualChildBuilder(): RootChildBuilder =
        RootChildBuilder { componentContext, rootGraphProviders ->
            RootComponent.Child.AddManual(
                component = createGraphFactory<AddManualGraph.Factory>()
                    .create(
                        dependencies = this,
                        rootDependencies = rootGraphProviders,
                    )
                    .componentFactory
                    .create(componentContext),
            )
        }

    @Provides
    @SingleIn(AppScope::class)
    fun rootChildFactory(
        childBuilders: Map<KClass<*>, RootChildBuilder>,
    ): RootChildFactory<DefaultRootComponent.Config> =
        DefaultRootChildFactory(
            childBuilders = childBuilders,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
