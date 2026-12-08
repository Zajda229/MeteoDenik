package cz.utb.meteodenik.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.ui.SdiletTlacitko
import cz.utb.meteodenik.ui.PocasiChyba
import cz.utb.meteodenik.ui.formatTeploty
import cz.utb.meteodenik.ui.textProUzivatele
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun DetailObrazovka(
    mesto: Mesto?,
    onZpet: () -> Unit,
    stav: DetailUiState = DetailUiState(),
    onZkusitZnovu: () -> Unit = {}
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(mesto?.nazev ?: stringResource(R.string.mesto_neexistuje),
                style = MaterialTheme.typography.headlineMedium)
            if (mesto != null) {
                val pocasi = stav.pocasi
                val teplota = pocasi?.teplotaC ?: mesto.teplota
                if (stav.nacitaSe) LinearProgressIndicator(Modifier.fillMaxWidth())
                stav.chyba?.let { PocasiChyba(it, onZkusitZnovu) }
                Text(teplota?.let { formatTeploty(it, stav.fahrenheit) }
                    ?: stringResource(R.string.teplota_neznama))
                if (pocasi != null) {
                    Text(pocasi.stav.textProUzivatele())
                    Text(stringResource(R.string.pocasi_vlhkost, pocasi.vlhkostProcent))
                    Text(stringResource(R.string.pocasi_vitr, pocasi.rychlostVetruKmH))
                    Text(stringResource(R.string.pocasi_cas, pocasi.lokalniCas))
                }
                if (teplota != null) SdiletTlacitko(mesto.nazev, teplota)
                if (stav.chyba == null && !stav.nacitaSe) {
                    TextButton(onClick = onZkusitZnovu) {
                        Text(stringResource(R.string.pocasi_obnovit))
                    }
                }
            }
            Button(onClick = onZpet) { Text(stringResource(R.string.zpet)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailPreview() { MeteoDenikTheme { DetailObrazovka(Mesto(1, "Zlín", 21.4), {}) } }

@Preview(showBackground = true)
@Composable
private fun ChybejiciDetailPreview() { MeteoDenikTheme { DetailObrazovka(null, {}) } }
