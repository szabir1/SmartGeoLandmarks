package com.example.smartgeolandmarks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartgeolandmarks.ui.BottomNavigationBar
import com.example.smartgeolandmarks.ui.activity.ActivityScreen
import com.example.smartgeolandmarks.ui.add.AddViewScreen
import com.example.smartgeolandmarks.ui.landmarks.LandmarksScreen
import com.example.smartgeolandmarks.ui.landmarks.LandmarksViewModel
import com.example.smartgeolandmarks.ui.map.MapScreen
import com.example.smartgeolandmarks.ui.theme.SmartGeoLandmarksTheme
import androidx.compose.runtime.collectAsState

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            SmartGeoLandmarksTheme {

                var selectedIndex by remember {
                    mutableIntStateOf(1)
                }

                /*
                 * ONE shared ViewModel
                 *
                 * Map, Landmarks and Add screens
                 * all use this same instance.
                 */
                val landmarksViewModel:
                        LandmarksViewModel = viewModel()

                val landmarks =
                    landmarksViewModel.landmarks
                        .collectAsState()
                        .value

                Scaffold(
                    modifier =
                        Modifier.fillMaxSize(),

                    bottomBar = {

                        BottomNavigationBar(
                            selectedIndex =
                                selectedIndex,

                            onItemSelected = {
                                    index ->
                                selectedIndex = index
                            }
                        )
                    }
                ) { innerPadding ->

                    when (selectedIndex) {

                        0 -> {

                            MapScreen(
                                landmarks = landmarks,
                                modifier =
                                    Modifier.padding(
                                        innerPadding
                                    )
                            )
                        }

                        1 -> {

                            LandmarksScreen(
                                viewModel =
                                    landmarksViewModel
                            )
                        }

                        2 -> {

                            ActivityScreen()
                        }

                        3 -> {

                            AddViewScreen(
                                viewModel =
                                    landmarksViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}