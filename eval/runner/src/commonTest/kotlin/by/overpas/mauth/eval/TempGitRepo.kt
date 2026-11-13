package by.overpas.mauth.eval

internal class TempGitRepo {

    private val root = "mktemp -d".execOrThrow()

    val path = "$root/project"

    init {
        "git init -q -b main ${path.quoted()}".execOrThrow()
        git(dir = path, command = "commit -q --allow-empty -m initial")
    }

    fun git(
        dir: String,
        command: String,
    ): String =
        "git -C ${dir.quoted()} -c user.name=eval -c user.email=eval@example.com $command"
            .execOrThrow()

    fun commit(
        dir: String,
        message: String,
    ): String {
        git(dir, "commit -q --allow-empty -m $message")
        return git(dir, "rev-parse HEAD")
    }

    fun delete() {
        "rm -rf ${root.quoted()}".exec()
    }
}
