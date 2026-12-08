package cz.utb.meteodenik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.StavPocasi

@Composable
internal fun DuvodSelhani.textProUzivatele(): String = stringResource(
    when (this) {
        DuvodSelhani.BEZ_PRIPOJENI -> R.string.pocasi_chyba_pripojeni
        DuvodSelhani.SERVER_NEODPOVIDA -> R.string.pocasi_chyba_timeout
        DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.pocasi_chyba_limit
        DuvodSelhani.CHYBA_POZADAVKU -> R.string.pocasi_chyba_pozadavek
        DuvodSelhani.CHYBA_SERVERU -> R.string.pocasi_chyba_server
        DuvodSelhani.NEPLATNA_ODPOVED -> R.string.pocasi_chyba_odpoved
        DuvodSelhani.JINA_CHYBA_SITE -> R.string.pocasi_chyba_jina
    }
)

@Composable
internal fun StavPocasi.textProUzivatele(): String = stringResource(
    when (this) {
        StavPocasi.JASNO -> R.string.pocasi_jasno
        StavPocasi.POLOJASNO -> R.string.pocasi_polojasno
        StavPocasi.ZATAZENO -> R.string.pocasi_zatazeno
        StavPocasi.MLHA -> R.string.pocasi_mlha
        StavPocasi.MRHOLENI -> R.string.pocasi_mrholeni
        StavPocasi.DEST -> R.string.pocasi_dest
        StavPocasi.SNEZENI -> R.string.pocasi_snezeni
        StavPocasi.PREHANKY -> R.string.pocasi_prehanky
        StavPocasi.BOURKA -> R.string.pocasi_bourka
        StavPocasi.NEZNAMY -> R.string.pocasi_nezname
    }
)

@Composable
internal fun PocasiChyba(chyba: DuvodSelhani, onZkusitZnovu: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(chyba.textProUzivatele(), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onZkusitZnovu) {
            Text(stringResource(R.string.pocasi_zkusit_znovu))
        }
    }
}

@Composable
internal fun formatTeploty(celsius: Double, fahrenheit: Boolean): String =
    if (fahrenheit) stringResource(R.string.teplota_format_f, celsius * 9 / 5 + 32)
    else stringResource(R.string.teplota_format, celsius)
