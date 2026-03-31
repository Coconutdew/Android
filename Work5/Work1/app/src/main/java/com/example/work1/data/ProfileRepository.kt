package com.example.work1.data

import android.content.Context
import com.google.gson.Gson

class ProfileRepository(private val context: Context) {
    private val sharedPreferences = context.getSharedPreferences("profile_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val PROFILE_KEY = "profile_data"

    fun saveProfile(profile: Profile) {
        val profileJson = gson.toJson(profile)
        sharedPreferences.edit().putString(PROFILE_KEY, profileJson).apply()
    }

    fun getProfile(): Profile {
        val profileJson = sharedPreferences.getString(PROFILE_KEY, null)
        return if (profileJson != null) {
            gson.fromJson(profileJson, Profile::class.java)
        } else {
            Profile()
        }
    }
}