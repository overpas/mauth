package by.overpas.mauth.feature.lock

class FakeAppLockSettingsNavigator : AppLockSettingsNavigator {

    var closeCount = 0
        private set

    override fun close() {
        closeCount++
    }
}
