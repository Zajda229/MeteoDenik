package cz.utb.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
    // Aktivita vlastní jediný zdroj dat společný oběma destinacím.
    val mestaViewModel: MestaViewModel = viewModel(factory = MestaViewModel.Factory)
    NavHost(navController = navController, startDestination = Seznam) {
        composable<Seznam> {
            MestaObrazovka(viewModel = mestaViewModel, onOtevritMesto = { mesto ->
                navController.navigate(Detail(mesto.id)) { launchSingleTop = true }
            })
        }
        composable<Detail> {
            val detailViewModel: DetailViewModel = viewModel(
                factory = DetailViewModel.factory(mestaViewModel::podleId)
            )
            val stav by detailViewModel.stav.collectAsStateWithLifecycle()
            DetailObrazovka(
                mesto = detailViewModel.mesto,
                stav = stav,
                onZkusitZnovu = detailViewModel::nacti,
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
