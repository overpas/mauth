package by.overpas.mauth.core.lock

internal class FakeAppLockEvents : AppLockEvents {

    val calls = mutableListOf<String>()

    override suspend fun start() {
        calls += "start"
    }

    override fun onAppStop() {
        calls += "app stop"
    }

    override fun onAppStart() {
        calls += "app start"
    }
}
