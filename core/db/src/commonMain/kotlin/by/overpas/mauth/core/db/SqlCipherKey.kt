package by.overpas.mauth.core.db

internal fun ByteArray.toSqlCipherRawKey(): String =
    "x'${toHexString(HexFormat.UpperCase)}'"
