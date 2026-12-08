package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Nastaveni
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val mesto: Mesto? = null,
    val nacitaSe: Boolean = false,
    val pocasi: MeteoZaznam? = null,
    val chyba: DuvodSelhani? = null,
    val fahrenheit: Boolean = false
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MeteoRepository,
    nastaveni: Nastaveni
) : ViewModel() {
    private val mestoId = savedStateHandle.toRoute<Detail>().mestoId
    private val akce = MutableStateFlow(DetailUiState())

    val stav = combine(repository.sledujMesta(), nastaveni.fahrenheit, akce) { radky, fahrenheit, stav ->
        val radek = radky.find { it.mesto.id == mestoId }
        stav.copy(mesto = radek?.mesto, pocasi = radek?.pocasi, fahrenheit = fahrenheit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    fun nacti() {
        if (akce.value.nacitaSe) return
        akce.update { it.copy(nacitaSe = true, chyba = null) }
        viewModelScope.launch {
            try {
                val chyba = repository.obnov(mestoId)
                akce.update { it.copy(chyba = chyba) }
            } finally {
                akce.update { it.copy(nacitaSe = false) }
            }
        }
    }
}
