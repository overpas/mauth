package by.overpas.mauth.main.nav

import by.overpas.mauth.feature.edit.EditAccountNavigator
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(MainFlowScope::class)
internal class MainFlowEditAccountNavigator(private val stackNavigation: StackNavigation<Config>) :
    EditAccountNavigator {

    override fun navigateBack() {
        stackNavigation.pop()
    }
}
