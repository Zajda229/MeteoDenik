package cz.utb.meteodenik.model

data class Mesto(
    val id: Int,
    val nazev: String,
    val teplota: Double? = null,
    val souradnice: Souradnice? = null
)

data class Souradnice(val sirka: Double, val delka: Double)
