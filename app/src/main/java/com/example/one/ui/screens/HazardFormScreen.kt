package com.example.one.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.one.R
import com.example.one.data.HazardReport
import com.example.one.network.RetrofitClient
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazardFormScreen(
    initialLat: String = "",
    initialLng: String = "",
    initialLocationName: String = "",
    onReportSubmitted: () -> Unit,
    onCancel: () -> Unit
) {
    var location by remember(initialLocationName) { mutableStateOf(initialLocationName) }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var reporterName by remember { mutableStateOf("") }
    var hazardType by remember { mutableStateOf("Road") }
    var latitude by remember(initialLat) { mutableStateOf(initialLat) }
    var longitude by remember(initialLng) { mutableStateOf(initialLng) }
    var description by remember { mutableStateOf("") }

    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val scope = rememberCoroutineScope()

    val hazardTypes = listOf("Road", "Building", "Environment")
    var expanded by remember { mutableStateOf(false) }

    fun validate(): Boolean {
        if (reporterName.isBlank() || location.isBlank() || date.isBlank() || time.isBlank() ||
            latitude.isBlank() || longitude.isBlank() || description.isBlank()) {
            errorMessage = "All fields are required"
            return false
        }
        if (latitude.toDoubleOrNull() == null || longitude.toDoubleOrNull() == null) {
            errorMessage = "Invalid Latitude or Longitude"
            return false
        }
        return true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Logo Section
        Image(
            painter = painterResource(id = R.drawable.logo1),
            contentDescription = "Project Logo",
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Report a Hazard",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.Start)
        )

        if (showError) {
            Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = reporterName,
            onValueChange = { reporterName = it; showError = false },
            label = { Text("Reporter Name") },
            modifier = Modifier.fillMaxWidth(),
            isError = showError && reporterName.isBlank()
        )

        OutlinedTextField(
            value = location,
            onValueChange = { location = it; showError = false },
            label = { Text("Location Name") },
            modifier = Modifier.fillMaxWidth(),
            isError = showError && location.isBlank()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = date,
                onValueChange = { },
                label = { Text("Date") },
                modifier = Modifier.weight(1f),
                readOnly = true,
                isError = showError && date.isBlank(),
                trailingIcon = {
                    IconButton(onClick = {
                        DatePickerDialog(context, { _, year, month, day ->
                            date = "$day/${month + 1}/$year"
                            showError = false
                        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
                    }) {
                        Text("📅")
                    }
                }
            )

            OutlinedTextField(
                value = time,
                onValueChange = { },
                label = { Text("Time") },
                modifier = Modifier.weight(1f),
                readOnly = true,
                isError = showError && time.isBlank(),
                trailingIcon = {
                    IconButton(onClick = {
                        TimePickerDialog(context, { _, hour, minute ->
                            time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute)
                            showError = false
                        }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
                    }) {
                        Text("🕒")
                    }
                }
            )
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = hazardType,
                onValueChange = {},
                readOnly = true,
                label = { Text("Hazard Type") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                hazardTypes.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            hazardType = type
                            expanded = false
                            showError = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = latitude,
            onValueChange = { latitude = it; showError = false },
            label = { Text("Latitude (e.g. 3.1390)") },
            modifier = Modifier.fillMaxWidth(),
            isError = showError && (latitude.isBlank() || latitude.toDoubleOrNull() == null)
        )

        OutlinedTextField(
            value = longitude,
            onValueChange = { longitude = it; showError = false },
            label = { Text("Longitude (e.g. 101.6869)") },
            modifier = Modifier.fillMaxWidth(),
            isError = showError && (longitude.isBlank() || longitude.toDoubleOrNull() == null)
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it; showError = false },
            label = { Text("Hazard Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            isError = showError && description.isBlank()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    if (validate()) {
                        scope.launch {
                            try {
                                // Automatically get Device Information
                                val deviceInfo = "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE})"

                                val report = HazardReport(
                                    location = location,
                                    date = date,
                                    time = time,
                                    reporterName = reporterName,
                                    hazardType = hazardType,
                                    latitude = latitude.toDoubleOrNull() ?: 0.0,
                                    longitude = longitude.toDoubleOrNull() ?: 0.0,
                                    deviceInfo = deviceInfo,
                                    description = description
                                )
                                val response = RetrofitClient.instance.submitReport(report)
                                if (response.success) {
                                    // Clear all fields
                                    location = ""
                                    date = ""
                                    time = ""
                                    reporterName = ""
                                    latitude = ""
                                    longitude = ""
                                    description = ""
                                    hazardType = "Road"
                                    onReportSubmitted()
                                } else {
                                    showError = true
                                    errorMessage = response.message
                                }
                            } catch (e: Exception) {
                                showError = true
                                errorMessage = "Network error: ${e.message}"
                            }
                        }
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Submit")
            }
        }
    }
}
