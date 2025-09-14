package com.example.weatherapp.ui.homeScreen


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherapp.ui.components.CityWeatherCard
import java.util.Locale



@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    onCityClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WeatherScreenContent(
        modifier = modifier,
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry,
        onSearchChange = viewModel::setQuery,
                onCityClick = onCityClick,
        onRemoveCity = viewModel::removeCity
    )
}


@Composable
fun WeatherScreenContent(
    modifier: Modifier = Modifier,
    uiState: WeatherUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCityClick: (String) -> Unit,
    onRemoveCity: (String) -> Unit

) {
    Box(modifier = modifier) {
        when (uiState) {
            is WeatherUiState.Data -> WeatherListing(
                city = uiState.tiles,
                search = uiState.search,
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                onSearchChange = onSearchChange,
                onCityClick = onCityClick,
                onRemoveCity = onRemoveCity
            )
            WeatherUiState.Error -> WeatherError(
                modifier = Modifier.align(Alignment.Center),
                onRetry = onRetry
            )
            WeatherUiState.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeatherListing(
    city: List<WeatherCityUi>,
    search: String,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCityClick: (String) -> Unit,
    onRemoveCity: (String) -> Unit
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh
    ) {
        Column(Modifier.fillMaxSize()) {
            SearchField(
                value = search,
                onValueChange = onSearchChange,
                placeholder = "Search for a city or airport",
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                itemsIndexed(
                    items = city,
                    key = { idx, item -> item.name.lowercase(Locale.ROOT) + "#$idx" }
                ) { _, c ->
                    CityWeatherCard(
                        city = c,
                        onClick = { onCityClick(c.name) },
                        onRemove = { onRemoveCity(c.name) }
                    )
                }
            }
        }
    }
}



@Composable
private fun WeatherError(
    modifier: Modifier,
    onRetry: () -> Unit
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Something went wrong. Please try again.")
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Try again") }
    }
}



@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = TextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
        unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
        cursorColor = MaterialTheme.colorScheme.onSurface,
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
    )
    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        placeholder = { Text(placeholder) },
        colors = colors,
        modifier = modifier.height(60.dp)
    )
}


