package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.core.db.IdGenerator

class FakeIdGenerator(private val id: String = "test_id") : IdGenerator {

    override fun generate(): String =
        id
}
