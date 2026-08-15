package com.example.smartgeolandmarks.ui.add

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text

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
import coil.compose.rememberAsyncImagePainter

import com.example.smartgeolandmarks.data.model.Landmark
import com.example.smartgeolandmarks.data.remote.ApiConfig
import com.example.smartgeolandmarks.data.repository.LandmarkRepository
import com.example.smartgeolandmarks.ui.landmarks.LandmarksViewModel

import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Composable
fun AddViewScreen(
    viewModel: LandmarksViewModel = viewModel()
) {

    var showAddForm by remember {
        mutableStateOf(false)
    }

    var showViewList by remember {
        mutableStateOf(false)
    }


    when {

        showAddForm -> {

            AddLandmarkForm(
                viewModel = viewModel,

                onBack = {
                    showAddForm = false
                }
            )
        }


        showViewList -> {

            ViewLandmarksScreen(
                viewModel = viewModel,

                onBack = {
                    showViewList = false
                }
            )
        }


        else -> {

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(
                            start = 24.dp,
                            top = 24.dp,
                            end = 24.dp,
                            bottom = 100.dp
                        ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        16.dp
                    )
            ) {

                Text(
                    text =
                        "Add / View Landmarks",

                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall
                )


                Text(
                    text =
                        "Manage landmarks in SmartGeoLandmarks.",

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge
                )


                Button(
                    onClick = {
                        showAddForm = true
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        "Add Landmark"
                    )
                }


                OutlinedButton(
                    onClick = {
                        showViewList = true
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        "View Landmarks"
                    )
                }
            }
        }
    }
}


/*
 * ================================================================
 * VIEW LANDMARKS SCREEN
 * ================================================================
 */

