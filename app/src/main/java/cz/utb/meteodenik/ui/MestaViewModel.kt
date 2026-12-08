package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.MeteoZaznam
import kotlinx.coroutines.launch
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MestaUiState(
    val mesta: List<Mesto> = UKAZKOVA_MESTA,
    val jeDuplikat: Boolean = false,
    val dalsiId: Int = 4,
    val pocasi: Map<Int, MeteoZaznam> = emptyMap(),
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

class MestaViewModel(private val repository: MeteoRepository = Repozitare.meteo) : ViewModel() {
    private val _stav = MutableStateFlow(MestaUiState())
    val stav: StateFlow<MestaUiState> = _stav.asStateFlow()

    fun podleId(id: Int): Mesto? = stav.value.mesta.find { it.id == id }

    fun obnov(obnovit: Boolean = true) {
        if (_stav.value.nacitaSe) return
        _stav.update { it.copy(nacitaSe = true, chyba = null) }
        val sledovanaMesta = _stav.value.mesta
        viewModelScope.launch {
            var prvniChyba: DuvodSelhani? = null
            try {
                for (mesto in sledovanaMesta) {
                    val souradnice = podleId(mesto.id)?.souradnice ?: continue
                    when (val vysledek = repository.aktualniPocasi(souradnice, obnovit)) {
                        is VysledekSite.Uspech -> _stav.update {
                            if (it.mesta.any { aktualni -> aktualni.id == mesto.id }) {
                                it.copy(pocasi = it.pocasi + (mesto.id to vysledek.data))
                            } else it
                        }
                        is VysledekSite.Selhani -> {
                            if (podleId(mesto.id) != null && prvniChyba == null) {
                                prvniChyba = vysledek.duvod
                            }
                        }
                    }
                }
            } finally {
                _stav.update { it.copy(nacitaSe = false, chyba = prvniChyba) }
            }
        }
    }

    fun pridatMesto(vstup: String): Boolean {
        val nazev = vstup.trim()
        if (nazev.isEmpty()) return false
        val stav = _stav.value
        if (stav.mesta.any { it.nazev.equals(nazev, ignoreCase = true) }) {
            _stav.update { it.copy(jeDuplikat = true) }
            return false
        }
        _stav.update { it.copy(mesta = it.mesta + Mesto(it.dalsiId, nazev),
            dalsiId = it.dalsiId + 1, jeDuplikat = false) }
        return true
    }

    fun smazatMesto(id: Int) {
        _stav.update { it.copy(mesta = it.mesta.filterNot { mesto -> mesto.id == id }, pocasi = it.pocasi - id) }
    }

    fun zrusitChybu() { _stav.update { it.copy(jeDuplikat = false) } }

    companion object {
        val Factory = viewModelFactory {
            initializer { MestaViewModel().apply { obnov(obnovit = false) } }
        }
    }

    override fun onCleared() {
        Log.d("Stav", "onCleared")
        super.onCleared()
    }
}
