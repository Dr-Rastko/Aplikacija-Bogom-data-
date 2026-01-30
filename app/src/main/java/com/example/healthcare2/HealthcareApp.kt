package com.example.healthcare2

import android.app.Application
import com.example.healthcare2.data.AppDatabase
import com.example.healthcare2.data.UserPreferences

class HealthcareApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val userPreferences by lazy { UserPreferences(this) }
}
