package by.overpas.mauth.core.otp

import dev.whyoleg.cryptography.CryptographyProvider
import dev.whyoleg.cryptography.DelicateCryptographyApi
import dev.whyoleg.cryptography.algorithms.HMAC
import dev.whyoleg.cryptography.algorithms.SHA1
import dev.whyoleg.cryptography.algorithms.SHA256
import dev.whyoleg.cryptography.algorithms.SHA512
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.experimental.and
import kotlin.math.pow

@Inject
@SingleIn(AppScope::class)
internal class HotpGenerator : OtpGenerator<HotpConfig> {

    @OptIn(DelicateCryptographyApi::class)
    override fun generate(config: HotpConfig): String {
        val provider = CryptographyProvider.Default
        val digest = when (config.hashingAlgorithm) {
            HashingAlgorithm.SHA1 -> SHA1
            HashingAlgorithm.SHA256 -> SHA256
            HashingAlgorithm.SHA512 -> SHA512
        }
        val hMac = provider.get(HMAC)
        val decoder = hMac.keyDecoder(digest)
        val hMacKey = decoder.decodeFromByteArrayBlocking(
            HMAC.Key.Format.RAW,
            config.secret.bytes(),
        )
        val counterBytes = config.counter.asByteArray()
        val signatureGenerator = hMacKey.signatureGenerator()
        val mac = signatureGenerator.generateSignatureBlocking(counterBytes)
        val offset = mac.last().and(0x0f).toInt()
        val truncatedMac = (
            mac[offset].toInt() and 0x7f shl 24
                or (mac[offset + 1].toInt() and 0xff shl 16)
                or (mac[offset + 2].toInt() and 0xff shl 8)
                or (mac[offset + 3].toInt() and 0xff)
            )
        val codeLength = config.digits
        val code = (truncatedMac % 10.0.pow(codeLength.toDouble())).toInt()
        return code.toString().padStart(codeLength, '0')
    }
}
