package com.example.gramawastetracker.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.example.gramawastetracker.data.model.BlackspotReport
import com.example.gramawastetracker.data.repository.AppRepository
import com.example.gramawastetracker.data.repository.LocationRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun BlackspotScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { AppRepository(context) }
    val fusedLocationClient: FusedLocationProviderClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }
    val locationRepository = remember { LocationRepository(context, fusedLocationClient) }

    var photoFile by remember { mutableStateOf<File?>(null) }
    var description by remember { mutableStateOf("") }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }
    var locationCaptured by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            Toast.makeText(context, "Photo taken", Toast.LENGTH_SHORT).show()
        } else {
            photoFile = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = File(
                context.cacheDir, "blackspot_${System.currentTimeMillis()}.jpg"
            )
            photoFile = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Report Blackspot",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (photoFile != null && photoFile!!.exists()) {
                    Image(
                        painter = rememberAsyncImagePainter(photoFile),
                        contentDescription = "Blackspot photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedButton(
                    onClick = {
                        when {
                            ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED -> {
                                val file = File(
                                    context.cacheDir, "blackspot_${System.currentTimeMillis()}.jpg"
                                )
                                photoFile = file
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                cameraLauncher.launch(uri)
                            }
                            else -> cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Text("  Take Photo")
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (photoFile != null && photoFile!!.exists()) "Photo taken" else "No photo captured yet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            placeholder = { Text("Describe the garbage location...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                scope.launch {
                    currentLocation = withContext(Dispatchers.IO) {
                        locationRepository.getCurrentLocation()
                    }
                    if (currentLocation != null) {
                        locationCaptured = true
                        Toast.makeText(context, "GPS location captured", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Unable to get GPS. Check location settings.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = null)
            Text(if (locationCaptured) "  GPS Recaptured" else "  Capture GPS Location")
        }

        if (currentLocation != null) {
            Text(
                text = "Lat: ${"%.6f".format(currentLocation!!.latitude)}, Lng: ${"%.6f".format(currentLocation!!.longitude)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (currentLocation == null) {
                    Toast.makeText(context, "Please capture GPS location first", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                if (photoFile == null || !photoFile!!.exists()) {
                    Toast.makeText(context, "Please take a photo first", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                isSubmitting = true
                scope.launch {
                    val savedPath = withContext(Dispatchers.IO) {
                        repository.savePhotoLocally(photoFile!!, "")
                    }
                    val report = BlackspotReport(
                        latitude = currentLocation!!.latitude,
                        longitude = currentLocation!!.longitude,
                        photoUrl = savedPath,
                        description = description,
                        timestamp = System.currentTimeMillis(),
                        status = "pending"
                    )
                    val success = repository.reportBlackspot(report)
                    isSubmitting = false
                    if (success) {
                        Toast.makeText(context, "Report submitted!", Toast.LENGTH_SHORT).show()
                        photoFile = null
                        description = ""
                        currentLocation = null
                        locationCaptured = false
                    } else {
                        Toast.makeText(context, "Submission failed. Try again.", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSubmitting,
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submitting...")
            } else {
                Text("Submit Report")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
