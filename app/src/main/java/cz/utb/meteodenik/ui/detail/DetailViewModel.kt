package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val nacitaSe: Boolean = false,
    val pocasi: MeteoZaznam? = null,
    val chyba: DuvodSelhani? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    podleId: (Int) -> Mesto?,
    private val repository: MeteoRepository
) : ViewModel() {
    val mesto = podleId(savedStateHandle.toRoute<Detail>().mestoId)
    private val _stav = MutableStateFlow(DetailUiState())
    val stav = _stav.asStateFlow()

    init {
        nacti()
    }

    fun nacti() {
        val souradnice = mesto?.souradnice ?: return
        if (_stav.value.nacitaSe) return
        _stav.value = _stav.value.copy(nacitaSe = true, chyba = null)
        viewModelScope.launch {
            _stav.value = when (val vysledek = repository.aktualniPocasi(souradnice)) {
                is VysledekSite.Uspech -> DetailUiState(pocasi = vysledek.data)
                is VysledekSite.Selhani -> DetailUiState(
                    pocasi = _stav.value.pocasi,
                    chyba = vysledek.duvod
                )
            }
        }
    }

    companion object {
        fun factory(podleId: (Int) -> Mesto?) = viewModelFactory {
            initializer { DetailViewModel(createSavedStateHandle(), podleId, Repozitare.meteo) }
        }
    }
}
