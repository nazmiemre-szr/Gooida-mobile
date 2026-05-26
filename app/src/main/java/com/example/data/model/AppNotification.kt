package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val body: String,
    val type: String, // "location", "system", "chat", "ad"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
