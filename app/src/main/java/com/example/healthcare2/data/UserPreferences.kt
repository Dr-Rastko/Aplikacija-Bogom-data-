package com.example.healthcare2.data

import android.content.Context
import com.example.healthcare2.model.UserProfile
import com.google.gson.Gson

class UserPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("hc_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUser(user: UserProfile) {
        prefs.edit().putString("user_profile", gson.toJson(user)).apply()
    }

    fun getUser(): UserProfile? {
        val json = prefs.getString("user_profile", null)
        return if (json != null) {
            gson.fromJson(json, UserProfile::class.java)
        } else {
            null
        }
    }
    
    fun getTakenMeds(): Set<String> {
        checkDateReset()
        return prefs.getStringSet("taken_today", emptySet()) ?: emptySet()
    }
    
    fun markMedTaken(id: String) {
        checkDateReset()
        val taken = getTakenMeds().toMutableSet()
        taken.add(id)
        prefs.edit().putStringSet("taken_today", taken).apply()
    }
    
    private fun checkDateReset() {
        val today = java.time.LocalDate.now().toString()
        val lastReset = prefs.getString("last_reset_date", "")
        if (lastReset != today) {
            prefs.edit()
                .putString("last_reset_date", today)
                .putStringSet("taken_today", emptySet())
                .apply()
        }
    }

    fun clearUser() {
        prefs.edit().clear().apply()
    }
}
