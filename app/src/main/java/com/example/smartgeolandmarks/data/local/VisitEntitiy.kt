package com.example.smartgeolandmarks.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visits")
data class VisitEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val landmarkId: Int,

    val landmarkTitle: String,

    val distance: Double,

    val visitedAt: Long
)