package com.example.weatherapp.ui

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatherapp.di.AppDI
import com.example.weatherapp.ui.detailScreen.DetailsScreen
import com.example.weatherapp.ui.detailScreen.DetailsViewModel
import com.example.weatherapp.ui.homeScreen.WeatherScreen
import com.example.weatherapp.ui.homeScreen.WeatherViewModel

class MainActivity : ComponentActivity() {

    private val vm by viewModels<WeatherViewModel>(
        factoryProducer = { WeatherViewModel.factory },
        extrasProducer = {
            MutableCreationExtras().apply {
                set(
                    WeatherViewModel.Companion.RepoKey,
                    AppDI.weatherRepository
                )
                set(
                    WeatherViewModel.Companion.StoreKey,
                    AppDI.cityStore
                )
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nav = rememberNavController()


            androidx.navigation.compose.NavHost(
                navController = nav,
                startDestination = "home"
            ) {
                composable("home") {
                    WeatherScreen(
                        viewModel = vm,
                        modifier = Modifier.fillMaxSize(),
                        onCityClick = { name ->
                            nav.navigate("details/${Uri.encode(name)}")
                        }
                    )
                }
                composable(
                    route = "details/{city}",
                    arguments = listOf(navArgument("city") { type = NavType.StringType })
                ) { backStackEntry ->
                    val cityName = backStackEntry.arguments?.getString("city") ?: ""
                    val detailsVm = viewModel<DetailsViewModel>(
                        factory = DetailsViewModel.factory,
                        extras = MutableCreationExtras().apply {
                            set(
                                DetailsViewModel.Companion.RepoKey,
                                AppDI.weatherRepository
                            )
                            set(DetailsViewModel.Companion.StoreKey,
                                AppDI.cityStore)
                        }
                    )
                    LaunchedEffect(cityName) { detailsVm.load(cityName) }

                    LaunchedEffect(cityName) { detailsVm.load(cityName) }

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











