package cz.utb.meteodenik.ui

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.UKAZKOVA_MESTA
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

private val MestaSaver = listSaver<List<Mesto>, Any>(
    save = { mesta -> mesta.flatMap { listOf(it.id, it.nazev, it.teplota ?: Double.NaN) } },
    restore = { data -> data.chunked(3).map {
        Mesto(it[0] as Int, it[1] as String, (it[2] as Double).takeUnless { t -> t.isNaN() })
    } }
)

@Composable
fun SeznamMestObrazovka() = MestaObrazovka()

@Composable
fun MestaObrazovka(modifier: Modifier = Modifier) {
    var mesta by rememberSaveable(stateSaver = MestaSaver) { mutableStateOf(UKAZKOVA_MESTA) }
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var jeDuplikat by rememberSaveable { mutableStateOf(false) }
    var dalsiId by rememberSaveable { mutableStateOf(4) }
    val context = LocalContext.current
    MestaObsah(
        mesta = mesta,
        novyNazev = novyNazev,
        onNovyNazevChange = { novyNazev = it; jeDuplikat = false },
        onPridatMesto = {
            val nazev = novyNazev.trim()
            if (nazev.isNotEmpty()) {
                jeDuplikat = mesta.any { it.nazev.equals(nazev, ignoreCase = true) }
                if (!jeDuplikat) {
                    mesta = mesta + Mesto(dalsiId++, nazev)
                    novyNazev = ""
                }
            }
        },
        onSmazatMesto = { id -> mesta = mesta.filterNot { it.id == id } },
        onOtevritMesto = { mesto ->
            context.startActivity(Intent(context, DetailMestaActivity::class.java).apply {
                putExtra(DetailMestaActivity.EXTRA_MESTO, mesto.nazev)
                putExtra(DetailMestaActivity.EXTRA_TEPLOTA, mesto.teplota ?: Double.NaN)
            })
        },
        jeChyba = jeDuplikat,
        modifier = modifier,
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
    doplnek: @Composable () -> Unit = {}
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
            MestaSeznam(mesta, onSmazatMesto, Modifier.weight(1f), onOtevritMesto, doplnek)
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
    doplnek: @Composable () -> Unit = {}
) {
    LazyColumn(modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "doplnek") { doplnek() }
        if (mesta.isEmpty()) item(key = "prazdny") { Text(stringResource(R.string.mesta_prazdna)) }
        items(mesta, key = { it.id }) { mesto ->
            MestoKarta(mesto, onSmazat = { onSmazatMesto(mesto.id) }, onOtevrit = { onOtevritMesto(mesto) })
        }
    }
}

@Composable
fun MestoKarta(mesto: Mesto, onSmazat: () -> Unit, modifier: Modifier = Modifier, onOtevrit: () -> Unit = {}) {
    val popis = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
    Card(onClick = onOtevrit, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(mesto.nazev, style = MaterialTheme.typography.titleLarge)
                Text(mesto.teplota?.let { stringResource(R.string.teplota_format, it) }
                    ?: stringResource(R.string.teplota_neznama), color = MaterialTheme.colorScheme.onSurfaceVariant)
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
