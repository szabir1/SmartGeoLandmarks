package com.example.smartgeolandmarks.data.remote

import com.example.smartgeolandmarks.data.model.BasicLandmarkResponse
import com.example.smartgeolandmarks.data.model.CreateLandmarkResponse
import com.example.smartgeolandmarks.data.model.Landmark
import com.example.smartgeolandmarks.data.model.VisitJobResponse
import com.example.smartgeolandmarks.data.model.VisitRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface LandmarkApiService {



    @GET("api.php")
    suspend fun getLandmarks(
        @Query("action")
        action: String = "get_landmarks",

        @Query("key")
        key: String = ApiConfig.API_KEY
    ): List<Landmark>




    @Multipart
    @POST("api.php")
    suspend fun createLandmark(
        @Query("action")
        action: String = "create_landmark",

        @Query("key")
        key: String = ApiConfig.API_KEY,

        @Part("title")
        title: RequestBody,

        @Part("lat")
        lat: RequestBody,

        @Part("lon")
        lon: RequestBody,

        @Part
        image: MultipartBody.Part? = null
    ): CreateLandmarkResponse



    @FormUrlEncoded
    @POST("api.php")
    suspend fun deleteLandmark(
        @Query("action")
        action: String = "delete_landmark",

        @Query("key")
        key: String = ApiConfig.API_KEY,

        @Field("id")
        landmarkId: Int
    ): BasicLandmarkResponse


    /*
     * ============================================================
     * RESTORE LANDMARK
     * ============================================================
     *
     * API expects:
     *
     * Content-Type:
     * application/x-www-form-urlencoded
     *
     * Body:
     * id=LANDMARK_ID
     */

    @FormUrlEncoded
    @POST("api.php")
    suspend fun restoreLandmark(
        @Query("action")
        action: String = "restore_landmark",

        @Query("key")
        key: String = ApiConfig.API_KEY,

        @Field("id")
        landmarkId: Int
    ): BasicLandmarkResponse


    /*
     * ============================================================
     * VISIT LANDMARK
     * ============================================================
     */

    @POST("api.php")
    suspend fun visitLandmark(
        @Query("action")
        action: String = "visit_landmark",

        @Query("key")
        key: String = ApiConfig.API_KEY,

        @Body
        request: VisitRequest
    ): VisitJobResponse


    /*
     * ============================================================
     * GET JOB STATUS
     * ============================================================
     */

    @GET("api.php")
    suspend fun getJobStatus(
        @Query("action")
        action: String = "get_job_status",

        @Query("key")
        key: String = ApiConfig.API_KEY,

        @Query("job_id")
        jobId: Int
    ): VisitJobResponse
}