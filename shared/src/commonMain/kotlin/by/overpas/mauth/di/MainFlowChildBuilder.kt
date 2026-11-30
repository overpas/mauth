package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.main.di.MainFlowEntryPoint
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(AppScope::class)
internal class MainFlowChildBuilder(private val entryPointFactory: MainFlowEntryPoint.Factory) :
    MainChildBuilder {

    override fun build(componentContext: ComponentContext): RootComponent.Child.Main =
        RootComponent.Child.Main(entryPointFactory.create(componentContext).mainFlowComponent)
}
