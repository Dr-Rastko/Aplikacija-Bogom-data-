package com.example.healthcare2.model

data class UserProfile(
    val name: String,
    val image: String?, // Helper to store URI string
    val age: String,
    val emergencyPhone: String
)
