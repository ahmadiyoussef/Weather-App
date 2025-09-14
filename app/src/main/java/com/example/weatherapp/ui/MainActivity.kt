package com.example.weatherapp.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.MutableCreationExtras
import com.example.weatherapp.di.AppDI
import com.example.weatherapp.di.AppDI.weatherRepository
import com.example.weatherapp.ui.home.WeatherScreen
import com.example.weatherapp.ui.home.WeatherViewModel
import com.example.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {

    private val vm by viewModels<WeatherViewModel>(
        factoryProducer = { WeatherViewModel.factory },
        extrasProducer = {
            MutableCreationExtras().apply {
          set(WeatherViewModel.Companion.RepoKey,
                  AppDI.weatherRepository)
                set(WeatherViewModel.Companion.StoreKey,
                    AppDI.cityStore)
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WeatherScreen(viewModel = vm)
        }
    }
}











