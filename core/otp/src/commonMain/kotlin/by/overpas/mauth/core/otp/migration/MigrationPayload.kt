package by.overpas.mauth.core.otp.migration

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber

@Serializable
internal data class MigrationPayload(
    @ProtoNumber(1) val otpParameters: List<MigrationOtpParameters> = emptyList(),
    @ProtoNumber(2) val version: Int = 0,
    @ProtoNumber(3) val batchSize: Int = 0,
    @ProtoNumber(4) val batchIndex: Int = 0,
    @ProtoNumber(5) val batchId: Int = 0,
)
