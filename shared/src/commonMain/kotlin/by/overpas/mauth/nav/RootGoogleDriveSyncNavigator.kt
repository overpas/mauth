package by.overpas.mauth.nav

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.sync.GoogleDriveSyncNavigator
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootGoogleDriveSyncNavigator(private val stackNavigation: StackNavigation<Config>) :
    GoogleDriveSyncNavigator {

    override fun close() {
        stackNavigation.pop()
    }
}
