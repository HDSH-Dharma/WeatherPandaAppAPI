package com.dharma.weatherpandaappapi.ui.view

import androidx.compose.foundation.BorderStroke
import com.dharma.weatherpandaappapi.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.dharma.weatherpandaappapi.ui.model.WeatherUiModel
import com.dharma.weatherpandaappapi.ui.model.WeatherUiState
import com.dharma.weatherpandaappapi.ui.viewmodel.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val lastCity by viewModel.lastSearchedCity.collectAsState()
    var cityInput by remember { mutableStateOf("") }

    LaunchedEffect(lastCity) {
        if (lastCity.isNotBlank() && uiState is WeatherUiState.Empty) {
            cityInput = lastCity
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.weather___home_2), // Background
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Search Bar Anda
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = cityInput,
                    onValueChange = { cityInput = it },
                    modifier = Modifier.width(220.dp),
                    placeholder = { Text("Enter city name...", color = Color.White.copy(alpha = 0.6f)) },
                    leadingIcon = { Icon( Icons.Default.Search, contentDescription = "Search", tint = Color.White) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White.copy(alpha = 0.5f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = { if (cityInput.isNotBlank()) { viewModel.fetchWeather(cityInput) } },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier= Modifier.height(57.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                ) {
                    Icon( Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    Text(text = "Search", color = Color.White, fontSize = 20.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            when (val state = uiState) {
                is WeatherUiState.Empty -> {
                    EmptyState()
                }
                is WeatherUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
                is WeatherUiState.Success -> {
                    WeatherDetails(data = state.data)
                }
                is WeatherUiState.Error -> {
                    ErrorView(state.message)
                }
            }
        }
    }
}

@Composable
fun WeatherDetails(data: WeatherUiModel) {
    LazyColumn (
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.LocationOn, contentDescription = "Location Icon", tint = Color.White)
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = data.city, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = data.date, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Text(text = data.lastUpdated, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(125.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ){
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ){
                    Icon(
                        painter = rememberAsyncImagePainter(model = data.iconUrl), // <-- Dari UI Model
                        contentDescription = "${data.weatherCondition} icon",
                        modifier = Modifier.size(80.dp),
                        tint = when (data.weatherCondition) {
                            "Clear" -> Color(0xFFDB7555)
                            else -> Color.White
                        }
                    )
                    Text(text = data.weatherCondition, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Medium)

                    Text(text = data.temperature, color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
                }
                Image(
                    painter = painterResource(id = data.pandaIconRes), // <-- Dari UI Model
                    contentDescription = "Weather Illustration",
                    modifier = Modifier.size(150.dp),
                )
            }
            Spacer(modifier = Modifier.height(200.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp * ((data.metrics.size + 2) / 3))
            ) {
                items(data.metrics) { metric ->
                    WeatherMetricCard(
                        label = metric.first,
                        value = metric.second,
                        iconRepresentation = metric.third
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SunCardView(
                    title = "SUNRISE",
                    value = data.sunrise,
                    iconRes = R.drawable.vector
                )
                SunCardView(
                    title = "SUNSET",
                    value = data.sunset,
                    iconRes = R.drawable.vector_21png
                )
            }
        }
    }
}


@Composable
fun SunCardView(title: String, value: String, iconRes: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.width(140.dp).height(120.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painter = painterResource(id = iconRes), contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title.uppercase(), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun WeatherMetricCard(label: String, value: String, iconRepresentation: Int) {
    Card(
        modifier = Modifier.width(100.dp).height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painter = painterResource(id = iconRepresentation), contentDescription = null, modifier = Modifier.size(24.dp))
            Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ErrorView(error: String? = null) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = Icons.Default.Warning, contentDescription = "Error Icon", modifier = Modifier.size(80.dp), tint = Color.Red.copy(alpha = 0.8f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Oops! Something went wrong.", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = error ?: "Unknown error occurred.", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painter = painterResource(id = android.R.drawable.ic_menu_search), contentDescription = "Search icon", modifier = Modifier.size(80.dp), tint = Color.White.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = "Search for a city to get started", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp)
    }
}