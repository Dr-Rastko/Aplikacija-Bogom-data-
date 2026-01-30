package com.example.healthcare2.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val relation: String,
    val isEmergency: Boolean
)
