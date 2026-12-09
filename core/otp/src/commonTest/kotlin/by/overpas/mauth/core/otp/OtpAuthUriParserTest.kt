package by.overpas.mauth.core.otp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

class OtpAuthUriParserTest {

    private val secretText = "JBSWY3DPEHPK3PXP"
    private val secret = Secret(secretText.base32DecodeNoPadding())
    private val sut = OtpAuthUriParser()

    @Test
    fun `totp uri with all values becomes an account`() {
        val text = "otpauth://totp/GitHub:octocat@example.com?secret=$secretText&issuer=GitHub" +
            "&algorithm=SHA256&digits=8&period=60"
        val expected = OtpAuthUriResult.Account(
            name = "octocat@example.com",
            issuer = "GitHub",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA256,
                digits = 8,
                secret = secret,
                period = 60.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `hotp uri with all values becomes an account`() {
        val text =
            "otpauth://hotp/GitHub:octocat?secret=$secretText&algorithm=SHA512&digits=7&counter=42"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = "GitHub",
            config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA512,
                digits = 7,
                secret = secret,
                counter = 42L,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `missing values take defaults for totp`() {
        val text = "otpauth://totp/octocat?secret=$secretText"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `missing values take defaults for hotp`() {
        val text = "otpauth://hotp/octocat?secret=$secretText"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                counter = 0L,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `issuer value wins over label prefix`() {
        val text = "otpauth://totp/Old:octocat?secret=$secretText&issuer=New"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = "New",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `issuer comes from the label prefix when no issuer value`() {
        val text = "otpauth://totp/Old:octocat?secret=$secretText"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = "Old",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `label and values are url decoded and trimmed`() {
        val text =
            "otpauth://totp/My%20Site%3A%20octo%40cat?secret=$secretText&issuer=%20Caf%C3%A9%20"
        val expected = OtpAuthUriResult.Account(
            name = "octo@cat",
            issuer = "Café",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `lowercase secret with spaces and padding is accepted`() {
        val text = "otpauth://totp/octocat?secret=jbsw%20y3dp%20ehpk%203pxp%3D%3D%3D%3D"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `plus in a value stands for a space`() {
        val text = "otpauth://totp/octocat?secret=JBSW+Y3DP+EHPK+3PXP&issuer=My+Site"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = "My Site",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `scheme and type are case insensitive and the text is trimmed`() {
        val text = "  OTPAUTH://TOTP/octocat?secret=$secretText\n"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `issuer without name becomes an account`() {
        val text = "otpauth://totp/?secret=$secretText&issuer=GitHub"
        val expected = OtpAuthUriResult.Account(
            name = null,
            issuer = "GitHub",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `no name and no issuer is not an account`() {
        val text = "otpauth://totp/?secret=$secretText"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `plain text is not an account`() {
        val text = "https://example.com"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `migration uri is not an account`() {
        val text = "otpauth-migration://offline?data=abc"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `missing secret is not an account`() {
        val text = "otpauth://totp/octocat?issuer=GitHub"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `empty secret is not an account`() {
        val text = "otpauth://totp/octocat?secret="

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `invalid base32 secret is not an account`() {
        val text = "otpauth://totp/octocat?secret=not-base-32!"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `unknown algorithm is not an account`() {
        val text = "otpauth://totp/octocat?secret=$secretText&algorithm=MD5"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `digits below range is not an account`() {
        val text = "otpauth://totp/octocat?secret=$secretText&digits=4"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `digits above range is not an account`() {
        val text = "otpauth://totp/octocat?secret=$secretText&digits=10"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `digits at the lower bound are accepted`() {
        val text = "otpauth://totp/octocat?secret=$secretText&digits=5"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 5,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `digits at the upper bound are accepted`() {
        val text = "otpauth://totp/octocat?secret=$secretText&digits=9"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 9,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `period of zero is not an account`() {
        val text = "otpauth://totp/octocat?secret=$secretText&period=0"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `period above one hour is not an account`() {
        val text = "otpauth://totp/octocat?secret=$secretText&period=3601"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `period of one hour is accepted`() {
        val text = "otpauth://totp/octocat?secret=$secretText&period=3600"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 3600.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `period of one second is accepted`() {
        val text = "otpauth://totp/octocat?secret=$secretText&period=1"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 1.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `negative counter is not an account`() {
        val text = "otpauth://hotp/octocat?secret=$secretText&counter=-1"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `counter above int range is not an account`() {
        val text = "otpauth://hotp/octocat?secret=$secretText&counter=2147483648"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `counter that is not a whole number is not an account`() {
        val text = "otpauth://hotp/octocat?secret=$secretText&counter=1.5"

        val actual = sut.parse(text)

        assertEquals(OtpAuthUriResult.NotAnAccount, actual)
    }

    @Test
    fun `counter at the upper bound is accepted`() {
        val text = "otpauth://hotp/octocat?secret=$secretText&counter=2147483647"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = null,
            config = HotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                counter = 2_147_483_647L,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `a stray percent sign stays in the text`() {
        val text = "otpauth://totp/100%25%zz?secret=$secretText"
        val expected = OtpAuthUriResult.Account(
            name = "100%%zz",
            issuer = null,
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }

    @Test
    fun `an issuer with a colon is kept whole and the name is the rest of the label`() {
        val text = "otpauth://totp/A%3AB:octocat?secret=$secretText&issuer=A%3AB"
        val expected = OtpAuthUriResult.Account(
            name = "octocat",
            issuer = "A:B",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = secret,
                period = 30.seconds,
            ),
        )

        val actual = sut.parse(text)

        assertEquals(expected, actual)
    }
}
