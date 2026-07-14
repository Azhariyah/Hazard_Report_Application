package com.example.one.ui.screens

import android.location.Geocoder
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.one.data.HazardReport
import com.example.one.network.RetrofitClient
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import java.util.*

@Composable
fun MapScreen(onMapLongClick: (LatLng, String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reports by remember { mutableStateOf<List<HazardReport>>(emptyList()) }
    
    var showDialog by remember { mutableStateOf(false) }
    var selectedLatLng by remember { mutableStateOf<LatLng?>(null) }
    var selectedAddress by remember { mutableStateOf("") }

    // Default position: Centered on Malaysia/Your location
    val defaultPos = LatLng(3.1390, 101.6869)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultPos, 8f)
    }

    // This runs every time the MapScreen is shown
    LaunchedEffect(Unit) {
        try {
            reports = RetrofitClient.instance.getReports()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            onMapLongClick = { latLng ->
                selectedLatLng = latLng
                scope.launch {
                    val address = withContext(Dispatchers.IO) {
                        try {
                            val geocoder = Geocoder(context, Locale.getDefault())
                            val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                            addresses?.firstOrNull()?.let {
                                val feature = it.featureName ?: ""
                                val thoroughfare = it.thoroughfare ?: ""
                                val locality = it.locality ?: ""
                                listOf(feature, thoroughfare, locality)
                                    .filter { s -> s.isNotEmpty() }
                                    .joinToString(", ")
                            } ?: "Unknown Location"
                        } catch (e: Exception) {
                            "Unknown Location"
                        }
                    }
                    selectedAddress = address
                    showDialog = true
                }
            }
        ) {
            reports.forEach { report ->
                // Different colors based on Hazard Type
                val markerColor = when (report.hazardType.lowercase().trim()) {
                    "road" -> BitmapDescriptorFactory.HUE_RED
                    "building" -> BitmapDescriptorFactory.HUE_BLUE
                    "environment" -> BitmapDescriptorFactory.HUE_GREEN
                    else -> BitmapDescriptorFactory.HUE_YELLOW
                }

                Marker(
                    state = MarkerState(position = LatLng(report.latitude, report.longitude)),
                    title = "${report.hazardType} Hazard",
                    snippet = "Reported by ${report.reporterName} on ${report.date}",
                    icon = BitmapDescriptorFactory.defaultMarker(markerColor)
                )
            }
        }

        if (showDialog && selectedLatLng != null) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Report Hazard", color = MaterialTheme.colorScheme.onSurface) },
                text = { Text("Do you want to report a hazard at $selectedAddress?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                confirmButton = {
                    Button(onClick = {
                        showDialog = false
                        onMapLongClick(selectedLatLng!!, selectedAddress)
                    },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        ) {
                        Text("Yes, Report")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDialog = false },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ){
                        Text("Cancel")
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}
