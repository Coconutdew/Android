package com.example.work1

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
    // Список экранов для отображения в BottomBar
    val screens = listOf(
        BottomNavigationItems.Screen1,
        BottomNavigationItems.Screen2,
        BottomNavigationItems.Screen3
    )

    // Получаем текущий экран из стека навигации
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier,
        containerColor = Color.LightGray,
    ) {
        screens.forEach { screen ->
            // Определяем, выбран ли текущий элемент
            val isSelected = currentRoute == screen.route

            NavigationBarItem(
                // Текст метки (с защитой от null)
                label = { Text(text = screen.title ?: "") },
                // Иконка (с защитой от null)
                icon = { screen.icon?.let { Icon(imageVector = it, contentDescription = screen.title) } },
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.route) {
                        // Очищаем стек до стартового destination, сохраняя состояние
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        // Запускаем экран как единственный сверху (без дублей)
                        launchSingleTop = true
                        // Восстанавливаем состояние экрана при повторном открытии
                        restoreState = true
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    unselectedTextColor = Color.Gray,
                    selectedTextColor = Color.Black,
                    selectedIconColor = Color.Black,
                    unselectedIconColor = Color.Black,
                    indicatorColor = Color.White
                )
            )
        }
    }
}