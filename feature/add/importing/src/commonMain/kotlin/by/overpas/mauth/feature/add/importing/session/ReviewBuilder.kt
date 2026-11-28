package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import dev.zacsweers.metro.Inject

@Inject
internal class ReviewBuilder(private val otpDb: OtpDb) {

    suspend fun build(batches: Map<Int, List<GoogleMigrationAccount>>): ReviewData {
        val accounts = batches.entries
            .sortedBy { entry -> entry.key }
            .flatMap { entry -> entry.value }
        val supported = accounts.asSequence()
            .filterIsInstance<GoogleMigrationAccount.Supported>()
            .distinctBy { account -> account.config.secret }
            .mapIndexed { index, account -> ReviewAccount(key = index, account = account) }
            .toList()
        val (skipped, fresh) = supported.partition { reviewAccount ->
            otpDb.hasSecret(reviewAccount.account.config.secret)
        }
        return ReviewData(
            fresh = fresh,
            skipped = skipped,
            unsupported = accounts.filterIsInstance<GoogleMigrationAccount.Unsupported>(),
        )
    }
}
