package com.example.smartgeolandmarks.data.worker

import android.content.Context

import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters

import com.example.smartgeolandmarks.data.local.AppDatabase
import com.example.smartgeolandmarks.data.local.VisitEntity
import com.example.smartgeolandmarks.data.repository.LandmarkRepository

import kotlinx.coroutines.delay


class VisitWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(
    appContext,
    workerParams
) {

    companion object {

        /*
         * ========================================================
         * INPUT VALUES
         * ========================================================
         *
         * These values are stored by VisitWorkManager.
         *
         * They allow the Worker to create the server visit
         * after internet becomes available.
         */

        const val KEY_LANDMARK_ID =
            "landmark_id"

        const val KEY_USER_LATITUDE =
            "user_latitude"

        const val KEY_USER_LONGITUDE =
            "user_longitude"


        /*
         * ========================================================
         * OUTPUT VALUES
         * ========================================================
         */

        const val KEY_JOB_ID =
            "job_id"

        const val KEY_DISTANCE =
            "distance"

        const val KEY_ERROR =
            "error"


        /*
         * ========================================================
         * POLLING SETTINGS
         * ========================================================
         */

        private const val MAX_ATTEMPTS =
            30

        private const val CHECK_INTERVAL =
            2000L
    }


    override suspend fun doWork(): Result {

        /*
         * ========================================================
         * GET LANDMARK ID
         * ========================================================
         */

        val landmarkId =
            inputData.getInt(
                KEY_LANDMARK_ID,
                -1
            )


        /*
         * ========================================================
         * GET USER LATITUDE
         * ========================================================
         */

        val userLatitude =
            inputData.getDouble(
                KEY_USER_LATITUDE,
                Double.NaN
            )


        /*
         * ========================================================
         * GET USER LONGITUDE
         * ========================================================
         */

        val userLongitude =
            inputData.getDouble(
                KEY_USER_LONGITUDE,
                Double.NaN
            )


        /*
         * ========================================================
         * VALIDATE INPUT
         * ========================================================
         */

        if (
            landmarkId == -1
        ) {

            return Result.failure(
                Data.Builder()
                    .putString(
                        KEY_ERROR,
                        "Invalid landmark ID."
                    )
                    .build()
            )
        }


        if (
            userLatitude.isNaN()
        ) {

            return Result.failure(
                Data.Builder()
                    .putString(
                        KEY_ERROR,
                        "Invalid user latitude."
                    )
                    .build()
            )
        }


        if (
            userLongitude.isNaN()
        ) {

            return Result.failure(
                Data.Builder()
                    .putString(
                        KEY_ERROR,
                        "Invalid user longitude."
                    )
                    .build()
            )
        }


        val repository =
            LandmarkRepository()


        return try {

            /*
             * ====================================================
             * CREATE VISIT JOB
             * ====================================================
             *
             * IMPORTANT:
             *
             * This is now the FIRST time we contact the server.
             *
             * Because the WorkRequest requires a connected
             * network, this should only happen when internet
             * is available.
             */

            val visitResponse =
                repository.visitLandmark(

                    landmarkId =
                        landmarkId,

                    userLatitude =
                        userLatitude,

                    userLongitude =
                        userLongitude
                )


            /*
             * ====================================================
             * GET SERVER JOB ID
             * ====================================================
             */

            val jobId =
                visitResponse.jobId


            if (
                jobId <= 0
            ) {

                return Result.failure(

                    Data.Builder()
                        .putString(
                            KEY_ERROR,
                            "Server returned an invalid visit job ID."
                        )
                        .build()
                )
            }


            /*
             * ====================================================
             * POLL JOB STATUS
             * ====================================================
             */

            var attempt = 0


            while (
                attempt < MAX_ATTEMPTS
            ) {

                val response =
                    repository.getJobStatus(
                        jobId = jobId
                    )


                /*
                 * =================================================
                 * JOB COMPLETED
                 * =================================================
                 */

                if (
                    response.status.equals(
                        "done",
                        ignoreCase = true
                    )
                ) {

                    val distance =
                        response.distance
                            ?: 0.0


                    /*
                     * =================================================
                     * GET LANDMARK TITLE
                     * =================================================
                     */

                    val landmarks =
                        repository.getLandmarks()


                    val landmark =
                        landmarks.firstOrNull {
                            it.id == landmarkId
                        }


                    val landmarkTitle =
                        landmark?.title
                            ?: "Unknown Landmark"


                    /*
                     * =================================================
                     * CREATE LOCAL VISIT RECORD
                     * =================================================
                     */

                    val visit =
                        VisitEntity(

                            landmarkId =
                                landmarkId,

                            landmarkTitle =
                                landmarkTitle,

                            distance =
                                distance,

                            visitedAt =
                                System.currentTimeMillis()
                        )


                    /*
                     * =================================================
                     * SAVE TO ROOM
                     * =================================================
                     */

                    val database =
                        AppDatabase
                            .getDatabase(
                                applicationContext
                            )


                    database
                        .visitDatabaseAccess()
                        .saveVisit(
                            visit
                        )


                    /*
                     * =================================================
                     * RETURN SUCCESS
                     * =================================================
                     */

                    return Result.success(

                        Data.Builder()

                            .putInt(
                                KEY_JOB_ID,
                                jobId
                            )

                            .putDouble(
                                KEY_DISTANCE,
                                distance
                            )

                            .build()
                    )
                }


                /*
                 * =================================================
                 * JOB FAILED
                 * =================================================
                 */

                if (
                    response.status.equals(
                        "failed",
                        ignoreCase = true
                    )
                ) {

                    return Result.failure(

                        Data.Builder()
                            .putInt(
                                KEY_JOB_ID,
                                jobId
                            )
                            .putString(
                                KEY_ERROR,
                                response.error
                                    ?: "Visit processing failed."
                            )
                            .build()
                    )
                }


                /*
                 * =================================================
                 * STILL PENDING
                 * =================================================
                 */

                attempt++

                delay(
                    CHECK_INTERVAL
                )
            }


            /*
             * ====================================================
             * POLLING TIMEOUT
             * ====================================================
             */

            Result.failure(

                Data.Builder()
                    .putInt(
                        KEY_JOB_ID,
                        jobId
                    )
                    .putString(
                        KEY_ERROR,
                        "Visit processing timed out."
                    )
                    .build()
            )

        } catch (
            e: Exception
        ) {

            /*
             * ====================================================
             * TEMPORARY NETWORK / SERVER ERROR
             * ====================================================
             *
             * IMPORTANT:
             *
             * Do NOT mark the offline visit as permanently failed.
             *
             * WorkManager will retry the Worker because the
             * WorkRequest has NetworkType.CONNECTED and a
             * backoff policy.
             */

            Result.retry()
        }
    }
}