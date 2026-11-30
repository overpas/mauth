package by.overpas.mauth.core.lock

internal interface AppLockEvents {

    suspend fun start()

    fun onAppStop()

    fun onAppStart()
}
