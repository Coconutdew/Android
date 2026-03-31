package com.example.work1

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomBar(
    navController: NavHostController,
    state: Boolean,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier,
        containerColor = Color.LightGray,
    ) {
        // Шутки
        NavigationBarItem(
            selected = currentRoute == "screen1",
            onClick = {
                navController.navigate("screen1") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = {
                if (currentRoute == "screen1") {
                    Icon(Icons.Filled.Home, contentDescription = "Шутки")
                } else {
                    Icon(Icons.Outlined.Home, contentDescription = "Шутки")
                }
            },
            label = { Text("Шутки") },
            alwaysShowLabel = true,
            colors = NavigationBarItemDefaults.colors(
                selectedTextColor = Color.Black,
                unselectedTextColor = Color.Gray,
                selectedIconColor = Color.Black,
                unselectedIconColor = Color.Gray,
                indicatorColor = Color.White
            )
        )

        // Избранное
        NavigationBarItem(
            selected = currentRoute == "favorites_screen",
            onClick = {
                navController.navigate("favorites_screen") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = {
                if (currentRoute == "favorites_screen") {
                    Icon(Icons.Filled.Favorite, contentDescription = "Избранное")
                } else {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Избранное")
                }
            },
            label = { Text("Избранное") },
            alwaysShowLabel = true,
            colors = NavigationBarItemDefaults.colors(
                selectedTextColor = Color.Black,
                unselectedTextColor = Color.Gray,
                selectedIconColor = Color.Black,
                unselectedIconColor = Color.Gray,
                indicatorColor = Color.White
            )
        )

        // Добавить
        NavigationBarItem(
            selected = currentRoute == "screen2",
            onClick = {
                navController.navigate("screen2") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = {
                if (currentRoute == "screen2") {
                    Icon(Icons.Filled.Home, contentDescription = "Добавить")
                } else {
                    Icon(Icons.Outlined.Home, contentDescription = "Добавить")
                }
            },
            label = { Text("Добавить") },
            alwaysShowLabel = true,
            colors = NavigationBarItemDefaults.colors(
                selectedTextColor = Color.Black,
                unselectedTextColor = Color.Gray,
                selectedIconColor = Color.Black,
                unselectedIconColor = Color.Gray,
                indicatorColor = Color.White
            )
        )

        // Профиль
        NavigationBarItem(
            selected = currentRoute == "screen3",
            onClick = {
                navController.navigate("screen3") {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
            icon = {
                if (currentRoute == "screen3") {
                    Icon(Icons.Filled.Person, contentDescription = "Профиль")
                } else {
                    Icon(Icons.Outlined.PersonOutline, contentDescription = "Профиль")
                }
            },
            label = { Text("Профиль") },
            alwaysShowLabel = true,
            colors = NavigationBarItemDefaults.colors(
                selectedTextColor = Color.Black,
                unselectedTextColor = Color.Gray,
                selectedIconColor = Color.Black,
                unselectedIconColor = Color.Gray,
                indicatorColor = Color.White
            )
        )
    }
}