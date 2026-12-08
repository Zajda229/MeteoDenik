package cz.utb.meteodenik.data

import android.util.Log
import cz.utb.meteodenik.BuildConfig
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

sealed interface VysledekSite<out T> {
    data class Uspech<T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

enum class DuvodSelhani {
    BEZ_PRIPOJENI, SERVER_NEODPOVIDA, PRILIS_MNOHO_DOTAZU, CHYBA_POZADAVKU,
    CHYBA_SERVERU, NEPLATNA_ODPOVED, JINA_CHYBA_SITE
}

internal suspend fun <T> bezpecneVolani(blok: suspend () -> T): VysledekSite<T> = try {
    VysledekSite.Uspech(blok())
} catch (e: CancellationException) {
    throw e
} catch (e: UnknownHostException) {
    selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
} catch (e: NoRouteToHostException) {
    selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
} catch (e: SocketTimeoutException) {
    selhani(DuvodSelhani.SERVER_NEODPOVIDA, e)
} catch (e: HttpException) {
    val duvod = when (e.code()) {
        429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
        in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
        else -> DuvodSelhani.CHYBA_SERVERU
    }
    selhani(duvod, e)
} catch (e: SerializationException) {
    selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)
} catch (e: java.time.format.DateTimeParseException) {
    selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)
} catch (e: IOException) {
    selhani(DuvodSelhani.JINA_CHYBA_SITE, e)
}

private fun selhani(duvod: DuvodSelhani, chyba: Exception): VysledekSite.Selhani {
    if (BuildConfig.DEBUG) Log.w("MeteoSit", duvod.name, chyba)
    return VysledekSite.Selhani(duvod)
}
