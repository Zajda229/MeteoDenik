package cz.utb.meteodenik.ui

import androidx.lifecycle.ViewModelStore
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MestoSPocasim
import cz.utb.meteodenik.data.Nastaveni
import cz.utb.meteodenik.data.VysledekPridani
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.StavPocasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {
    @Test fun chybaObnovyPonechaDataAZmenySeProjeviZFlow() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val pocasi = MeteoZaznam("2026-12-08 12:00", 3.2, 90, 2.0, StavPocasi.MLHA)
            val radek = MestoSPocasim(Mesto(42, "Praha"), pocasi)
            val repository = FakeRepository(MutableStateFlow(listOf(radek)))
            val nastaveni = object : Nastaveni {
                override val fahrenheit = MutableStateFlow(false)
                override suspend fun prepniJednotku() { fahrenheit.value = !fahrenheit.value }
            }
            val vm = MestaViewModel(repository, nastaveni)
            store.put("mesta", vm)
            backgroundScope.launch { vm.stav.collect {} }
            runCurrent()

            assertEquals(DuvodSelhani.BEZ_PRIPOJENI, vm.stav.value.chyba)
            assertEquals(pocasi, vm.stav.value.pocasi[42])

            vm.prepniJednotku()
            vm.pridatMesto("  Brno  ")
            runCurrent()
            assertTrue(vm.stav.value.fahrenheit)
            assertEquals(listOf("Praha", "Brno"), vm.stav.value.mesta.map { it.nazev })
            vm.smazatMesto(42)
            runCurrent()
            assertEquals(listOf("Brno"), vm.stav.value.mesta.map { it.nazev })
        } finally {
            store.clear()
            runCurrent()
            Dispatchers.resetMain()
        }
    }

    private class FakeRepository(private val mesta: MutableStateFlow<List<MestoSPocasim>>) : MeteoRepository {
        override suspend fun hledej(nazev: String) = error("Neočekávané hledání")
        override fun sledujMesta() = mesta
        override suspend fun obnov(mestoId: Int?) = DuvodSelhani.BEZ_PRIPOJENI
        override suspend fun pridej(nazev: String): VysledekPridani {
            mesta.value += MestoSPocasim(Mesto(43, nazev), null)
            return VysledekPridani.Pridano
        }
        override suspend fun smaz(id: Int) {
            mesta.value = mesta.value.filterNot { it.mesto.id == id }
        }
    }
}
