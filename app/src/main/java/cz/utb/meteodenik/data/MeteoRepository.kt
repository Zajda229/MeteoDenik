package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Souradnice
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface MeteoRepository {
    suspend fun aktualniPocasi(
        souradnice: Souradnice,
        obnovit: Boolean = false
    ): VysledekSite<MeteoZaznam>
}

internal class SitoveMeteoRepository(private val api: MeteoApi) : MeteoRepository {
    private val cache = mutableMapOf<Souradnice, MeteoZaznam>()
    private val mutex = Mutex()

    override suspend fun aktualniPocasi(
        souradnice: Souradnice,
        obnovit: Boolean
    ): VysledekSite<MeteoZaznam> = mutex.withLock {
        if (!obnovit) {
            cache[souradnice]?.let { return@withLock VysledekSite.Uspech(it) }
        }
        bezpecneVolani {
            api.aktualniPocasi(souradnice.sirka, souradnice.delka)
                .toDomain()
                .also { cache[souradnice] = it }
        }
    }
}

object Repozitare {
    val meteo: MeteoRepository by lazy { SitoveMeteoRepository(Sit.meteoApi) }
}
