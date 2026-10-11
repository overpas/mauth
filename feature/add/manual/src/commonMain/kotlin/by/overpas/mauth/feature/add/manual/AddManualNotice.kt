package by.overpas.mauth.feature.add.manual

sealed interface AddManualNotice {

    val id: Int

    data class StoreError(override val id: Int) : AddManualNotice
}

internal fun AddManualStore.State.toNotice(): AddManualNotice? =
    when (val failure = saveFailure) {
        is AddManualStore.SaveFailure.StoreError -> {
            AddManualNotice.StoreError(failure.id)
        }

        null -> {
            null
        }
    }
