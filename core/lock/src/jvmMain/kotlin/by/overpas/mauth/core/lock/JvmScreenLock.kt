package by.overpas.mauth.core.lock

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class JvmScreenLock : ScreenLock {

    override val isSupported: Boolean = false

    override fun isSet(): Boolean =
        false

    override fun openSettings() =
        Unit
}
