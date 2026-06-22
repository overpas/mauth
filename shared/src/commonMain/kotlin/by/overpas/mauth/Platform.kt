package by.overpas.mauth

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform