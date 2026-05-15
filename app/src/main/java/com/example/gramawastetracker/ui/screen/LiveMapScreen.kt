package com.example.gramawastetracker.ui.screen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.gramawastetracker.data.repository.AppRepository
import com.example.gramawastetracker.service.TractorTrackingService
import com.example.gramawastetracker.util.MarkerAnimation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.compass.CompassOverlay

@Composable
fun LiveMapScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { AppRepository(context) }
    var locationInfo by remember { mutableStateOf("Waiting for tractor data...") }
    var osmdroidMap by remember { mutableStateOf<MapView?>(null) }
    var tractorMarker by remember { mutableStateOf<Marker?>(null) }
    var isTracking by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (fine) {
            scope.launch {
                try {
                    context.startForegroundService(
                        Intent(context, TractorTrackingService::class.java)
                    )
                    isTracking = true
                } catch (e: Exception) {
                    Toast.makeText(context, "Failed to start: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidTileCache = context.cacheDir
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            val loc = repository.getTractorLocation()
            if (loc != null) {
                val point = GeoPoint(loc.latitude, loc.longitude)
                locationInfo = "Next street: ${loc.nextStreet} | Route: ${loc.route}"

                osmdroidMap?.let { map ->
                    if (tractorMarker == null) {
                        val marker = Marker(map).apply {
                            position = point
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = "Tractor"
                            snippet = "Speed: ${"%.1f".format(loc.speed)} km/h"
                        }
                        map.overlays.add(marker)
                        tractorMarker = marker
                        map.controller.animateTo(point, 16.0, 2000L)
                    } else {
                        MarkerAnimation.animateMarkerToOsm(tractorMarker!!, map, point, 2000, "tractor")
                    }
                    map.invalidate()
                }
            }
        }
    }

    var mapView by remember { mutableStateOf<MapView?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).also { mv ->
                    mv.setTileSource(TileSourceFactory.MAPNIK)
                    mv.setMultiTouchControls(true)
                    mv.isTilesScaledToDpi = true
                    mv.controller.setZoom(15.0)
                    mv.controller.setCenter(GeoPoint(12.0, 77.0))
                    mv.overlays.add(CompassOverlay(ctx, mv).apply { enableCompass() })
                    osmdroidMap = mv
                    mapView = mv
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        DisposableEffect(Unit) {
            onDispose {
                MarkerAnimation.cancelAll()
                mapView?.onDetach()
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Live Tractor Location",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = locationInfo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Powered by OpenStreetMap",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    if (!isTracking) {
                        Button(
                            onClick = {
                                val permissions = mutableListOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    if (ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.POST_NOTIFICATIONS
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        permissions.add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    if (ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.ACCESS_BACKGROUND_LOCATION
                                        ) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        permissions.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                                    }
                                }

                                val allGranted = permissions.all {
                                    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                                }

                                if (allGranted) {
                                    try {
                                        context.startForegroundService(
                                            Intent(context, TractorTrackingService::class.java)
                                        )
                                        isTracking = true
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    permissionLauncher.launch(permissions.toTypedArray())
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Start Tracking")
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                try {
                                    context.stopService(
                                        Intent(context, TractorTrackingService::class.java)
                                    )
                                } catch (_: Exception) { }
                                isTracking = false
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stop Tracking")
                        }
                    }
                }
            }
        }
    }
}
