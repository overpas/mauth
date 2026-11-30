package by.overpas.mauth.core.lock

enum class AppLockState(val isAppHidden: Boolean) {

    Checking(true),
    Locked(true),
    Unlocked(false),
}
