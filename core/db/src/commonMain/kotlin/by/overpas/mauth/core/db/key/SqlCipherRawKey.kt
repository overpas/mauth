package by.overpas.mauth.core.db.key

import kotlin.jvm.JvmInline

@JvmInline
internal value class SqlCipherRawKey(val value: String)

internal fun ByteArray.toSqlCipherRawKey(): SqlCipherRawKey =
    SqlCipherRawKey("x'${toHexString(HexFormat.UpperCase)}'")
