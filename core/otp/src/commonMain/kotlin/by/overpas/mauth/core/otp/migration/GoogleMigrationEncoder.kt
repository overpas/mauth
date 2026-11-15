package by.overpas.mauth.core.otp.migration

import by.overpas.mauth.core.otp.OtpConfig
import by.overpas.mauth.core.otp.TotpConfig
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import kotlin.io.encoding.Base64
import kotlin.time.Duration.Companion.seconds

private const val PREFIX = "otpauth-migration://offline?data="
private const val VERSION = 1
private const val ACCOUNTS_PER_CODE = 10
private val SUPPORTED_DIGITS = setOf(6, 8)
private val SUPPORTED_PERIOD = 30.seconds

class GoogleMigrationEncoder(private val batchIdSource: () -> Int) {

    private val base64 = Base64.Default
    private val mapper = MigrationParametersMapper()

    val accountsPerCode: Int = ACCOUNTS_PER_CODE

    fun isExportable(config: OtpConfig): Boolean =
        config.digits in SUPPORTED_DIGITS &&
            (config !is TotpConfig || config.period == SUPPORTED_PERIOD)

    @OptIn(ExperimentalSerializationApi::class)
    fun encode(accounts: List<GoogleMigrationAccount.Supported>): List<String> {
        val chunks = accounts.chunked(ACCOUNTS_PER_CODE)
        val batchId = batchIdSource()
        return chunks.mapIndexed { index, chunk ->
            val payload = MigrationPayload(
                otpParameters = chunk.map(mapper::map),
                version = VERSION,
                batchSize = chunks.size,
                batchIndex = index,
                batchId = batchId,
            )
            PREFIX + base64.encode(ProtoBuf.encodeToByteArray(payload)).percentEncoded()
        }
    }

    private fun String.percentEncoded(): String =
        replace("+", "%2B").replace("/", "%2F").replace("=", "%3D")
}
