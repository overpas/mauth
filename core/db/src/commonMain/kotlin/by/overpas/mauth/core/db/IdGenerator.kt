package by.overpas.mauth.core.db

import kotlin.uuid.Uuid

fun interface IdGenerator {

    fun generate(): String
}

internal class UuidIdGenerator : IdGenerator {

    override fun generate(): String =
        Uuid.random().toHexString()
}
