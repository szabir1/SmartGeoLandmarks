package com.example.smartgeolandmarks.ui.visit

import android.content.Context

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import androidx.work.WorkInfo
import androidx.work.WorkManager

import com.example.smartgeolandmarks.data.worker.VisitWorkManager

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import java.util.UUID


class VisitViewModel : ViewModel() {

    private val _isVisiting =
        MutableStateFlow(false)

    val isVisiting: StateFlow<Boolean> =
        _isVisiting.asStateFlow()


    private val _message =
        MutableStateFlow<String?>(null)

    val message: StateFlow<String?> =
        _message.asStateFlow()


    private val _distance =
        MutableStateFlow<Double?>(null)

    val distance: StateFlow<Double?> =
        _distance.asStateFlow()


    /*
     * ============================================================
     * CURRENT WORK REQUEST
     * ============================================================
     *
     * This is the local WorkManager ID.
     *
     * It is NOT the server job_id.
     */

    private var currentWorkId: UUID? =
        null


    /*
     * ============================================================
     * START / QUEUE VISIT
     * ============================================================
     */

    fun visitLandmark(
        context: Context,
        landmarkId: Int,
        latitude: Double,
        longitude: Double
    ) {

        /*
         * Prevent another visit while one
         * is already being processed.
         */

        if (
            _isVisiting.value
        ) {
            return
        }


        /*
         * Reset previous result.
         */

        _isVisiting.value =
            true

        _message.value =
            "Queueing visit..."

        _distance.value =
            null


        viewModelScope.launch {

            try {

                /*
                 * =================================================
                 * CREATE WORKMANAGER REQUEST
                 * =================================================
                 *
                 * This does NOT contact the server.
                 *
                 * If the device is offline, WorkManager
                 * keeps the request ENQUEUED.
                 */

                val workId =
                    VisitWorkManager.startVisit(
                        context =
                            context,

                        landmarkId =
                            landmarkId,

                        userLatitude =
                            latitude,

                        userLongitude =
                            longitude
                    )


                /*
                 * Save local WorkManager ID.
                 */

                currentWorkId =
                    workId


                /*
                 * Start observing the WorkManager request.
                 */

                observeVisit(
                    context =
                        context,

                    workId =
                        workId
                )

            } catch (
                e: Exception
            ) {

                _isVisiting.value =
                    false

                _message.value =
                    "Visit failed: ${
                        e.message
                            ?: "Unknown error"
                    }"
            }
        }
    }


    /*
     * ============================================================
     * OBSERVE WORKMANAGER
     * ============================================================
     */

    private fun observeVisit(
        context: Context,
        workId: UUID
    ) {

        viewModelScope.launch {

            WorkManager
                .getInstance(
                    context.applicationContext
                )
                .getWorkInfoByIdFlow(
                    workId
                )
                .collect { workInfo ->

                    if (
                        workInfo == null
                    ) {
                        return@collect
                    }


                    when (
                        workInfo.state
                    ) {


                        /*
                         * =================================================
                         * ENQUEUED
                         * =================================================
                         *
                         * This is the important offline state.
                         *
                         * If there is no internet, WorkManager
                         * remains here until connectivity returns.
                         */

                        WorkInfo.State.ENQUEUED -> {

                            _isVisiting.value =
                                true

                            _message.value =
                                "Visit queued — waiting for internet..."
                        }


                        /*
                         * =================================================
                         * RUNNING
                         * =================================================
                         *
                         * Worker is now running.
                         *
                         * It will:
                         *
                         * 1. Send visit_landmark
                         * 2. Receive job_id
                         * 3. Poll get_job_status
                         */

                        WorkInfo.State.RUNNING -> {

                            _isVisiting.value =
                                true

                            _message.value =
                                "Processing visit..."
                        }


                        /*
                         * =================================================
                         * SUCCESS
                         * =================================================
                         */

                        WorkInfo.State.SUCCEEDED -> {

                            _isVisiting.value =
                                false


                            val resultDistance =
                                workInfo
                                    .outputData
                                    .getDouble(
                                        "distance",
                                        -1.0
                                    )


                            if (
                                resultDistance >=
                                0.0
                            ) {

                                _distance.value =
                                    resultDistance

                                _message.value =
                                    "Visit recorded successfully."

                            } else {

                                _message.value =
                                    "Visit completed."
                            }
                        }


                        /*
                         * =================================================
                         * FAILURE
                         * =================================================
                         */

                        WorkInfo.State.FAILED -> {

                            _isVisiting.value =
                                false


                            val error =
                                workInfo
                                    .outputData
                                    .getString(
                                        "error"
                                    )


                            _message.value =
                                error
                                    ?: "Visit processing failed."
                        }


                        /*
                         * =================================================
                         * CANCELLED
                         * =================================================
                         */

                        WorkInfo.State.CANCELLED -> {

                            _isVisiting.value =
                                false

                            _message.value =
                                "Visit was cancelled."
                        }


                        /*
                         * =================================================
                         * BLOCKED
                         * =================================================
                         */

                        WorkInfo.State.BLOCKED -> {

                            _isVisiting.value =
                                true

                            _message.value =
                                "Visit is waiting..."
                        }
                    }
                }
        }
    }


    /*
     * ============================================================
     * CLEAR MESSAGE
     * ============================================================
     */

    fun clearMessage() {

        _message.value =
            null

        _distance.value =
            null
    }


    /*
     * ============================================================
     * SHOW MESSAGE
     * ============================================================
     */

    fun showMessage(
        text: String
    ) {

        _message.value =
            text

        _isVisiting.value =
            false
    }
}