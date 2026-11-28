package by.overpas.mauth.core.db

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.uuid.Uuid

fun interface IdGenerator {

    fun generate(): String
}

@Inject
@SingleIn(AppScope::class)
internal class UuidIdGenerator : IdGenerator {

    override fun generate(): String =
        Uuid.random().toHexString()
}
