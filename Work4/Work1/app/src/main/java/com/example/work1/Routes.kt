package com.example.work1

sealed class Routes(val route: String) {
    object Welcome : Routes("welcome")
    object Screen1 : Routes("screen1")
    object Screen2 : Routes("screen2")
    object Screen3 : Routes("screen3")
    object Filter : Routes("filter_screen")
    object Favorites : Routes("favorites_screen")
    object EditProfile : Routes("editProfile")
    object JokeDetail : Routes("joke_detail/{jokeIndex}") {
        fun createRoute(jokeIndex: Int) = "joke_detail/$jokeIndex"
    }
}