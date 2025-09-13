package com.example.weatherapp.ui.home


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WeatherScreenContent(
        modifier = modifier,
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::retry
    )
}

@Composable
fun WeatherScreenContent(
    modifier: Modifier = Modifier,
    uiState: WeatherUiState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit
) {
    Box(modifier = modifier) {
        when (uiState) {
            is WeatherUiState.Data -> WeatherListing(
                tiles = uiState.tiles,
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh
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
    tiles: List<WeatherTileUi>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(tiles, key = { it.city }) { tile ->
                CityTileRow(tile = tile)
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun CityTileRow(tile: WeatherTileUi) {
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(shape),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        shape = shape
    ) {
        Row(
            Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = tile.city,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle =
                    (if (tile.isMyLocation) "My Location • " else "") + tile.timeText
                Text(subtitle, style = MaterialTheme.typography.labelSmall)
                Text(tile.condition, style = MaterialTheme.typography.bodySmall)
                Text("H:${tile.highC}°  L:${tile.lowC}°", style = MaterialTheme.typography.labelSmall)
            }
            Text("${tile.currentTempC}°", fontSize = 44.sp)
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
