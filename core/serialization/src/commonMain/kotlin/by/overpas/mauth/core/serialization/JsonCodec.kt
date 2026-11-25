package by.overpas.mauth.core.serialization

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.serializer

interface JsonCodec {

    fun <T> encode(
        serializer: SerializationStrategy<T>,
        value: T,
    ): String

    fun <T> decode(
        deserializer: DeserializationStrategy<T>,
        text: String,
    ): Result<T>
}

inline fun <reified T> JsonCodec.encode(value: T): String =
    encode(serializer<T>(), value)

inline fun <reified T> JsonCodec.decode(text: String): Result<T> =
    decode(serializer<T>(), text)
