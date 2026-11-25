package by.overpas.mauth.core.google.account

import kotlin.jvm.JvmInline

@JvmInline
value class AccessToken(val value: String) {

    override fun toString(): String =
        "AccessToken(redacted)"
}
