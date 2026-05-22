package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.WeatherScreen
import com.example.ui.viewmodel.WeatherViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices

class MainActivity : ComponentActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {
            val viewModel: WeatherViewModel = viewModel()
            val activeScreen by viewModel.activeScreen.collectAsState()
            val isCelsius by viewModel.isCelsius.collectAsState()
            val darkTheme = isSystemInDarkTheme()

            MyApplicationTheme(
                darkTheme = darkTheme,
                dynamicColor = false
            ) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AnimatedContent(
                        targetState = activeScreen,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) togetherWith
                                    fadeOut(animationSpec = tween(400))
                        },
                        label = "weather_screen_navigation"
                    ) { screen ->
                        when (screen) {
                            WeatherScreen.SPLASH -> {
                                SplashScreen(
                                    onSplashFinished = {
                                        viewModel.finishSplash()
                                        // Proactively pull coordinates if already onboarded
                                        if (viewModel.isOnboarded.value) {
                                            fetchGPSLocation(viewModel)
                                        }
                                    }
                                )
                            }
                            WeatherScreen.ONBOARDING -> {
                                OnboardingScreen(
                                    isCelsius = isCelsius,
                                    onToggleUnit = { viewModel.toggleTempUnit() },
                                    onFinishOnboarding = {
                                        viewModel.setOnboarded(true)
                                        viewModel.navigateTo(WeatherScreen.HOME)
                                        fetchGPSLocation(viewModel)
                                    }
                                )
                            }
                            WeatherScreen.HOME -> {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToSearch = {
                                        viewModel.navigateTo(WeatherScreen.SEARCH)
                                    }
                                )
                            }
                            WeatherScreen.SEARCH -> {
                                SearchScreen(
                                    viewModel = viewModel,
                                    onBack = {
                                        viewModel.navigateTo(WeatherScreen.HOME)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun fetchGPSLocation(viewModel: WeatherViewModel) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    viewModel.loadWeather(
                        location.latitude,
                        location.longitude,
                        "GPS Location"
                    )
                }
            }
        }
    }
}
