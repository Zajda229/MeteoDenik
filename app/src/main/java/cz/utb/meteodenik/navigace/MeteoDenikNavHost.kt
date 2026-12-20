package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cz.utb.meteodenik.ui.MestaObrazovka
import cz.utb.meteodenik.ui.MestaViewModel
import cz.utb.meteodenik.ui.detail.DetailObrazovka
import cz.utb.meteodenik.ui.detail.DetailViewModel

@Composable
fun MeteoDenikNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            MestaObrazovka(hledat = { navController.navigate(Hledani) },
                ladit = { navController.navigate(Rozbite) }, onOtevritMesto = { mesto ->
                navController.navigate(Detail(mesto.id)) { launchSingleTop = true }
            })
        }
        composable<Hledani> { cz.utb.meteodenik.ui.hledani.HledaniObrazovka({ navController.popBackStack() }) }
        composable<Rozbite> { cz.utb.meteodenik.rozbite.RozbitaObrazovka() }
        composable<Detail> {
            val detailViewModel: DetailViewModel = hiltViewModel()
            val stav by detailViewModel.stav.collectAsStateWithLifecycle()
            DetailObrazovka(
                mesto = stav.mesto,
                stav = stav,
                onZkusitZnovu = detailViewModel::nacti,
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
