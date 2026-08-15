package com.example.smartgeolandmarks.data.repository

import android.content.Context
import android.net.Uri
import com.example.smartgeolandmarks.data.model.BasicLandmarkResponse
import com.example.smartgeolandmarks.data.model.CreateLandmarkResponse
import com.example.smartgeolandmarks.data.model.Landmark
import com.example.smartgeolandmarks.data.model.VisitJobResponse
import com.example.smartgeolandmarks.data.remote.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class LandmarkRepository {

    private val api =
        RetrofitClient.api


    /*
     * ============================================================
     * GET LANDMARKS
     * ============================================================
     */

    suspend fun getLandmarks(): List<Landmark> {

        return api.getLandmarks()
    }


    /*
     * ============================================================
     * CREATE LANDMARK
     * ============================================================
     */

    suspend fun createLandmark(
        context: Context,
        title: String,
        latitude: Double,
        longitude: Double,
        imageUri: Uri?
    ): CreateLandmarkResponse {

        val titleBody =
            title.toRequestBody(
                "text/plain".toMediaTypeOrNull()
            )

        val latBody =
            latitude.toString().toRequestBody(
                "text/plain".toMediaTypeOrNull()
            )

        val lonBody =
            longitude.toString().toRequestBody(
                "text/plain".toMediaTypeOrNull()
            )

        val imagePart =
            imageUri?.let { uri ->

                val contentResolver =
                    context.contentResolver

                val mimeType =
                    contentResolver.getType(uri)
                        ?: "image/jpeg"

                val imageBytes =
                    contentResolver
                        .openInputStream(uri)
                        ?.use { inputStream ->
                            inputStream.readBytes()
                        }
                        ?: throw Exception(
                            "Unable to read selected image"
                        )

                val imageRequestBody =
                    imageBytes.toRequestBody(
                        mimeType.toMediaTypeOrNull()
                    )

                MultipartBody.Part.createFormData(
                    "image",
                    "landmark_image",
                    imageRequestBody
                )
            }

        return api.createLandmark(
            title = titleBody,
            lat = latBody,
            lon = lonBody,
            image = imagePart
        )
    }


    /*
     * ============================================================
     * DELETE LANDMARK
     * ============================================================
     */

    suspend fun deleteLandmark(
        landmarkId: Int
    ): BasicLandmarkResponse {

        return api.deleteLandmark(
            landmarkId = landmarkId
        )
    }


    /*
     * ============================================================
     * RESTORE LANDMARK
     * ============================================================
     */

    suspend fun restoreLandmark(
        landmarkId: Int
    ): BasicLandmarkResponse {

        return api.restoreLandmark(
            landmarkId = landmarkId
        )
    }


    /*
     * ============================================================
     * VISIT LANDMARK
     * ============================================================
     */

    suspend fun visitLandmark(
        landmarkId: Int,
        userLatitude: Double,
        userLongitude: Double
    ): VisitJobResponse {

        return api.visitLandmark(
            request =
                com.example.smartgeolandmarks.data.model.VisitRequest(
                    landmarkId = landmarkId,
                    userLat = userLatitude,
                    userLon = userLongitude
                )
        )
    }


    /*
     * ============================================================
     * GET JOB STATUS
     * ============================================================
     */

    suspend fun getJobStatus(
        jobId: Int
    ): VisitJobResponse {

        return api.getJobStatus(
            jobId = jobId
        )
    }
}