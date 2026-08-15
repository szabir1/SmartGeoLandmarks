package com.example.smartgeolandmarks.ui.activity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.smartgeolandmarks.data.local.VisitEntity

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun ActivityScreen(
    viewModel: ActivityViewModel = viewModel()
) {

    val visits by
    viewModel.visits.collectAsState()


    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
    ) {

        /*
         * ========================================================
         * HEADER
         * ========================================================
         */

        Text(
            text =
                "Activity",

            style =
                MaterialTheme
                    .typography
                    .headlineMedium,

            fontWeight =
                FontWeight.Bold,

            modifier =
                Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 16.dp
                )
        )


        /*
         * ========================================================
         * EMPTY STATE
         * ========================================================
         */

        if (
            visits.isEmpty()
        ) {

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            24.dp
                        ),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.Center
            ) {

                Text(
                    text =
                        "No visits yet.",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )


                Text(
                    text =
                        "Your completed landmark visits will appear here.",

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,

                    modifier =
                        Modifier.padding(
                            top = 8.dp
                        )
                )
            }

        } else {

            /*
             * ====================================================
             * VISIT COUNT
             * ====================================================
             */

            Text(
                text =
                    "${visits.size} visit${if (visits.size == 1) "" else "s"}",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,

                modifier =
                    Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )


            /*
             * ====================================================
             * VISIT LIST
             * ====================================================
             */

            LazyColumn(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(
                            1f
                        ),

                contentPadding =
                    PaddingValues(
                        start = 12.dp,
                        top = 8.dp,
                        end = 12.dp,
                        bottom = 110.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )
            ) {

                items(
                    items =
                        visits,

                    key = {
                        it.id
                    }
                ) { visit ->

                    VisitCard(
                        visit =
                            visit
                    )
                }
            }
        }
    }
}


/*
 * ================================================================
 * VISIT CARD
 * ================================================================
 */

@Composable
private fun VisitCard(
    visit: VisitEntity
) {

    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(
            modifier =
                Modifier.padding(
                    16.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(
                    8.dp
                )
        ) {

            Text(
                text =
                    visit.landmarkTitle,

                style =
                    MaterialTheme
                        .typography
                        .titleLarge,

                fontWeight =
                    FontWeight.Bold
            )


            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text =
                        "Distance"
                )

                Text(
                    text =
                        formatDistance(
                            visit.distance
                        ),

                    fontWeight =
                        FontWeight.SemiBold
                )
            }


            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text =
                        "Visited"
                )

                Text(
                    text =
                        formatDate(
                            visit.visitedAt
                        )
                )
            }
        }
    }
}


/*
 * ================================================================
 * FORMAT DISTANCE
 * ================================================================
 */

private fun formatDistance(
    distance: Double
): String {

    return if (
        distance < 1000
    ) {

        String.format(
            Locale.getDefault(),
            "%.1f m",
            distance
        )

    } else {

        String.format(
            Locale.getDefault(),
            "%.2f km",
            distance / 1000.0
        )
    }
}


/*
 * ================================================================
 * FORMAT DATE
 * ================================================================
 */

private fun formatDate(
    timestamp: Long
): String {

    val formatter =
        SimpleDateFormat(
            "dd MMM yyyy, hh:mm a",
            Locale.getDefault()
        )

    return formatter.format(
        Date(timestamp)
    )
}