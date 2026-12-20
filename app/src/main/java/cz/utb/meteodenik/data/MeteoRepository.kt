package cz.utb.meteodenik.data

import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.ZaznamEntity
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.toDomain
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.Souradnice
import cz.utb.meteodenik.model.StavPocasi
import java.time.LocalDateTime
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class MestoSPocasim(val mesto: Mesto, val pocasi: MeteoZaznam?)

sealed interface VysledekPridani {
    data object Pridano : VysledekPridani
    data object Duplikat : VysledekPridani
    data object Nenalezeno : VysledekPridani
    data class Chyba(val duvod: DuvodSelhani) : VysledekPridani
}

data class NalezeneMesto(val nazev: String, val zeme: String?, val sirka: Double, val delka: Double)

interface MeteoRepository {
    suspend fun hledej(nazev: String): VysledekSite<List<NalezeneMesto>>
    fun sledujMesta(): Flow<List<MestoSPocasim>>
    suspend fun obnov(mestoId: Int? = null): DuvodSelhani?
    suspend fun pridej(nazev: String): VysledekPridani
    suspend fun smaz(id: Int)
}

internal class MeteoRepositoryImpl @Inject constructor(
    private val dao: MestoDao,
    private val meteo: MeteoApi,
    private val geo: GeoApi
) : MeteoRepository {
    private val obnova = Mutex()

    override suspend fun hledej(nazev: String) = bezpecneVolani {
        geo.hledej(nazev, pocet = 8).results.map { NalezeneMesto(it.name, it.country, it.latitude, it.longitude) }
    }

    override fun sledujMesta(): Flow<List<MestoSPocasim>> = dao.sledujMestaSMerenimi().map { radky ->
        radky.map { (mesto, mereni) ->
            MestoSPocasim(
                Mesto(mesto.id, mesto.nazev, souradnice = Souradnice(mesto.sirka, mesto.delka)),
                mereni.maxByOrNull { it.zmerenoV }?.let {
                    MeteoZaznam(
                        it.zmerenoV.toString().replace('T', ' '),
                        it.teplotaC, it.vlhkostProcent, it.rychlostVetruKmH,
                        StavPocasi.entries.firstOrNull { stav -> stav.name == it.kodStavu }
                            ?: StavPocasi.NEZNAMY
                    )
                }
            )
        }
    }

    override suspend fun obnov(mestoId: Int?): DuvodSelhani? = obnova.withLock {
        android.util.Log.d("Vlakna", "Repository: ${Thread.currentThread().name}")
        var prvniChyba: DuvodSelhani? = null
        for (mesto in dao.nactiMesta().filter { mestoId == null || it.id == mestoId }) {
            val vysledek = bezpecneVolani {
                val odpoved = meteo.aktualniPocasi(mesto.sirka, mesto.delka)
                val pocasi = odpoved.toDomain()
                ZaznamEntity(
                    mestoId = mesto.id,
                    zmerenoV = LocalDateTime.parse(odpoved.current.time),
                    teplotaC = pocasi.teplotaC,
                    vlhkostProcent = pocasi.vlhkostProcent,
                    rychlostVetruKmH = pocasi.rychlostVetruKmH,
                    kodStavu = pocasi.stav.name
                )
            }
            when (vysledek) {
                is VysledekSite.Uspech -> dao.ulozZaznam(vysledek.data)
                is VysledekSite.Selhani -> if (prvniChyba == null) prvniChyba = vysledek.duvod
            }
        }
        prvniChyba
    }

    override suspend fun pridej(nazev: String): VysledekPridani {
        val klic = nazev.lowercase(Locale.ROOT)
        if (dao.existujeNazev(klic)) return VysledekPridani.Duplikat
        val souradnice = when (val vysledek = bezpecneVolani { geo.hledej(nazev).results.firstOrNull() }) {
            is VysledekSite.Uspech -> vysledek.data ?: return VysledekPridani.Nenalezeno
            is VysledekSite.Selhani -> return VysledekPridani.Chyba(vysledek.duvod)
        }
        val id = dao.vlozMesto(MestoEntity(nazev = nazev, klicNazvu = klic,
            sirka = souradnice.latitude, delka = souradnice.longitude))
        return if (id == -1L) VysledekPridani.Duplikat else VysledekPridani.Pridano
    }

    override suspend fun smaz(id: Int) = dao.smazMesto(id)
}
