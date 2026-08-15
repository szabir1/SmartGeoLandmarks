package com.example.smartgeolandmarks.data.model

import com.google.gson.annotations.SerializedName

data class VisitRequest(
    @SerializedName("landmark_id")
    val landmarkId: Int,

    @SerializedName("user_lat")
    val userLat: Double,

    @SerializedName("user_lon")
    val userLon: Double
)

data class VisitJobResponse(
    @SerializedName("job_id")
    val jobId: Int,

    val status: String,

    val distance: Double? = null,

    val error: String? = null
)