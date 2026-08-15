package com.example.smartgeolandmarks.ui.activity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartgeolandmarks.data.local.AppDatabase
import com.example.smartgeolandmarks.data.local.VisitEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ActivityViewModel(
    application: Application
) : AndroidViewModel(application) {

    /*
     * ============================================================
     * ROOM DATABASE
     * ============================================================
     */

    private val database =
        AppDatabase.getDatabase(
            application
        )

    /*
     * ============================================================
     * VISIT HISTORY
     * ============================================================
     *
     * Room automatically updates this Flow whenever
     * the visits table changes.
     */

    val visits: StateFlow<List<VisitEntity>> =
        database
            .visitDatabaseAccess()
            .getVisitHistory()
            .stateIn(
                scope = viewModelScope,

                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),

                initialValue =
                    emptyList()
            )
}