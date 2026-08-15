package com.example.smartgeolandmarks.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun BottomNavigationBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    NavigationBar {

        NavigationBarItem(
            selected = selectedIndex == 0,
            onClick = {
                onItemSelected(0)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = "Map"
                )
            },
            label = {
                Text("Map")
            }
        )

        NavigationBarItem(
            selected = selectedIndex == 1,
            onClick = {
                onItemSelected(1)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.List,
                    contentDescription = "Landmarks"
                )
            },
            label = {
                Text("Landmarks")
            }
        )

        NavigationBarItem(
            selected = selectedIndex == 2,
            onClick = {
                onItemSelected(2)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Activity"
                )
            },
            label = {
                Text("Activity")
            }
        )

        NavigationBarItem(
            selected = selectedIndex == 3,
            onClick = {
                onItemSelected(3)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add / View"
                )
            },
            label = {
                Text("Add / View")
            }
        )
    }
}