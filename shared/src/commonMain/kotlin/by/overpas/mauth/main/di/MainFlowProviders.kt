package by.overpas.mauth.main.di

import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
internal object MainFlowProviders {

    @Provides
    @SingleIn(MainFlowScope::class)
    fun stackNavigation(): StackNavigation<Config> =
        StackNavigation()
}
