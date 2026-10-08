package by.overpas.mauth.feature.accounts.list

data class AccountItem(
    val id: String,
    val issuer: String?,
    val name: String?,
    val code: String,
    val kind: Kind,
) {

    val title: String
        get() = issuer?.takeIf(String::isNotBlank) ?: name.orEmpty()

    val subtitle: String?
        get() = name?.takeIf { issuer?.isNotBlank() == true && it.isNotBlank() }

    val initial: String
        get() = title.take(1).uppercase()

    val groupedCode: String
        get() = groupCode(code)

    sealed interface Kind {

        data class Totp(
            val secondsLeft: Int,
            val periodSeconds: Int,
        ) : Kind

        data class Hotp(val counter: Long) : Kind
    }
}
