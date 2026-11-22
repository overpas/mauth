package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.serialization.JsonCodec
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json

internal class TestJsonCodec : JsonCodec {

    private val json = Json { ignoreUnknownKeys = true }

    override fun <T> encode(
        serializer: SerializationStrategy<T>,
        value: T,
    ): String =
        json.encodeToString(serializer, value)

    override fun <T> decode(
        deserializer: DeserializationStrategy<T>,
        text: String,
    ): Result<T> =
        runCatching { json.decodeFromString(deserializer, text) }
}
