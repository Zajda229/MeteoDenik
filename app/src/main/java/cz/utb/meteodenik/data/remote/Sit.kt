package cz.utb.meteodenik.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

internal object Sit {
    private val json = Json { ignoreUnknownKeys = true }
    private val klient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private fun retrofit(url: String): Retrofit = Retrofit.Builder()
        .baseUrl(url)
        .client(klient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val meteoApi: MeteoApi by lazy {
        retrofit("https://api.open-meteo.com/").create(MeteoApi::class.java)
    }

    val geoApi: GeoApi by lazy {
        retrofit("https://geocoding-api.open-meteo.com/").create(GeoApi::class.java)
    }
}
