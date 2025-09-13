package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherapp.ui.theme.WeatherAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val demoWeather = listOf(
            CityWeather("Casablanca", true,  "Clear",        "21:07", 24, 29, 19),
            CityWeather("Marrakesh",  false, "Mostly Clear", "21:07", 32, 39, 21),
            CityWeather("Zagora",     false, "Clear",        "21:07", 32, 37, 24),
            CityWeather("Settat",     false, "Clear",        "21:07", 26, 36, 19),
            CityWeather("Ouarzazate", false, "Clear",        "21:07", 29, 35, 20),
        )
        setContent {
            WeatherAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {

                        WeatherScreen(items = demoWeather)
                }
            }
        }
    }
}





@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(items: List<CityWeather>, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Weather") }) }
    ) { inner ->
        LazyColumn(
            modifier = modifier
                .padding(inner)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            items(items) { item ->
                WeatherCard(item)
            }
        }
    }
}

data class CityWeather(
    val city: String,
    val isMyLocation: Boolean = false,
    val condition: String,
    val time: String,   // "21:07"
    val tempC: Int,     // 24
    val highC: Int,     // 29
    val lowC: Int       // 19
)

@Composable
fun WeatherCard(item: CityWeather, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 2.dp
    ) {
        Row(
            Modifier
                .padding(16.dp)
                .heightIn(min = 84.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.city,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.isMyLocation) {
                        Spacer(Modifier.width(6.dp))
                        AssistChip(onClick = {}, label = { Text("My Location") })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(text = item.condition, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(2.dp))
                Text(text = "H:${item.highC}°  L:${item.lowC}° • ${item.time}",
                    style = MaterialTheme.typography.bodySmall)
            }

            Text(
                text = "${item.tempC}°",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


