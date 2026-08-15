package com.example.smartgeolandmarks.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDatabaseAccess {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVisit(
        visit: VisitEntity
    )

    @Query(
        "SELECT * FROM visits ORDER BY visitedAt DESC"
    )
    fun getVisitHistory(): Flow<List<VisitEntity>>

    @Query("DELETE FROM visits")
    suspend fun clearVisitHistory()
}