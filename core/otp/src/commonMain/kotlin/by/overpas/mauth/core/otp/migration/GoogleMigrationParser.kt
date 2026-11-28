package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.kotlinx.text.percentDecoded
import dev.zacsweers.metro.Inject
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import kotlin.io.encoding.Base64

@Inject
class GoogleMigrationParser {

    private val prefix = "otpauth-migration://offline"
    private val dataKey = "data"
    private val base64 = Base64.withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
    private val mapper = MigrationAccountMapper()

    @OptIn(ExperimentalSerializationApi::class)
    fun parse(text: String): GoogleMigrationResult {
        val payload = dataValue(text)?.let { data ->
            try {
                ProtoBuf.decodeFromByteArray<MigrationPayload>(base64.decode(data))
            } catch (_: IllegalArgumentException) {
                null
            }
        }
        return if (payload != null) {
            GoogleMigrationResult.Batch(
                id = payload.batchId,
                index = payload.batchIndex,
                size = payload.batchSize,
                accounts = payload.otpParameters.map(mapper::map),
            )
        } else {
            GoogleMigrationResult.NotATransferCode
        }
    }

    private fun dataValue(text: String): String? {
        val trimmed = text.trim()
        val query = trimmed
            .drop(prefix.length)
            .substringAfter('?', missingDelimiterValue = "")
            .substringBefore('#')
        val data = query.split('&')
            .firstOrNull { it.substringBefore('=').equals(dataKey, ignoreCase = true) }
            ?.substringAfter('=', missingDelimiterValue = "")
        return if (trimmed.startsWith(prefix, ignoreCase = true) && data != null) {
            data.percentDecoded(plusAsSpace = false).takeIf { it.isNotEmpty() }
        } else {
            null
        }
    }
}
