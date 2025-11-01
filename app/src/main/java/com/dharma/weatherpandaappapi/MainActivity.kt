package com.dharma.weatherpandaappapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dharma.weatherpandaappapi.data.container.AppContainer
import com.dharma.weatherpandaappapi.ui.theme.WeatherPandaAppAPITheme
import com.dharma.weatherpandaappapi.ui.view.WeatherScreen
import com.dharma.weatherpandaappapi.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    private lateinit var appContainer: AppContainer
    override fun onCreate(savedInstanceState: Bundle?) {
        appContainer = AppContainer(this.applicationContext)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherPandaAppAPITheme {
                val viewModel: WeatherViewModel = viewModel(
                    factory = appContainer.viewModelFactory
                )

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WeatherScreen(viewModel = viewModel)
                }
            }
        }
    }
}
