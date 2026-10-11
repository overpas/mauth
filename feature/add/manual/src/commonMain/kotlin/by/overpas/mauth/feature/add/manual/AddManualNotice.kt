package by.overpas.mauth.feature.add.manual

sealed interface AddManualNotice {

    val id: Int

    data class InvalidFields(
        override val id: Int,
        val count: Int,
    ) : AddManualNotice

    data class StoreError(override val id: Int) : AddManualNotice
}

internal fun AddManualStore.State.toNotice(): AddManualNotice? =
    when (val failure = saveFailure) {
        is AddManualStore.SaveFailure.InvalidFields -> {
            val count = listOfNotNull(nameError, secretError, counterError).size
            if (count > 0) AddManualNotice.InvalidFields(failure.id, count) else null
        }

        is AddManualStore.SaveFailure.StoreError -> {
            AddManualNotice.StoreError(failure.id)
        }

        null -> {
            null
        }
    }
