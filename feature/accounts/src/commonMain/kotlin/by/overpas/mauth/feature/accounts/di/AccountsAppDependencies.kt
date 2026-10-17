package by.overpas.mauth.feature.accounts.di

import by.overpas.mauth.core.otp.RefreshingOtpGenerator
import by.overpas.mauth.core.platform.SecureClipboard
import by.overpas.mauth.feature.add.scan.di.ScanAppDependencies

interface AccountsAppDependencies : ScanAppDependencies {

    val otpGenerator: RefreshingOtpGenerator

    val secureClipboard: SecureClipboard
}
