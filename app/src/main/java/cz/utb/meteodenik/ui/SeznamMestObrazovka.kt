package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun SeznamMestObrazovka() = MestaObrazovka()

@Composable
fun MestaObrazovka(
    modifier: Modifier = Modifier,
    viewModel: MestaViewModel = viewModel(factory = MestaViewModel.Factory),
    onOtevritMesto: (Mesto) -> Unit = {}
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    // Rozepsaný název je lokální stav vstupu bez obchodních pravidel, proto patří do rememberSaveable v UI.
    var novyNazev by rememberSaveable { mutableStateOf("") }
    MestaObsah(
        mesta = stav.mesta,
        novyNazev = novyNazev,
        onNovyNazevChange = { novyNazev = it; viewModel.zrusitChybu() },
        onPridatMesto = { if (viewModel.pridatMesto(novyNazev)) novyNazev = "" },
        onSmazatMesto = viewModel::smazatMesto,
        onOtevritMesto = onOtevritMesto,
        jeChyba = stav.jeDuplikat,
        modifier = modifier,
        pocasi = stav.pocasi,
        stavPocasi = {
            val chyba = stav.chyba
            when {
                stav.nacitaSe -> LinearProgressIndicator(Modifier.fillMaxWidth())
                chyba != null -> PocasiChyba(chyba, onZkusitZnovu = { viewModel.obnov() })
                else -> TextButton(onClick = { viewModel.obnov() }) {
                    Text(stringResource(R.string.pocasi_obnovit))
                }
            }
        },
        doplnek = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VizitkaKarta(stringResource(R.string.vizitka_jmeno), stringResource(R.string.vizitka_obor),
                    stringResource(R.string.vizitka_email))
                PolohaKarta(onPolohaPovolena = {})
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MestaObsah(
    mesta: List<Mesto>, novyNazev: String,
    onNovyNazevChange: (String) -> Unit, onPridatMesto: () -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    jeChyba: Boolean = false,
    onOtevritMesto: (Mesto) -> Unit = {},
    doplnek: @Composable () -> Unit = {},
    pocasi: Map<Int, MeteoZaznam> = emptyMap(),
    stavPocasi: @Composable () -> Unit = {}
) {
    Scaffold(modifier = modifier.fillMaxSize(), topBar = {
        TopAppBar(title = { Text(stringResource(R.string.mesta_titulek)) })
    }) { padding ->
        Column(Modifier.padding(padding).consumeWindowInsets(padding).imePadding().padding(horizontal = 16.dp)) {
            PridatMestoRadek(novyNazev, onNovyNazevChange, onPridatMesto, jeChyba = jeChyba)
            Text(
                pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),
                modifier = Modifier.padding(vertical = 8.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer).padding(8.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            stavPocasi()
            MestaSeznam(mesta, onSmazatMesto, Modifier.weight(1f), onOtevritMesto, doplnek, pocasi)
        }
    }
}

@Composable
fun PridatMestoRadek(
    nazev: String, onNazevChange: (String) -> Unit, onPridat: () -> Unit,
    modifier: Modifier = Modifier, jeChyba: Boolean = false
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = nazev, onValueChange = onNazevChange,
            modifier = Modifier.weight(1f), singleLine = true,
            label = { Text(stringResource(R.string.mesto_nazev)) }, isError = jeChyba,
            supportingText = if (jeChyba) {{ Text(stringResource(R.string.mesto_duplikat)) }} else null)
        Button(onClick = onPridat, enabled = nazev.isNotBlank()) {
            Text(stringResource(R.string.mesto_pridat))
        }
    }
}

@Composable
fun MestaSeznam(
    mesta: List<Mesto>, onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier, onOtevritMesto: (Mesto) -> Unit = {},
    doplnek: @Composable () -> Unit = {},
    pocasi: Map<Int, MeteoZaznam> = emptyMap()
) {
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "doplnek") { doplnek() }
        if (mesta.isEmpty()) item(key = "prazdny") { Text(stringResource(R.string.mesta_prazdna)) }
        items(mesta, key = { it.id }) { mesto ->
            MestoKarta(
                mesto,
                onSmazat = { onSmazatMesto(mesto.id) },
                onOtevrit = { onOtevritMesto(mesto) },
                pocasi = pocasi[mesto.id]
            )
        }
    }
}

@Composable
fun MestoKarta(
    mesto: Mesto,
    onSmazat: () -> Unit,
    modifier: Modifier = Modifier,
    onOtevrit: () -> Unit = {},
    pocasi: MeteoZaznam? = null
) {
    val popis = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
    Card(onClick = onOtevrit, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(mesto.nazev, style = MaterialTheme.typography.titleLarge)
                Text((pocasi?.teplotaC ?: mesto.teplota)?.let { stringResource(R.string.teplota_format, it) }
                    ?: stringResource(R.string.teplota_neznama), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (pocasi != null) Text(pocasi.stav.textProUzivatele())
            }
            TextButton(onClick = onSmazat, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                .semantics { contentDescription = popis }) { Text(stringResource(R.string.mesto_smazat)) }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestaPreview() { MeteoDenikTheme { MestaObsah(UKAZKOVA_MESTA, "", {}, {}, {}) } }
@Preview(showBackground = true)
@Composable
private fun MestaPrazdnaPreview() { MeteoDenikTheme { MestaObsah(emptyList(), "", {}, {}, {}) } }
@Preview(showBackground = true)
@Composable
private fun MestaChybaPreview() { MeteoDenikTheme { MestaObsah(UKAZKOVA_MESTA, "zlín", {}, {}, {}, jeChyba = true) } }
