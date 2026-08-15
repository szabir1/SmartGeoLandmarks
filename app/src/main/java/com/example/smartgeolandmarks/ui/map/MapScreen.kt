package com.example.smartgeolandmarks.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.smartgeolandmarks.data.model.Landmark
import com.example.smartgeolandmarks.data.remote.ApiConfig
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.osmdroid.config.Configuration
import org.osmdroid.library.R
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun MapScreen(
    landmarks: List<Landmark>,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    /*
     * ============================================================
     * LOCATION STATE
     * ============================================================
     */

    var locationPermissionGranted by remember {
        mutableStateOf(false)
    }

    var userLocation by remember {
        mutableStateOf<GeoPoint?>(null)
    }

    /*
     * Currently selected landmark.
     *
     * When a marker is clicked, this becomes that landmark.
     */
    var selectedLandmark by remember {
        mutableStateOf<Landmark?>(null)
    }

    val fusedLocationClient =
        remember {
            LocationServices
                .getFusedLocationProviderClient(
                    context
                )
        }


    /*
     * ============================================================
     * LOCATION PERMISSION
     * ============================================================
     */

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .RequestMultiplePermissions()
        ) { permissions ->

            locationPermissionGranted =
                permissions[
                    Manifest.permission
                        .ACCESS_FINE_LOCATION
                ] == true ||
                        permissions[
                            Manifest.permission
                                .ACCESS_COARSE_LOCATION
                        ] == true
        }


    /*
     * Check location permission
     */

    LaunchedEffect(Unit) {

        val fineGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission
                    .ACCESS_FINE_LOCATION
            ) ==
                    PackageManager
                        .PERMISSION_GRANTED

        val coarseGranted =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission
                    .ACCESS_COARSE_LOCATION
            ) ==
                    PackageManager
                        .PERMISSION_GRANTED

        locationPermissionGranted =
            fineGranted || coarseGranted

        if (!locationPermissionGranted) {

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission
                        .ACCESS_FINE_LOCATION,

                    Manifest.permission
                        .ACCESS_COARSE_LOCATION
                )
            )
        }
    }


    /*
     * ============================================================
     * GPS LOCATION UPDATES
     * ============================================================
     */

    DisposableEffect(
        locationPermissionGranted
    ) {

        if (!locationPermissionGranted) {

            onDispose {
                // Nothing to clean up
            }

        } else {

            val locationRequest =
                LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    5000L
                )
                    .setMinUpdateIntervalMillis(
                        2000L
                    )
                    .build()

            val locationCallback =
                object : LocationCallback() {

                    override fun onLocationResult(
                        result: LocationResult
                    ) {

                        val location =
                            result.lastLocation
                                ?: return

                        userLocation =
                            GeoPoint(
                                location.latitude,
                                location.longitude
                            )
                    }
                }

            try {

                fusedLocationClient
                    .requestLocationUpdates(
                        locationRequest,
                        locationCallback,
                        context.mainLooper
                    )

            } catch (
                e: SecurityException
            ) {

                locationPermissionGranted =
                    false
            }

            onDispose {

                fusedLocationClient
                    .removeLocationUpdates(
                        locationCallback
                    )
            }
        }
    }


    /*
     * ============================================================
     * MAIN MAP
     * ============================================================
     */

    Box(
        modifier =
            modifier.fillMaxSize()
    ) {

        AndroidView(
            modifier =
                Modifier.fillMaxSize(),

            factory = { mapContext ->

                /*
                 * osmdroid configuration
                 */
                val configuration =
                    Configuration.getInstance()

                configuration.userAgentValue =
                    "SmartGeoLandmarks/1.0"

                configuration.load(
                    mapContext,
                    mapContext
                        .getSharedPreferences(
                            "osmdroid",
                            0
                        )
                )


                /*
                 * CyclOSM map tiles
                 */
                val cyclOSM =
                    XYTileSource(
                        "CyclOSM",
                        1,
                        20,
                        256,
                        ".png",
                        arrayOf(
                            "https://a.tile-cyclosm.openstreetmap.fr/cyclosm/",
                            "https://b.tile-cyclosm.openstreetmap.fr/cyclosm/",
                            "https://c.tile-cyclosm.openstreetmap.fr/cyclosm/"
                        )
                    )


                MapView(mapContext).apply {

                    setTileSource(
                        cyclOSM
                    )

                    setMultiTouchControls(
                        true
                    )


                    /*
                     * Bangladesh initial position
                     */
                    controller.setZoom(
                        6.0
                    )

                    controller.setCenter(
                        GeoPoint(
                            23.6850,
                            90.3563
                        )
                    )


                    layoutParams =
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                }
            },


            update = { mapView ->

                /*
                 * =================================================
                 * REMOVE OLD LANDMARK MARKERS
                 * =================================================
                 */

                mapView.overlays.removeAll {
                    it is Marker
                }


                /*
                 * =================================================
                 * FIND SCORE RANGE
                 * =================================================
                 */

                val minScore =
                    landmarks.minOfOrNull {
                        it.score
                    }

                val maxScore =
                    landmarks.maxOfOrNull {
                        it.score
                    }


                /*
                 * =================================================
                 * LANDMARK MARKERS
                 * =================================================
                 */

                landmarks.forEach { landmark ->

                    val marker =
                        Marker(mapView)


                    /*
                     * Position
                     */
                    marker.position =
                        GeoPoint(
                            landmark.lat,
                            landmark.lon
                        )


                    /*
                     * Basic osmdroid information.
                     *
                     * We won't rely on the default
                     * osmdroid info window.
                     */
                    marker.title =
                        landmark.title
                            ?: "Untitled Landmark"

                    marker.snippet =
                        "Score: ${landmark.score}"


                    /*
                     * =================================================
                     * NORMALIZE SCORE
                     * =================================================
                     */

                    val normalizedScore =
                        if (
                            minScore != null &&
                            maxScore != null &&
                            maxScore != minScore
                        ) {

                            (
                                    (
                                            landmark.score -
                                                    minScore
                                            ) /
                                            (
                                                    maxScore -
                                                            minScore
                                                    )
                                    )
                                .coerceIn(
                                    0.0,
                                    1.0
                                )

                        } else {

                            0.5
                        }


                    /*
                     * =================================================
                     * SCORE COLOR
                     * =================================================
                     *
                     * Low    = Red
                     * Medium = Yellow
                     * High   = Green
                     */

                    val markerColor =
                        when {

                            normalizedScore < 0.33 -> {

                                AndroidColor.rgb(
                                    220,
                                    40,
                                    40
                                )
                            }

                            normalizedScore < 0.66 -> {

                                AndroidColor.rgb(
                                    255,
                                    193,
                                    7
                                )
                            }

                            else -> {

                                AndroidColor.rgb(
                                    40,
                                    180,
                                    70
                                )
                            }
                        }


                    /*
                     * =================================================
                     * LANDMARK PIN
                     * =================================================
                     */

                    val markerDrawable =
                        ContextCompat.getDrawable(
                            mapView.context,
                            R.drawable.marker_default
                        )?.mutate()

                    markerDrawable?.setTint(
                        markerColor
                    )

                    if (
                        markerDrawable != null
                    ) {

                        marker.icon =
                            markerDrawable
                    }


                    /*
                     * =================================================
                     * MARKER CLICK
                     * =================================================
                     *
                     * Instead of showing only osmdroid's
                     * title/snippet, we tell Compose which
                     * landmark was clicked.
                     */

                    marker.setOnMarkerClickListener { clickedMarker, _ ->

                        selectedLandmark =
                            landmark

                        /*
                         * Center the clicked marker
                         * slightly if desired.
                         */
                        mapView.controller
                            .animateTo(
                                clickedMarker.position
                            )

                        /*
                         * Returning true means we handle
                         * the click ourselves.
                         */
                        true
                    }


                    mapView.overlays.add(
                        marker
                    )
                }


                /*
                 * =================================================
                 * USER LOCATION
                 * =================================================
                 */

                userLocation?.let { location ->

                    val userMarker =
                        Marker(mapView)

                    userMarker.position =
                        location

                    userMarker.title =
                        "Your Location"

                    userMarker.snippet =
                        "Current GPS position"


                    /*
                     * Blue location marker
                     */
                    val userDrawable =
                        ContextCompat.getDrawable(
                            mapView.context,
                            R.drawable.marker_default
                        )?.mutate()

                    userDrawable?.setTint(
                        AndroidColor.rgb(
                            30,
                            120,
                            255
                        )
                    )

                    if (
                        userDrawable != null
                    ) {

                        userMarker.icon =
                            userDrawable
                    }

                    mapView.overlays.add(
                        userMarker
                    )
                }


                mapView.invalidate()
            }
        )


        /*
         * ============================================================
         * SCORE LEGEND
         * ============================================================
         */

        Column(
            modifier =
                Modifier
                    .padding(12.dp)
                    .background(
                        color =
                            Color.White.copy(
                                alpha = 0.92f
                            ),
                        shape =
                            RoundedCornerShape(
                                10.dp
                            )
                    )
                    .padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    6.dp
                )
        ) {

            Text(
                text = "Score",

                style =
                    MaterialTheme
                        .typography
                        .titleSmall
            )


            ScoreLegendItem(
                color =
                    Color(
                        220,
                        40,
                        40
                    ),

                label = "Low"
            )


            ScoreLegendItem(
                color =
                    Color(
                        255,
                        193,
                        7
                    ),

                label = "Medium"
            )


            ScoreLegendItem(
                color =
                    Color(
                        40,
                        180,
                        70
                    ),

                label = "High"
            )


            ScoreLegendItem(
                color =
                    Color(
                        30,
                        120,
                        255
                    ),

                label = "You"
            )
        }


        /*
         * ============================================================
         * LANDMARK DETAIL CARD
         * ============================================================
         *
         * Appears when a landmark marker is clicked.
         */

        selectedLandmark?.let { landmark ->

            Card(
                modifier =
                    Modifier
                        .align(
                            Alignment.BottomCenter
                        )
                        .fillMaxWidth()
                        .padding(
                            12.dp
                        )
            ) {

                Column {

                    /*
                     * Landmark image
                     */
                    if (
                        !landmark.image
                            .isNullOrBlank()
                    ) {

                        AsyncImage(
                            model =
                                ApiConfig.BASE_URL +
                                        landmark.image,

                            contentDescription =
                                landmark.title
                                    ?: "Landmark image",

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(
                                        180.dp
                                    ),

                            contentScale =
                                ContentScale.Crop
                        )
                    }


                    /*
                     * Details
                     */
                    Column(
                        modifier =
                            Modifier.padding(
                                16.dp
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                6.dp
                            )
                    ) {

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                text =
                                    landmark.title
                                        ?: "Untitled Landmark",

                                style =
                                    MaterialTheme
                                        .typography
                                        .titleLarge
                            )


                            /*
                             * Close button
                             */
                            IconButton(
                                onClick = {
                                    selectedLandmark =
                                        null
                                }
                            ) {

                                Text(
                                    text = "✕"
                                )
                            }
                        }


                        Text(
                            text =
                                "Score: ${landmark.score}",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge
                        )


                        Text(
                            text =
                                "Visits: ${landmark.visitCount}",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )


                        Text(
                            text =
                                "Average distance: ${
                                    landmark.avgDistance
                                } m",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )
                    }
                }
            }
        }
    }
}


/*
 * ================================================================
 * SCORE LEGEND ITEM
 * ================================================================
 */

@Composable
private fun ScoreLegendItem(
    color: Color,
    label: String
) {

    Row(
        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(
                8.dp
            )
    ) {

        Box(
            modifier =
                Modifier
                    .size(12.dp)
                    .background(
                        color = color,
                        shape =
                            RoundedCornerShape(
                                50
                            )
                    )
        )

        Text(
            text = label,

            style =
                MaterialTheme
                    .typography
                    .bodySmall
        )
    }
}