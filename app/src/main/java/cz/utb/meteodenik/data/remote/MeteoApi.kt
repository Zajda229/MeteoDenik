package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

internal interface MeteoApi {
    @GET("v1/forecast")
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,
        @Query("longitude") delka: Double,
        @Query("current") promenne: String =
            "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("timezone") zona: String = "auto"
    ): PredpovedDto
}

@Serializable
internal data class PredpovedDto(val current: AktualneDto)

@Serializable
internal data class AktualneDto(
    val time: String,
    @SerialName("temperature_2m") val teplotaC: Double,
    @SerialName("relative_humidity_2m") val vlhkostProcent: Int,
    @SerialName("wind_speed_10m") val rychlostVetruKmH: Double,
    @SerialName("weather_code") val kodPocasi: Int
)

internal fun PredpovedDto.toDomain() = MeteoZaznam(
    lokalniCas = current.time.replace('T', ' '),
    teplotaC = current.teplotaC,
    vlhkostProcent = current.vlhkostProcent,
    rychlostVetruKmH = current.rychlostVetruKmH,
    stav = when (current.kodPocasi) {
        0 -> StavPocasi.JASNO
        1, 2 -> StavPocasi.POLOJASNO
        3 -> StavPocasi.ZATAZENO
        45, 48 -> StavPocasi.MLHA
        51, 53, 55, 56, 57 -> StavPocasi.MRHOLENI
        61, 63, 65, 66, 67 -> StavPocasi.DEST
        71, 73, 75, 77, 85, 86 -> StavPocasi.SNEZENI
        80, 81, 82 -> StavPocasi.PREHANKY
        95, 96, 99 -> StavPocasi.BOURKA
        else -> StavPocasi.NEZNAMY
    }
)
