package cz.utb.meteodenik.cv04.prehled

data class Mesto(
    var nazev: String? = null,
    var teplota: Double? = null
) {
    fun popis(): String {
        val jmeno = nazev ?: return "neznámé"
        val t = teplota ?: return "neznámé"

        return "$jmeno: $t C"
    }
}

class Prehled {
    var nacita: Boolean = false
    var chyba: Boolean = false
    var prazdno: Boolean = false
    var mesta: MutableList<Mesto> = mutableListOf()

    fun textStavu(): String = when {
        nacita -> "Načítám…"
        chyba -> "Chyba"
        prazdno -> "Nic tu není"
        else -> "Měst: ${mesta.size}"
    }

    fun nejteplejsi(): Mesto? =
        mesta
            .filter { it.teplota != null }
            .maxByOrNull { it.teplota ?: Double.NEGATIVE_INFINITY }

    fun vypis() {
        mesta.forEach { println(it.popis()) }

        println(textStavu())

        nejteplejsi()?.let { mesto ->
            println("Nejtepleji: ${mesto.nazev} (${mesto.teplota} C)")
        }
    }
}

fun main() {
    val p = Prehled()

    p.mesta.addAll(
        listOf(
            Mesto("Zlín", 21.4),
            Mesto("Brno", 23.0),
            Mesto("Otrokovice", 20.9)
        )
    )

    p.vypis()
}