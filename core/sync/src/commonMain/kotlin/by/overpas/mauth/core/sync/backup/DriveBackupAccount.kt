package by.overpas.mauth.core.sync.backup

import kotlinx.serialization.Serializable

@Serializable
internal data class DriveBackupAccount(
    val id: String,
    val issuer: String? = null,
    val name: String? = null,
    val secret: String,
    val type: String,
    val algorithm: String,
    val digits: Int,
    val period: Long? = null,
    val counter: Long? = null,
    val note: String? = null,
    val updatedAt: Long,
)
