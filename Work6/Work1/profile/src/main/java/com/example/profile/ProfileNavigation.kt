package com.example.profile

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val PROFILE_ROUTE = "profile_screen"
const val EDIT_PROFILE_ROUTE = "edit_profile_screen"

fun NavGraphBuilder.profileScreen(
    activityProvider: ProfileActivityProvider,
    onNavigateToEditProfile: () -> Unit
) {
    composable(PROFILE_ROUTE) { backStackEntry ->
        val navController = backStackEntry.navController
        ProfileScreen(
            navController = navController,
            onEditClick = onNavigateToEditProfile
        )
    }
}

fun NavGraphBuilder.editProfileScreen(
    activityProvider: ProfileActivityProvider,
    onProfileSaved: () -> Unit
) {
    composable(EDIT_PROFILE_ROUTE) { backStackEntry ->
        val navController = backStackEntry.navController
        EditProfileScreen(
            navController = navController,
            activityProvider = activityProvider,
            onProfileSaved = onProfileSaved
        )
    }
}

fun NavController.navigateToProfile() {
    navigate(PROFILE_ROUTE)
}

fun NavController.navigateToEditProfile() {
    navigate(EDIT_PROFILE_ROUTE)
}