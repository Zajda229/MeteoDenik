package cz.utb.meteodenik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R

/** Opravený samostatný příklad 7.6; produkční seznam používá plný state hoisting. */
@Composable
fun RozbityMestaSeznam(modifier: Modifier = Modifier) {
    var novyNazev by rememberSaveable { mutableStateOf("") }
    var mesta by rememberSaveable { mutableStateOf(listOf("Zlín", "Brno", "Ostrava", "Olomouc")) }
    Column(modifier.padding(16.dp)) {
        OutlinedTextField(value = novyNazev, onValueChange = { novyNazev = it },
            label = { Text(stringResource(R.string.mesto_nazev)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            val nazev = novyNazev.trim()
            if (nazev.isNotEmpty() && mesta.none { it.equals(nazev, ignoreCase = true) }) {
                mesta = mesta + nazev
                novyNazev = ""
            }
        }, enabled = novyNazev.isNotBlank()) { Text(stringResource(R.string.mesto_pridat)) }
        Text(pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),
            modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer).padding(8.dp),
            color = MaterialTheme.colorScheme.onSecondaryContainer)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Názvy jsou zde jednoznačné, přidávání duplicit výše nepovolujeme.
            items(mesta, key = { it }) { nazev ->
                var rozbaleno by rememberSaveable { mutableStateOf(false) }
                val smazatPopis = stringResource(R.string.mesto_smazat_popis, nazev)
                Card(onClick = { rozbaleno = !rozbaleno }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(nazev, modifier = Modifier.weight(1f))
                            TextButton(onClick = { mesta = mesta - nazev }) { Text(smazatPopis) }
                        }
                        if (rozbaleno) Text(stringResource(R.string.debug_poznamka), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
