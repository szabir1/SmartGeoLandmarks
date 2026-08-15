package com.example.smartgeolandmarks.data.model

import com.google.gson.annotations.SerializedName

data class Landmark(
    val id: Int,
    val title: String?,
    val lat: Double,
    val lon: Double,
    val image: String?,

    @SerializedName("is_active")
    val isActive: Int,

    @SerializedName("visit_count")
    val visitCount: Int,

    @SerializedName("avg_distance")
    val avgDistance: Double,

    val score: Double
)