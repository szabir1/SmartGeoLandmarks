package com.example.smartgeolandmarks.ui.landmarks

import android.Manifest
import android.content.pm.PackageManager

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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

import androidx.lifecycle.viewmodel.compose.viewModel

import coil.compose.AsyncImage

import com.example.smartgeolandmarks.data.model.Landmark
import com.example.smartgeolandmarks.data.remote.ApiConfig
import com.example.smartgeolandmarks.data.repository.LandmarkRepository
import com.example.smartgeolandmarks.ui.visit.VisitViewModel

import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
fun LandmarksScreen(
    viewModel: LandmarksViewModel = viewModel()
) {

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()


    val landmarks by
    viewModel.landmarks.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()


    /*
     * ============================================================
     * SORTING
     * ============================================================
     */

    var sortDescending by
    remember {
        mutableStateOf(true)
    }


    /*
     * ============================================================
     * MINIMUM SCORE FILTER
     * ============================================================
     */

    var minimumScoreText by
    remember {
        mutableStateOf("")
    }

    var minimumScore by
    remember {
        mutableStateOf<Double?>(null)
    }


    /*
     * ============================================================
     * DELETE
     * ============================================================
     */

    var deletingLandmarkId by
    remember {
        mutableStateOf<Int?>(null)
    }

    var deleteMessage by
    remember {
        mutableStateOf<String?>(null)
    }


    /*
     * ============================================================
     * RESTORE
     * ============================================================
     */

    var restoreLandmarkIdText by
    remember {
        mutableStateOf("")
    }

    var isRestoring by
    remember {
        mutableStateOf(false)
    }

    var restoreMessage by
    remember {
        mutableStateOf<String?>(null)
    }


    /*
     * ============================================================
     * REPOSITORY
     * ============================================================
     */

    val repository =
        remember {
            LandmarkRepository()
        }


    /*
     * ============================================================
     * VISIT VIEWMODEL
     * ============================================================
     */

    val visitViewModel: VisitViewModel =
        viewModel()

    val isVisiting by
    visitViewModel.isVisiting
        .collectAsState()

    val visitMessage by
    visitViewModel.message
        .collectAsState()

    val visitDistance by
    visitViewModel.distance
        .collectAsState()


    /*
     * ============================================================
     * LOCATION
     * ============================================================
     */

    val fusedLocationClient =
        remember {
            LocationServices
                .getFusedLocationProviderClient(
                    context
                )
        }


    var selectedLandmarkId by
    remember {
        mutableStateOf<Int?>(null)
    }


    /*
     * ============================================================
     * START VISIT WITH LOCATION
     * ============================================================
     */

    fun startVisitWithLocation(
        landmarkId: Int
    ) {

        try {

            fusedLocationClient
                .getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    null
                )
                .addOnSuccessListener { location ->

                    if (
                        location != null
                    ) {

                        selectedLandmarkId =
                            landmarkId

                        visitViewModel.visitLandmark(
                            context =
                                context,

                            landmarkId =
                                landmarkId,

                            latitude =
                                location.latitude,

                            longitude =
                                location.longitude
                        )

                    } else {

                        visitViewModel.showMessage(
                            "Unable to get your current location. Please try again."
                        )
                    }
                }

                .addOnFailureListener {

                    visitViewModel.showMessage(
                        "Unable to get your current location. Please try again."
                    )
                }

        } catch (
            e: SecurityException
        ) {

            visitViewModel.showMessage(
                "Location permission is required."
            )
        }
    }


    /*
     * ============================================================
     * LOCATION PERMISSION
     * ============================================================
     */

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[
                    Manifest.permission
                        .ACCESS_FINE_LOCATION
                ] == true ||

                        permissions[
                            Manifest.permission
                                .ACCESS_COARSE_LOCATION
                        ] == true

            if (
                granted
            ) {

                selectedLandmarkId?.let { landmarkId ->

                    startVisitWithLocation(
                        landmarkId
                    )
                }

            } else {

                visitViewModel.showMessage(
                    "Location permission is required."
                )
            }
        }


    /*
     * ============================================================
     * START VISIT
     * ============================================================
     */

    fun startVisit(
        landmarkId: Int
    ) {

        selectedLandmarkId =
            landmarkId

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

        if (
            fineGranted ||
            coarseGranted
        ) {

            startVisitWithLocation(
                landmarkId
            )

        } else {

            locationPermissionLauncher
                .launch(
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
     * SORT LANDMARKS
     * ============================================================
     */

    val sortedLandmarks =
        landmarks.sortedBy {
            it.score
        }


    /*
     * ============================================================
     * FILTER LANDMARKS
     * ============================================================
     */

    val filteredLandmarks =
        if (
            minimumScore == null
        ) {

            sortedLandmarks

        } else {

            sortedLandmarks.filter { landmark ->

                landmark.score >=
                        minimumScore!!
            }
        }


    /*
     * ============================================================
     * FINAL DISPLAY LIST
     * ============================================================
     */

    val displayedLandmarks =
        if (
            sortDescending
        ) {

            filteredLandmarks.reversed()

        } else {

            filteredLandmarks
        }


    /*
     * ============================================================
     * SCREEN
     * ============================================================
     */

    when {

        /*
         * ========================================================
         * LOADING
         * ========================================================
         */

        isLoading -> {

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),

                verticalArrangement =
                    Arrangement.Center,

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                CircularProgressIndicator()
            }
        }


        /*
         * ========================================================
         * ERROR
         * ========================================================
         */

        errorMessage != null -> {

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(
                            16.dp
                        )
            ) {

                Text(
                    text =
                        errorMessage!!,

                    color =
                        MaterialTheme
                            .colorScheme
                            .error
                )
            }
        }


        /*
         * ========================================================
         * MAIN CONTENT
         * ========================================================
         */

        else -> {

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
            ) {


                /*
                 * =================================================
                 * FILTER
                 * =================================================
                 */

                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 10.dp
                            ),

                    verticalArrangement =
                        Arrangement.spacedBy(
                            8.dp
                        )
                ) {

                    Text(
                        text =
                            "Filter by Minimum Score",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )


                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(
                                8.dp
                            ),

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        OutlinedTextField(

                            value =
                                minimumScoreText,

                            onValueChange = {
                                minimumScoreText =
                                    it
                            },

                            modifier =
                                Modifier.weight(
                                    1f
                                ),

                            label = {
                                Text(
                                    "Minimum score"
                                )
                            },

                            placeholder = {
                                Text(
                                    "Example: 0.70"
                                )
                            },

                            singleLine =
                                true
                        )


                        Button(
                            onClick = {

                                val value =
                                    minimumScoreText
                                        .toDoubleOrNull()

                                minimumScore =
                                    value
                            }
                        ) {

                            Text(
                                "Apply"
                            )
                        }
                    }


                    if (
                        minimumScore != null
                    ) {

                        TextButton(
                            onClick = {

                                minimumScoreText =
                                    ""

                                minimumScore =
                                    null
                            }
                        ) {

                            Text(
                                "Clear Filter"
                            )
                        }
                    }
                }


                /*
                 * =================================================
                 * SORT
                 * =================================================
                 */

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 4.dp
                            ),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text =
                            if (
                                sortDescending
                            ) {
                                "Score: High → Low"
                            } else {
                                "Score: Low → High"
                            }
                    )


                    TextButton(
                        onClick = {

                            sortDescending =
                                !sortDescending
                        }
                    ) {

                        Text(
                            "Change"
                        )
                    }
                }


                /*
                 * =================================================
                 * RESTORE LANDMARK
                 * =================================================
                 */

                Card(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(
                                12.dp
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                8.dp
                            )
                    ) {

                        Text(
                            text =
                                "Restore Landmark",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                        )


                        Text(
                            text =
                                "Enter the ID of a soft-deleted landmark.",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )


                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    8.dp
                                ),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            OutlinedTextField(

                                value =
                                    restoreLandmarkIdText,

                                onValueChange = {

                                    restoreLandmarkIdText =
                                        it.filter {
                                                character ->
                                            character.isDigit()
                                        }

                                    restoreMessage =
                                        null
                                },

                                modifier =
                                    Modifier.weight(
                                        1f
                                    ),

                                label = {
                                    Text(
                                        "Landmark ID"
                                    )
                                },

                                singleLine =
                                    true
                            )


                            Button(

                                onClick = {

                                    val landmarkId =
                                        restoreLandmarkIdText
                                            .toIntOrNull()


                                    if (
                                        landmarkId == null ||
                                        landmarkId <= 0
                                    ) {

                                        restoreMessage =
                                            "Please enter a valid landmark ID."

                                        return@Button
                                    }


                                    if (
                                        isRestoring
                                    ) {
                                        return@Button
                                    }


                                    isRestoring =
                                        true

                                    restoreMessage =
                                        null


                                    scope.launch {

                                        try {

                                            val response =
                                                withContext(
                                                    Dispatchers.IO
                                                ) {

                                                    repository
                                                        .restoreLandmark(
                                                            landmarkId =
                                                                landmarkId
                                                        )
                                                }


                                            if (
                                                response.status
                                                    ?.equals(
                                                        "restored",
                                                        ignoreCase =
                                                            true
                                                    ) == true
                                            ) {

                                                restoreMessage =
                                                    "Success: Landmark restored."

                                                viewModel
                                                    .loadLandmarks()

                                                restoreLandmarkIdText =
                                                    ""

                                            } else {

                                                restoreMessage =
                                                    response.error
                                                        ?: "Unable to restore the landmark."
                                            }

                                        } catch (
                                            e: Exception
                                        ) {

                                            restoreMessage =
                                                "Unable to restore the landmark. Please check your connection and try again."

                                        } finally {

                                            isRestoring =
                                                false
                                        }
                                    }
                                },

                                enabled =
                                    !isRestoring
                            ) {

                                if (
                                    isRestoring
                                ) {

                                    CircularProgressIndicator(

                                        modifier =
                                            Modifier.height(
                                                20.dp
                                            ),

                                        strokeWidth =
                                            2.dp
                                    )

                                } else {

                                    Text(
                                        "Restore"
                                    )
                                }
                            }
                        }


                        restoreMessage?.let { message ->

                            Text(

                                text =
                                    message,

                                color =
                                    if (
                                        message.startsWith(
                                            "Success"
                                        )
                                    ) {

                                        MaterialTheme
                                            .colorScheme
                                            .primary

                                    } else {

                                        MaterialTheme
                                            .colorScheme
                                            .error
                                    }
                            )
                        }
                    }
                }


                /*
                 * =================================================
                 * LANDMARK COUNT
                 * =================================================
                 */

                Text(
                    text =
                        "Showing ${displayedLandmarks.size} of ${landmarks.size} landmarks",

                    modifier =
                        Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 5.dp
                        ),

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )


                /*
                 * =================================================
                 * DELETE MESSAGE
                 * =================================================
                 */

                deleteMessage?.let { message ->

                    Text(

                        text =
                            message,

                        modifier =
                            Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 6.dp
                            ),

                        color =
                            if (
                                message.startsWith(
                                    "Success"
                                )
                            ) {

                                MaterialTheme
                                    .colorScheme
                                    .primary

                            } else {

                                MaterialTheme
                                    .colorScheme
                                    .error
                            }
                    )
                }


                /*
                 * =================================================
                 * VISIT MESSAGE
                 * =================================================
                 */

                if (
                    visitMessage != null
                ) {

                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 6.dp
                                )
                    ) {

                        Text(

                            text =
                                visitMessage!!,

                            color =
                                if (
                                    visitMessage!!
                                        .startsWith(
                                            "Visit recorded"
                                        )
                                ) {

                                    MaterialTheme
                                        .colorScheme
                                        .primary

                                } else {

                                    MaterialTheme
                                        .colorScheme
                                        .error
                                }
                        )


                        if (
                            visitDistance != null
                        ) {

                            Text(
                                text =
                                    "Distance: ${visitDistance} m"
                            )
                        }
                    }
                }


                /*
                 * =================================================
                 * LANDMARK LIST
                 * =================================================
                 */

                if (
                    displayedLandmarks.isEmpty()
                ) {

                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(
                                    1f
                                )
                                .padding(
                                    24.dp
                                ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.Center
                    ) {

                        Text(
                            text =
                                if (
                                    minimumScore != null
                                ) {

                                    "No landmarks match the minimum score."

                                } else {

                                    "No landmarks found."
                                }
                        )
                    }

                } else {

                    LazyColumn(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(
                                    1f
                                ),

                        contentPadding =
                            PaddingValues(

                                start = 16.dp,

                                top = 8.dp,

                                end = 16.dp,

                                bottom = 110.dp
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                12.dp
                            )
                    ) {

                        items(

                            items =
                                displayedLandmarks,

                            key = {
                                it.id
                            }

                        ) { landmark ->

                            LandmarkCard(

                                landmark =
                                    landmark,

                                isVisiting =
                                    isVisiting &&
                                            selectedLandmarkId ==
                                            landmark.id,

                                isDeleting =
                                    deletingLandmarkId ==
                                            landmark.id,

                                onVisit = {

                                    startVisit(
                                        landmark.id
                                    )
                                },

                                onDelete = {

                                    if (
                                        deletingLandmarkId !=
                                        null
                                    ) {

                                        return@LandmarkCard
                                    }


                                    deletingLandmarkId =
                                        landmark.id

                                    deleteMessage =
                                        null


                                    scope.launch {

                                        try {

                                            val response =
                                                withContext(
                                                    Dispatchers.IO
                                                ) {

                                                    repository
                                                        .deleteLandmark(
                                                            landmarkId =
                                                                landmark.id
                                                        )
                                                }


                                            if (
                                                response.status ==
                                                "deleted"
                                            ) {

                                                viewModel
                                                    .loadLandmarks()

                                                deleteMessage =
                                                    "Success: Landmark deleted."

                                            } else {

                                                deleteMessage =
                                                    response.error
                                                        ?: "Unable to delete the landmark."
                                            }

                                        } catch (
                                            e: Exception
                                        ) {

                                            deleteMessage =
                                                "Unable to delete the landmark. Please check your connection and try again."

                                        } finally {

                                            deletingLandmarkId =
                                                null
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


/*
 * ================================================================
 * LANDMARK CARD
 * ================================================================
 */

@Composable
private fun LandmarkCard(

    landmark: Landmark,

    isVisiting: Boolean,

    isDeleting: Boolean,

    onVisit: () -> Unit,

    onDelete: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column {

            /*
             * IMAGE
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
                                200.dp
                            ),

                    contentScale =
                        ContentScale.Crop
                )
            }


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

                /*
                 * TITLE
                 */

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
                 * LANDMARK ID
                 */

                Text(

                    text =
                        "ID: ${landmark.id}",

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )


                /*
                 * SCORE
                 */

                Text(

                    text =
                        "Score: ${landmark.score}",

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge
                )


                /*
                 * VISIT BUTTON
                 */

                Button(

                    onClick =
                        onVisit,

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 8.dp
                            ),

                    enabled =
                        !isVisiting &&
                                !isDeleting
                ) {

                    if (
                        isVisiting
                    ) {

                        CircularProgressIndicator(

                            modifier =
                                Modifier.height(
                                    20.dp
                                ),

                            strokeWidth =
                                2.dp
                        )

                    } else {

                        Text(
                            "Visit Landmark"
                        )
                    }
                }


                /*
                 * DELETE BUTTON
                 */

                if (
                    landmark.isActive == 1
                ) {

                    Button(

                        onClick =
                            onDelete,

                        modifier =
                            Modifier.fillMaxWidth(),

                        enabled =
                            !isDeleting &&
                                    !isVisiting
                    ) {

                        if (
                            isDeleting
                        ) {

                            CircularProgressIndicator(

                                modifier =
                                    Modifier.height(
                                        20.dp
                                    ),

                                strokeWidth =
                                    2.dp
                            )

                        } else {

                            Text(
                                "Delete Landmark"
                            )
                        }
                    }
                }
            }
        }
    }
}