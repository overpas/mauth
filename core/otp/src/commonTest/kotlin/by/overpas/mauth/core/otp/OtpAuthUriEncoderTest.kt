package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class OtpAuthUriEncoderTest {

    private val secretText = "JBSWY3DPEHPK3PXP"
    private val secret = Secret(secretText.base32DecodeNoPadding())
    private val sut = OtpAuthUriEncoder()
    private val parser = OtpAuthUriParser()

    @Test
    fun `totp account becomes the standard key uri`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA256,
            digits = 8,
            secret = secret,
            period = 60.seconds,
        )
        val expected = "otpauth://totp/GitHub:octocat?secret=$secretText&issuer=GitHub" +
            "&algorithm=SHA256&digits=8&period=60"

        val actual = sut.encode(name = "octocat", issuer = "GitHub", config = config)

        assertEquals(expected, actual.value)
    }

    @Test
    fun `hotp account becomes the standard key uri with its counter`() {
        val config = HotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA512,
            digits = 7,
            secret = secret,
            counter = 42L,
        )
        val expected = "otpauth://hotp/GitHub:octocat?secret=$secretText&issuer=GitHub" +
            "&algorithm=SHA512&digits=7&counter=42"

        val actual = sut.encode(name = "octocat", issuer = "GitHub", config = config)

        assertEquals(expected, actual.value)
    }

    @Test
    fun `account without an issuer has only the name in the label`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = secret,
            period = 30.seconds,
        )
        val expected = "otpauth://totp/octocat?secret=$secretText&algorithm=SHA1&digits=6&period=30"

        val actual = sut.encode(name = "octocat", issuer = null, config = config)

        assertEquals(expected, actual.value)
    }

    @Test
    fun `account without a name has the issuer and a colon in the label`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = secret,
            period = 30.seconds,
        )
        val expected = "otpauth://totp/GitHub:?secret=$secretText&issuer=GitHub" +
            "&algorithm=SHA1&digits=6&period=30"

        val actual = sut.encode(name = null, issuer = "GitHub", config = config)

        assertEquals(expected, actual.value)
    }

    @Test
    fun `secret is base32 with no padding`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = Secret(byteArrayOf(1, 2, 3)),
            period = 30.seconds,
        )

        val actual = sut.encode(name = "a", issuer = null, config = config)

        assertTrue("secret=AEBAG&" in actual.value)
    }

    @Test
    fun `totp accounts round trip through the parser`() {
        val expected = HashingAlgorithm.entries.flatMap { algorithm ->
            listOf(30, 60).flatMap { period ->
                listOf(6, 7, 8).map { digits ->
                    OtpAuthUriResult.Account(
                        name = "octocat",
                        issuer = "GitHub",
                        config = TotpConfig(
                            hashingAlgorithm = algorithm,
                            digits = digits,
                            secret = secret,
                            period = period.seconds,
                        ),
                    )
                }
            }
        }

        val actual = expected.map { account ->
            parser.parse(
                sut.encode(name = account.name, issuer = account.issuer, config = account.config)
                    .value,
            )
        }

        assertEquals(expected, actual)
    }

    @Test
    fun `hotp account round trips through the parser`() {
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = "GitHub",
            config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                digits = 7,
                secret = secret,
                counter = 2_147_483_647L,
            ),
        )

        val actual = parser.parse(
            sut.encode(
                name = expected.name,
                issuer = expected.issuer,
                config = expected.config,
            ).value,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `awkward issuers and names round trip through the parser`() {
        val config = TotpConfig(
            hashingAlgorithm = HashingAlgorithm.SHA1,
            digits = 6,
            secret = secret,
            period = 30.seconds,
        )
        val expected = listOf(
            "My Issuer" to "my name",
            "A:B" to "x:y",
            "a&b" to "c?d",
            "a#b" to "100%",
            "Яндекс" to "пользователь",
            "GitHub" to null,
            null to "octocat",
            null to "x:y",
        ).map { (issuer, name) ->
            OtpAuthUriResult.Account(name = name, issuer = issuer, config = config)
        }

        val actual = expected.map { account ->
            parser.parse(
                sut.encode(name = account.name, issuer = account.issuer, config = config).value,
            )
        }

        assertEquals(expected, actual)
    }
}
