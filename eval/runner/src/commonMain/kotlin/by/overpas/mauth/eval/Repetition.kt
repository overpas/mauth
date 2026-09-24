package by.overpas.mauth.eval

internal data class Repetition(
    val case: Case,
    val number: Int,
) {

    val label: String = "${case.id} rep $number"

    val branch: String = "${case.id}_$number"
}
