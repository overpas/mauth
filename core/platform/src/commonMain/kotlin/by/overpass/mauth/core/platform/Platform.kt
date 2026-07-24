package by.overpass.mauth.core.platform

enum class Platform {

    Android,
    Ios,
    Jvm
}

expect val currentPlatform: Platform