@Composable
private fun ViewLandmarksScreen(
    viewModel: LandmarksViewModel,
    onBack: () -> Unit
) {

    val scope =
        rememberCoroutineScope()

    val landmarks by
    viewModel.landmarks.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val errorMessage by
    viewModel.errorMessage.collectAsState()


    var actionMessage by remember {
        mutableStateOf<String?>(null)
    }

    var processingId by remember {
        mutableStateOf<Int?>(null)
    }

    val repository =
        remember {
            LandmarkRepository()
        }


    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            OutlinedButton(
                onClick = onBack
            ) {

                Text(
                    "Back"
                )
            }


            Spacer(
                modifier =
                    Modifier.width(12.dp)
            )


            Text(
                text =
                    "All Landmarks",

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall
            )
        }


        actionMessage?.let { message ->

            Text(
                text = message,

                modifier =
                    Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),

                color =
                    if (
                        message.startsWith("Success")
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


        when {

            isLoading -> {

                Column(
                    modifier =
                        Modifier.fillMaxSize(),

                    verticalArrangement =
                        Arrangement.Center,

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    CircularProgressIndicator()
                }
            }


            errorMessage != null -> {

                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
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


            landmarks.isEmpty() -> {

                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                16.dp
                            ),

                    verticalArrangement =
                        Arrangement.Center,

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        "No landmarks found."
                    )
                }
            }


            else -> {

                LazyColumn(
                    modifier =
                        Modifier.fillMaxSize(),

                    contentPadding =
                        androidx.compose
                            .foundation
                            .layout
                            .PaddingValues(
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
                        items = landmarks,

                        key = {
                            it.id
                        }
                    ) { landmark ->

                        ViewLandmarkCard(
                            landmark =
                                landmark,

                            isProcessing =
                                processingId ==
                                        landmark.id,

                            onDelete = {

                                if (
                                    processingId != null
                                ) {
                                    return@ViewLandmarkCard
                                }


                                processingId =
                                    landmark.id

                                actionMessage =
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
                                            !response.error
                                                .isNullOrBlank()
                                        ) {

                                            actionMessage =
                                                "Failed: ${response.error}"

                                        } else {

                                            viewModel
                                                .loadLandmarks()

                                            actionMessage =
                                                "Success: Landmark deleted."
                                        }

                                    } catch (
                                        e: Exception
                                    ) {

                                        actionMessage =
                                            "Failed to delete landmark: ${
                                                e.message
                                                    ?: "Unable to connect to the server."
                                            }"

                                    } finally {

                                        processingId =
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


/*
 * ================================================================
 * LANDMARK CARD
 * ================================================================
 */

@Composable
private fun ViewLandmarkCard(
    landmark: Landmark,
    isProcessing: Boolean,
    onDelete: () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column {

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

                Text(
                    text =
                        landmark.title
                            ?: "Untitled Landmark",

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge
                )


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
                        "Latitude: ${landmark.lat}"
                )


                Text(
                    text =
                        "Longitude: ${landmark.lon}"
                )


                Text(
                    text =
                        "Visits: ${landmark.visitCount}"
                )


                Text(
                    text =
                        "Average distance: ${landmark.avgDistance}"
                )


                Text(
                    text =
                        if (
                            landmark.isActive == 1
                        ) {
                            "Status: Active"
                        } else {
                            "Status: Inactive"
                        },

                    color =
                        if (
                            landmark.isActive == 1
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
                    landmark.isActive == 1
                ) {

                    Button(

                        onClick =
                            onDelete,

                        modifier =
                            Modifier.fillMaxWidth(),

                        enabled =
                            !isProcessing
                    ) {

                        if (
                            isProcessing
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


/*
 * ================================================================
 * ADD LANDMARK FORM
 * ================================================================
 */

@Composable
private fun AddLandmarkForm(
    viewModel: LandmarksViewModel,
    onBack: () -> Unit
) {

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()


    val fusedLocationClient =
        remember {

            LocationServices
                .getFusedLocationProviderClient(
                    context
                )
        }


    var title by remember {
        mutableStateOf("")
    }

    var latitude by remember {
        mutableStateOf("")
    }

    var longitude by remember {
        mutableStateOf("")
    }

    var selectedImageUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var isSaving by remember {
        mutableStateOf(false)
    }

    var isGettingLocation by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf<String?>(null)
    }


    fun validateImage(
        uri: Uri
    ): String? {

        val mimeType =
            context.contentResolver
                .getType(uri)


        if (
            mimeType != "image/jpeg" &&
            mimeType != "image/png" &&
            mimeType != "image/webp"
        ) {

            return "Unsupported image format. Please select JPEG, PNG, or WebP."
        }


        val fileSize =
            context.contentResolver
                .openAssetFileDescriptor(
                    uri,
                    "r"
                )
                ?.use { descriptor ->
                    descriptor.length
                }


        if (
            fileSize != null &&
            fileSize > 2 * 1024 * 1024
        ) {

            return "Image is too large. Maximum size is 2 MB."
        }


        return null
    }


    val imagePickerLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts
                    .GetContent()

        ) { uri ->

            if (
                uri == null
            ) {

                return@rememberLauncherForActivityResult
            }


            val validationError =
                validateImage(
                    uri
                )


            if (
                validationError != null
            ) {

                selectedImageUri =
                    null

                message =
                    validationError

            } else {

                selectedImageUri =
                    uri

                message =
                    "Image selected successfully."
            }
        }


    fun requestCurrentLocation() {

        isGettingLocation =
            true

        message =
            null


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

                        latitude =
                            location.latitude
                                .toString()

                        longitude =
                            location.longitude
                                .toString()

                        message =
                            "Location found successfully."

                    } else {

                        message =
                            "Unable to get your current location. Please try again."
                    }


                    isGettingLocation =
                        false
                }

                .addOnFailureListener { exception ->

                    message =
                        "Unable to get your current location. Please try again."

                    isGettingLocation =
                        false
                }

        } catch (
            e: SecurityException
        ) {

            message =
                "Location permission is required."

            isGettingLocation =
                false
        }
    }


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
                ] == true

                        ||

                        permissions[
                            Manifest.permission
                                .ACCESS_COARSE_LOCATION
                        ] == true


            if (
                granted
            ) {

                requestCurrentLocation()

            } else {

                message =
                    "Location permission is required."
            }
        }


    fun getCurrentLocation() {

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

            requestCurrentLocation()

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


    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    start = 24.dp,
                    top = 16.dp,
                    end = 24.dp,
                    bottom = 120.dp
                ),

        verticalArrangement =
            Arrangement.spacedBy(
                12.dp
            )
    ) {

        Text(
            text =
                "Add Landmark",

            style =
                MaterialTheme
                    .typography
                    .headlineSmall
        )


        OutlinedTextField(

            value =
                title,

            onValueChange = {

                title =
                    it

                message =
                    null
            },

            label = {
                Text("Title")
            },

            modifier =
                Modifier.fillMaxWidth(),

            singleLine =
                true
        )


        OutlinedTextField(

            value =
                latitude,

            onValueChange = {

                latitude =
                    it

                message =
                    null
            },

            label = {
                Text("Latitude")
            },

            modifier =
                Modifier.fillMaxWidth(),

            singleLine =
                true
        )


        OutlinedTextField(

            value =
                longitude,

            onValueChange = {

                longitude =
                    it

                message =
                    null
            },

            label = {
                Text("Longitude")
            },

            modifier =
                Modifier.fillMaxWidth(),

            singleLine =
                true
        )


        Button(

            onClick = {
                getCurrentLocation()
            },

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isGettingLocation &&
                        !isSaving
        ) {

            if (
                isGettingLocation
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
                    "Use My Current Location"
                )
            }
        }


        Button(

            onClick = {

                imagePickerLauncher
                    .launch(
                        "image/*"
                    )
            },

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isSaving
        ) {

            Text(

                if (
                    selectedImageUri == null
                ) {
                    "Select Image"
                } else {
                    "Change Image"
                }
            )
        }


        selectedImageUri?.let { uri ->

            Image(

                painter =
                    rememberAsyncImagePainter(
                        uri
                    ),

                contentDescription =
                    "Selected landmark image",

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(
                            220.dp
                        ),

                contentScale =
                    ContentScale.Crop
            )
        }


        message?.let { text ->

            Text(

                text =
                    text,

                color =
                    if (
                        text.startsWith("Success") ||
                        text.startsWith("Location found") ||
                        text.startsWith("Image selected")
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


        Button(

            onClick = {

                val lat =
                    latitude.toDoubleOrNull()

                val lon =
                    longitude.toDoubleOrNull()


                when {

                    title.isBlank() -> {

                        message =
                            "Please enter a title."
                    }


                    lat == null -> {

                        message =
                            "Please enter a valid latitude."
                    }


                    lon == null -> {

                        message =
                            "Please enter a valid longitude."
                    }


                    lat !in -90.0..90.0 -> {

                        message =
                            "Latitude must be between -90 and 90."
                    }


                    lon !in -180.0..180.0 -> {

                        message =
                            "Longitude must be between -180 and 180."
                    }


                    isSaving -> {
                    }


                    else -> {

                        isSaving =
                            true

                        message =
                            null


                        scope.launch {

                            try {

                                val repository =
                                    LandmarkRepository()


                                val response =
                                    withContext(
                                        Dispatchers.IO
                                    ) {

                                        repository
                                            .createLandmark(

                                                context =
                                                    context,

                                                title =
                                                    title.trim(),

                                                latitude =
                                                    lat,

                                                longitude =
                                                    lon,

                                                imageUri =
                                                    selectedImageUri
                                            )
                                    }


                                viewModel
                                    .loadLandmarks()


                                isSaving =
                                    false

                                message =
                                    "Success! Landmark created. ID: ${response.id}"


                                title =
                                    ""

                                latitude =
                                    ""

                                longitude =
                                    ""

                                selectedImageUri =
                                    null

                            } catch (
                                e: Exception
                            ) {

                                isSaving =
                                    false

                                message =
                                    "Unable to create the landmark. Please check your connection and try again."
                            }
                        }
                    }
                }
            },

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isSaving &&
                        !isGettingLocation
        ) {

            if (
                isSaving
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
                    "Save Landmark"
                )
            }
        }


        OutlinedButton(

            onClick =
                onBack,

            modifier =
                Modifier.fillMaxWidth(),

            enabled =
                !isSaving &&
                        !isGettingLocation
        ) {

            Text(
                "Back"
            )
        }
    }
}