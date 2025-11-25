package com.example.campus

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.campus.data.DummyData
import com.example.campus.ui.theme.CampusTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var userLocation: Location? by mutableStateOf(null)

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        isGranted: Boolean ->
        if (isGranted) {
            getLastLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        when (PackageManager.PERMISSION_GRANTED) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) -> {
                getLastLocation()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        Configuration.getInstance().load(this, getPreferences(MODE_PRIVATE))
        setContent {
            CampusTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var selectedBuilding by remember { mutableStateOf<GeoPoint?>(null) }
                    var isProximityMessageVisible by remember { mutableStateOf(false) }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Welcome to DMI Mangochi Campus Map",
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                        Text(
                            text = "Contact 0990314889 if you are lost to be given directions",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        SearchableDropdown(onBuildingSelected = { building ->
                            selectedBuilding = GeoPoint(building.lat, building.lng)
                        })

                        if (isProximityMessageVisible) {
                            Text("You are close to your destination!", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                        }

                        CampusMap(
                            modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp),
                            selectedBuilding = selectedBuilding,
                            userLocation = userLocation,
                            onProximityUpdate = {
                                isProximityMessageVisible = it
                            }
                        )
                    }
                }
            }
        }
    }

    private fun getLastLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                userLocation = location
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableDropdown(onBuildingSelected: (com.example.campus.data.models.Building) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            TextField(
                value = selectedText,
                onValueChange = {},
                readOnly = true,
                label = { Text("Search for a building") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DummyData.buildings.forEach { building ->
                    DropdownMenuItem(text = { Text(building.name) }, onClick = {
                        selectedText = building.name
                        onBuildingSelected(building)
                        expanded = false
                    })
                }
            }
        }
    }
}

@Composable
fun CampusMap(
    modifier: Modifier = Modifier,
    selectedBuilding: GeoPoint?,
    userLocation: Location?,
    onProximityUpdate: (Boolean) -> Unit
) {

    AndroidView(
        modifier = modifier,
        factory = { context ->
            MapView(context).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)

                val boundingBox = BoundingBox(-14.545957, 35.180073, -14.548600, 35.177262)
                setScrollableAreaLimitDouble(boundingBox)

                post {
                    zoomToBoundingBox(boundingBox, true, 50)
                }

                val myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this)
                myLocationOverlay.enableMyLocation()
                overlays.add(myLocationOverlay)
            }
        },
        update = { mapView ->
            mapView.overlays.removeAll { it is Marker } // Clear only markers

            DummyData.buildings.forEach { building ->
                val marker = Marker(mapView)
                marker.position = GeoPoint(building.lat, building.lng)
                marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marker.title = building.name
                mapView.overlays.add(marker)
            }

            selectedBuilding?.let { point ->
                mapView.controller.setZoom(18.5) // Zoom in closer
                mapView.controller.animateTo(point)

                userLocation?.let {
                    val userGeoPoint = GeoPoint(it.latitude, it.longitude)
                    val distance = userGeoPoint.distanceToAsDouble(point)
                    onProximityUpdate(distance < 50) // 50 meters threshold
                }
            }
            mapView.invalidate()
        }
    )
}
