package by.overpas.mauth.core.db

import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType

/**
 * TEMPORARY. Nothing in the app can add an OTP entry yet, so a fresh install starts with an empty
 * database and the OTP screen renders an empty string — a blank screen. Seeding a few entries on
 * first run keeps the app demoable until an "add account" flow exists. Delete this file, its test
 * and its call site in [by.overpas.mauth.core.db.di.DbProviders] once entries can be added for real.
 *
 * The first secret is the `JBSWY3DPEHPK3PXP` test vector, so the codes shown match what any other
 * authenticator app produces for it.
 */
internal fun OtpEntriesQueries.insertMockEntriesIfEmpty() {
    if (getAllOtpEntries().executeAsList().isNotEmpty()) return

    insertOtpEntry(
        id = "mock-totp-sha1",
        otpType = OtpType.TOTP.name,
        name = "alice@example.com",
        issuer = "Example",
        note = null,
        secret = byteArrayOf(0x48, 0x65, 0x6C, 0x6C, 0x6F, 0x21, 0xDE.toByte(), 0xAD.toByte(), 0xBE.toByte(), 0xEF.toByte()),
        digits = 6,
        hashingAlgorithm = HashingAlgorithm.SHA1.name,
        counter = null,
        period = 30,
        usageCount = 0,
    ).value

    insertOtpEntry(
        id = "mock-totp-sha256",
        otpType = OtpType.TOTP.name,
        name = "bob@example.com",
        issuer = "Longer Period Example",
        note = null,
        secret = byteArrayOf(0x12, 0x34, 0x56, 0x78, 0x90.toByte(), 0x12, 0x34, 0x56, 0x78, 0x90.toByte()),
        digits = 8,
        hashingAlgorithm = HashingAlgorithm.SHA256.name,
        counter = null,
        period = 60,
        usageCount = 0,
    ).value

    insertOtpEntry(
        id = "mock-hotp-sha1",
        otpType = OtpType.HOTP.name,
        name = "carol@example.com",
        issuer = "Counter Example",
        note = null,
        secret = byteArrayOf(0x31, 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39, 0x30),
        digits = 6,
        hashingAlgorithm = HashingAlgorithm.SHA1.name,
        counter = 0,
        period = null,
        usageCount = 0,
    ).value
}
