package com.example.smartgeolandmarks.data.worker

import android.content.Context

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

import java.util.UUID
import java.util.concurrent.TimeUnit

object VisitWorkManager {

    /*
     * ============================================================
     * START / QUEUE VISIT
     * ============================================================
     *
     * IMPORTANT:
     *
     * This function does NOT call the server.
     *
     * It only creates a WorkManager job containing:
     *
     *     landmark ID
     *     user latitude
     *     user longitude
     *
     * WorkManager waits until internet is available.
     *
     * The actual visit_landmark API request will be performed
     * inside VisitWorker.
     */

    fun startVisit(
        context: Context,
        landmarkId: Int,
        userLatitude: Double,
        userLongitude: Double
    ): UUID {

        /*
         * ========================================================
         * NETWORK CONSTRAINT
         * ========================================================
         *
         * Worker will not run while there is no internet.
         */

        val constraints =
            Constraints.Builder()
                .setRequiredNetworkType(
                    NetworkType.CONNECTED
                )
                .build()


        /*
         * ========================================================
         * INPUT DATA
         * ========================================================
         *
         * Store everything required to create the visit later.
         */

        val inputData =
            Data.Builder()
                .putInt(
                    VisitWorker.KEY_LANDMARK_ID,
                    landmarkId
                )
                .putDouble(
                    VisitWorker.KEY_USER_LATITUDE,
                    userLatitude
                )
                .putDouble(
                    VisitWorker.KEY_USER_LONGITUDE,
                    userLongitude
                )
                .build()


        /*
         * ========================================================
         * CREATE WORK REQUEST
         * ========================================================
         */

        val workRequest =
            OneTimeWorkRequestBuilder<VisitWorker>()

                .setInputData(
                    inputData
                )

                .setConstraints(
                    constraints
                )

                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    10,
                    TimeUnit.SECONDS
                )

                .build()


        /*
         * ========================================================
         * UNIQUE WORK NAME
         * ========================================================
         *
         * We don't have a server job_id yet because the server
         * hasn't been contacted.
         *
         * Therefore use the WorkRequest UUID.
         */

        val workName =
            "visit_request_${workRequest.id}"


        /*
         * ========================================================
         * ENQUEUE WORK
         * ========================================================
         */

        WorkManager
            .getInstance(
                context.applicationContext
            )
            .enqueueUniqueWork(

                workName,

                ExistingWorkPolicy.KEEP,

                workRequest
            )


        /*
         * Return the local WorkManager ID.
         *
         * This is NOT the server job_id.
         */

        return workRequest.id
    }
}