package by.overpas.mauth.core.lock

internal class FakeAppLockLifecycleCallbacks : AppLockLifecycleCallbacks {

    val calls = mutableListOf<String>()

    override suspend fun onAppLaunch() {
        calls += "app launch"
    }

    override fun onAppStop() {
        calls += "app stop"
    }

    override fun onAppStart() {
        calls += "app start"
    }
}
