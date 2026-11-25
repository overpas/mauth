package by.overpas.mauth.core.serialization

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json

@Inject
@SingleIn(AppScope::class)
internal class KotlinxJsonCodec : JsonCodec {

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
        try {
            Result.success(json.decodeFromString(deserializer, text))
        } catch (e: SerializationException) {
            Result.failure(e)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
}
