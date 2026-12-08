package cz.utb.meteodenik.ui

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.VysledekPridani
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto

data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val pocasi: Map<Int, MeteoZaznam> = emptyMap(),
    val fahrenheit: Boolean = false,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null,
    val pridavaSe: Boolean = false,
    val vysledekPridani: VysledekPridani? = null
)
