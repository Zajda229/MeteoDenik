package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplota: Double? = null,
    val souradnice: Souradnice? = null
)

data class Souradnice(val sirka: Double, val delka: Double)

val UKAZKOVA_MESTA = listOf(
    Mesto(1, "Zlín", souradnice = Souradnice(49.2265, 17.6683)),
    Mesto(2, "Brno", souradnice = Souradnice(49.1951, 16.6068)),
    Mesto(3, "Ostrava", souradnice = Souradnice(49.8209, 18.2625))
)
