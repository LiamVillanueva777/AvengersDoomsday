package com.avengers.doomsday

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.avengers.doomsday.data.DoomsdayDatabase
import com.avengers.doomsday.data.HeroeRepository
import com.avengers.doomsday.ui.screens.FormularioHeroeScreen
import com.avengers.doomsday.ui.screens.ListaHeroesScreen
import com.avengers.doomsday.ui.theme.AvengersDoomsdayTheme
import com.avengers.doomsday.viewmodel.DoomsdayViewModel
import com.avengers.doomsday.viewmodel.DoomsdayViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AvengersDoomsdayTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AvengersDoomsdayApp()
                }
            }
        }
    }
}

@Composable
fun AvengersDoomsdayApp() {
    val context = LocalContext.current
    val repository = remember {
        val database = DoomsdayDatabase.getDatabase(context)
        HeroeRepository(database.heroeDao())
    }
    val viewModel: DoomsdayViewModel = viewModel(
        factory = DoomsdayViewModelFactory(repository)
    )
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "lista"
    ) {
        composable("lista") {
            ListaHeroesScreen(
                viewModel = viewModel,
                onAgregarHeroe = {
                    navController.navigate("formulario/0")
                },
                onEditarHeroe = { heroeId ->
                    navController.navigate("formulario/$heroeId")
                }
            )
        }

        composable(
            route = "formulario/{heroeId}",
            arguments = listOf(
                navArgument("heroeId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val heroeId = backStackEntry.arguments?.getInt("heroeId") ?: 0
            FormularioHeroeScreen(
                heroeId = heroeId,
                viewModel = viewModel,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}