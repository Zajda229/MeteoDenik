package cz.utb.meteodenik.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

internal interface GeoApi {
    @GET("v1/search")
    suspend fun hledej(
        @Query("name") nazev: String,
        @Query("count") pocet: Int = 1,
        @Query("language") jazyk: String = "cs"
    ): GeoOdpovedDto
}

@Serializable
internal data class GeoOdpovedDto(val results: List<GeoMestoDto> = emptyList())

@Serializable
internal data class GeoMestoDto(val latitude: Double, val longitude: Double, val name: String, val country: String? = null)
