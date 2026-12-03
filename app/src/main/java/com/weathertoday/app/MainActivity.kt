package com.weathertoday.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.weathertoday.app.domain.model.City
import com.weathertoday.app.ui.theme.WeatherTodayTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlin.coroutines.resume
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val model: DashboardViewModel by viewModels()
    private var locationNotice by mutableStateOf<String?>(null)
    private var locationSettings by mutableStateOf(false)
    private var locationJob: Job? = null
    private var permissionPending = false

    private fun cancelLocation() {
        permissionPending = false
        locationJob?.cancel()
        locationNotice = null
        locationSettings = false
    }

    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!permissionPending) return@registerForActivityResult
        permissionPending = false
        if (granted) locate()
        else {
            locationSettings = !shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_COARSE_LOCATION)
            locationNotice = "Location permission is unavailable. You can choose a city in Search."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences by model.preferences.collectAsStateWithLifecycle()
            val dark = when (preferences.theme) {
                "Dark" -> true
                "Light" -> false
                else -> isSystemInDarkTheme()
            }
            WeatherTodayTheme(darkTheme = dark, dynamicColor = false) {
                WeatherTodayApp(model, ::requestLocation, locationNotice, locationSettings, ::cancelLocation) {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", packageName, null)))
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        model.refreshOnResume()
    }

    private fun requestLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locate()
        } else {
            permissionPending = true
            permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    private fun locate() {
        cancelLocation()
        if (!androidx.core.location.LocationManagerCompat.isLocationEnabled(getSystemService(LocationManager::class.java))) {
            locationNotice = "Turn on device location or choose a city in Search."
            return
        }
        locationSettings = false
        locationNotice = "Finding your location…"
        val request = model.beginDeviceLocation()
        locationJob = lifecycleScope.launch {
            val location = withTimeoutOrNull(8_000) {
                suspendCancellableCoroutine<android.location.Location?> { continuation ->
                    val cancellation = CancellationTokenSource()
                    continuation.invokeOnCancellation { cancellation.cancel() }
                    try {
                        LocationServices.getFusedLocationProviderClient(this@MainActivity)
                            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
                            .addOnCompleteListener { task ->
                                if (continuation.isActive) continuation.resume(if (task.isSuccessful) task.result else null)
                            }
                    } catch (_: SecurityException) {
                        continuation.resume(null)
                    }
                }
            }
            if (location == null) locationNotice = "Location could not be found. Try again or select a city."
            else {
                locationNotice = null
                model.selectDevice(City(0, "Current location", location.latitude, location.longitude,
                    null, null, deviceLocation = true), request)
            }
        }
    }
}
