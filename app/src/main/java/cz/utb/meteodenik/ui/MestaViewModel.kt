package cz.utb.meteodenik.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MestaUiState(
    val mesta: List<Mesto> = UKAZKOVA_MESTA,
    val jeDuplikat: Boolean = false,
    val dalsiId: Int = 4
)

class MestaViewModel : ViewModel() {
    private val _stav = MutableStateFlow(MestaUiState())
    val stav: StateFlow<MestaUiState> = _stav.asStateFlow()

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
        _stav.update { it.copy(mesta = it.mesta.filterNot { mesto -> mesto.id == id }) }
    }

    fun zrusitChybu() { _stav.update { it.copy(jeDuplikat = false) } }

    override fun onCleared() {
        Log.d("Stav", "onCleared")
        super.onCleared()
    }
}
