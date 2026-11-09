package cz.utb.meteodenik.ui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.DetailMestaActivity
import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.UKAZKOVA_MESTA

@Composable
fun SeznamMestObrazovka() {
    val context = LocalContext.current

    Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = pluralStringResource(R.plurals.pocet_zaznamu, UKAZKOVA_MESTA.size, UKAZKOVA_MESTA.size),
                style = MaterialTheme.typography.headlineMedium
            )

            PolohaKarta(onPolohaPovolena = {})

            UKAZKOVA_MESTA.forEach { mesto ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(
                                context,
                                DetailMestaActivity::class.java
                            ).apply {
                                putExtra(
                                    DetailMestaActivity.EXTRA_MESTO,
                                    mesto.nazev
                                )
                                putExtra(
                                    DetailMestaActivity.EXTRA_TEPLOTA,
                                    mesto.teplota
                                )
                            }

                            context.startActivity(intent)
                        }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = mesto.nazev,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = stringResource(
                            R.string.teplota_format,
                            mesto.teplota
                        ),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                HorizontalDivider()
            }
        }
    }
}