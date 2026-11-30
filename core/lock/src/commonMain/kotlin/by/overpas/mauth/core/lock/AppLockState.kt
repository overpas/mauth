package by.overpas.mauth.core.lock

enum class AppLockState(val isAccessBlocked: Boolean) {

    Checking(isAccessBlocked = true),
    Locked(isAccessBlocked = true),
    Unlocked(isAccessBlocked = false),
}
