package cz.utb.meteodenik.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Nastaveni
import cz.utb.meteodenik.data.VysledekPridani
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,
    private val nastaveni: Nastaveni
) : ViewModel() {
    private val akce = MutableStateFlow(MestaUiState())

    private var obnova: Job? = null

    val stav = combine(repository.sledujMesta(), nastaveni.fahrenheit, akce) { radky, fahrenheit, stav ->
        stav.copy(
            mesta = radky.map { it.mesto },
            pocasi = radky.mapNotNull { radek -> radek.pocasi?.let { radek.mesto.id to it } }.toMap(),
            fahrenheit = fahrenheit
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MestaUiState())

    init {
        obnov()
    }

    fun obnov() {
        if (akce.value.nacitaSe) return
        akce.update { it.copy(nacitaSe = true, chyba = null) }
        obnova = viewModelScope.launch {
            try {
                if (android.os.Build.VERSION.SDK_INT > 0) android.util.Log.d("Vlakna", "Před obnovou: ${Thread.currentThread().name}")
                val chyba = repository.obnov()
                if (android.os.Build.VERSION.SDK_INT > 0) android.util.Log.d("Vlakna", "Po obnově: ${Thread.currentThread().name}")
                akce.update { it.copy(chyba = chyba) }
            } finally {
                akce.update { it.copy(nacitaSe = false) }
            }
        }
    }

    fun pridatMesto(vstup: String) {
        val nazev = vstup.trim()
        if (nazev.isEmpty() || akce.value.pridavaSe) return
        akce.update { it.copy(pridavaSe = true, vysledekPridani = null) }
        viewModelScope.launch {
            val vysledek = try {
                val vysledek = repository.pridej(nazev)
                akce.update { it.copy(vysledekPridani = vysledek) }
                vysledek
            } finally {
                akce.update { it.copy(pridavaSe = false) }
            }
            if (vysledek == VysledekPridani.Pridano) {
                obnova?.join()
                obnov()
            }
        }
    }

    fun smazatMesto(id: Int) {
        viewModelScope.launch { repository.smaz(id) }
    }

    fun zrusitChybu() {
        akce.update { it.copy(vysledekPridani = null) }
    }

    fun prepniJednotku() {
        viewModelScope.launch { nastaveni.prepniJednotku() }
    }
}
