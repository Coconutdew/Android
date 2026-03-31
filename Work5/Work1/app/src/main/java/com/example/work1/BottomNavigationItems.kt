package com.example.work1

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavigationItems(
    val route: String,
    val title: String? = null,
    val icon: ImageVector? = null,
    val selectedIcon: ImageVector? = null
) {
    object Screen1 : BottomNavigationItems(
        route = "screen1",
        title = "Шутки",
        icon = Icons.Outlined.Message,
        selectedIcon = Icons.Filled.Message
    )

    object Favorites : BottomNavigationItems(
        route = "favorites_screen",
        title = "Избранное",
        icon = Icons.Outlined.FavoriteBorder,
        selectedIcon = Icons.Filled.Favorite
    )

    object Screen2 : BottomNavigationItems(
        route = "screen2",
        title = "Добавить",
        icon = Icons.Outlined.Add,
        selectedIcon = Icons.Filled.Add
    )

    object Screen3 : BottomNavigationItems(
        route = "screen3",
        title = "Профиль",
        icon = Icons.Outlined.AccountCircle,
        selectedIcon = Icons.Filled.AccountCircle
    )
}