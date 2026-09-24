package by.overpas.mauth.core.platform

expect val currentPlatform: Platform

enum class Platform {

    Android,
    Ios,
    Jvm,
}
