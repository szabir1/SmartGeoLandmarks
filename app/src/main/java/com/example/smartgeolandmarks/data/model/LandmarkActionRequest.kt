package com.example.smartgeolandmarks.data.model

import com.google.gson.annotations.SerializedName

data class LandmarkActionRequest(
    @SerializedName("landmark_id")
    val landmarkId: Int
)