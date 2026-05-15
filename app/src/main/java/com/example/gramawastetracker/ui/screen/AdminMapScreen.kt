package com.example.gramawastetracker.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.gramawastetracker.data.model.BlackspotReport
import com.example.gramawastetracker.data.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.compass.CompassOverlay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminMapScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { AppRepository(context) }
    var reports by remember { mutableStateOf<List<BlackspotReport>>(emptyList()) }

    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidTileCache = context.cacheDir
        }
    }

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var osmdroidMap by remember { mutableStateOf<MapView?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            reports = repository.observeBlackspots()
            osmdroidMap?.let { map ->
                map.overlays.removeAll { it is Marker }
                for (report in reports) {
                    val marker = Marker(map).apply {
                        position = GeoPoint(report.latitude, report.longitude)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Blackspot #${report.id.take(6)}"
                        snippet = "Status: ${report.status}"
                        alpha = if (report.status == "resolved") 0.6f else 1.0f
                    }
                    map.overlays.add(marker)
                }
                map.invalidate()
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "Admin Panel — Blackspot Reports",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).also { mv ->
                                mv.setTileSource(TileSourceFactory.MAPNIK)
                                mv.setMultiTouchControls(true)
                                mv.isTilesScaledToDpi = true
                                mv.controller.setZoom(14.0)
                                mv.controller.setCenter(GeoPoint(12.0, 77.0))
                                mv.overlays.add(CompassOverlay(ctx, mv).apply { enableCompass() })
                                osmdroidMap = mv
                                mapView = mv
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (reports.isEmpty()) {
                item {
                    Text(
                        text = "No blackspot reports yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                }
            }

            items(reports) { report ->
                BlackspotReportCard(
                    report = report,
                    onResolve = {
                        scope.launch {
                            val success = withContext(Dispatchers.IO) {
                                repository.updateBlackspotStatus(report.id, "resolved")
                            }
                            if (success) {
                                Toast.makeText(context, "Marked as resolved", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }

        DisposableEffect(Unit) {
            onDispose { mapView?.onDetach() }
        }
    }
}

@Composable
fun BlackspotReportCard(
    report: BlackspotReport,
    onResolve: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (report.status == "resolved")
                Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFF44336)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lat: ${"%.4f".format(report.latitude)}, Lng: ${"%.4f".format(report.longitude)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Status: ${report.status}",
                style = MaterialTheme.typography.bodySmall,
                color = if (report.status == "resolved") Color(0xFF2E7D32) else Color(0xFFE65100)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = dateFormat.format(Date(report.timestamp)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (report.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = report.description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            if (report.status != "resolved") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onResolve,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark as Resolved")
                }
            }
        }
    }
}
