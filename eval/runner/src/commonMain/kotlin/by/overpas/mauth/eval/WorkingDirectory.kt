package by.overpas.mauth.eval

private val NON_LITERAL = Regex("""[$*?\[~`(]""")

internal class WorkingDirectory(private val path: String?) {

    fun resolve(target: String): String? =
        target
            .takeUnless { it.isEmpty() || NON_LITERAL.containsMatchIn(it) }
            ?.let { if (it.startsWith("/")) it else path?.let { dir -> "$dir/$it" } }
            ?.normalized()

    private fun String.normalized(): String =
        split("/")
            .fold(emptyList<String>()) { parts, part ->
                when (part) {
                    "", "." -> parts
                    ".." -> parts.dropLast(1)
                    else -> parts + part
                }
            }
            .joinToString(separator = "/", prefix = "/")
}
