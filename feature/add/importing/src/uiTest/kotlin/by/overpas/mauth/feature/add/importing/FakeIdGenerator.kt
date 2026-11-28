package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.db.IdGenerator

class FakeIdGenerator(private val prefix: String = "test_id") : IdGenerator {

    private var count = 0

    override fun generate(): String =
        "$prefix-${++count}"
}
