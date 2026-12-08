package cz.utb.meteodenik.model

data class MeteoZaznam(
    val lokalniCas: String,
    val teplotaC: Double,
    val vlhkostProcent: Int,
    val rychlostVetruKmH: Double,
    val stav: StavPocasi
)

enum class StavPocasi {
    JASNO, POLOJASNO, ZATAZENO, MLHA, MRHOLENI, DEST, SNEZENI, PREHANKY, BOURKA, NEZNAMY
}
