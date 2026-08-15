package com.example.smartgeolandmarks.ui.landmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartgeolandmarks.data.model.Landmark
import com.example.smartgeolandmarks.data.repository.LandmarkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class LandmarksViewModel : ViewModel() {

    private val repository =
        LandmarkRepository()

    private val _landmarks =
        MutableStateFlow<List<Landmark>>(emptyList())

    val landmarks: StateFlow<List<Landmark>> =
        _landmarks.asStateFlow()

    private val _isLoading =
        MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()


    init {
        loadLandmarks()
    }


    /*
     * ============================================================
     * LOAD LANDMARKS
     * ============================================================
     */

    fun loadLandmarks() {

        viewModelScope.launch {

            _isLoading.value =
                true

            _errorMessage.value =
                null

            try {

                _landmarks.value =
                    repository.getLandmarks()

            } catch (
                e: IOException
            ) {

                /*
                 * Network / connection problem.
                 */

                _errorMessage.value =
                    "Unable to connect to the server. " +
                            "Please check your internet connection " +
                            "and try again."

            } catch (
                e: Exception
            ) {

                /*
                 * Any other unexpected API error.
                 */

                _errorMessage.value =
                    "Something went wrong while loading " +
                            "the landmarks. Please try again."

            } finally {

                _isLoading.value =
                    false
            }
        }
    }
}