package by.overpas.mauth.core.lock

internal interface AppLockLifecycleCallbacks {

    suspend fun onAppLaunch()

    fun onAppStop()

    fun onAppStart()
}
