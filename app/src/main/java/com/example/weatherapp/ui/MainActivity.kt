package com.example.weatherapp.ui

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatherapp.ui.detailScreen.DetailsScreen
import com.example.weatherapp.ui.detailScreen.DetailsViewModel
import com.example.weatherapp.ui.homeScreen.WeatherScreen
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nav = rememberNavController()

            NavHost(navController = nav, startDestination = "home") {
                composable("home") {
                    WeatherScreen(
                        onCityClick = { name -> nav.navigate("details/${Uri.encode(name)}") }
                    )
                }
                composable(
                    "details/{city}",
                    arguments = listOf(navArgument("city") { type = NavType.StringType })
                ) { backStackEntry ->
                    val encodedCity = backStackEntry.arguments?.getString("city").orEmpty()
                    val city = Uri.decode(encodedCity)
                    val detailsVm: DetailsViewModel =
                        androidx.hilt.navigation.compose.hiltViewModel(backStackEntry)
                    LaunchedEffect(city) { detailsVm.load(city) }
                    val state by detailsVm.ui.collectAsStateWithLifecycle()
                    DetailsScreen(
                        state = state,
                        onBack = { nav.popBackStack() },
                        onRetry = { detailsVm.reload() },
                        onAdd = { detailsVm.addCurrentCity() }
                    )
                }
            }
        }
    }
}











