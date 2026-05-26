package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "listings")
data class Listing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // "hotel", "car", "house", "job", "service", "item"
    val title: String,
    val description: String,
    val price: Double,
    val currency: String = "$",
    val location: String,
    val contactPhone: String,
    val contactEmail: String,
    val rating: Float = 4.5f,
    val isPremium: Boolean = false,
    val isApproved: Boolean = false,
    val postedBy: String = "User",
    val timestamp: Long = System.currentTimeMillis(),
    val imageAssetIndex: Int = 0,
    val attributes: String = "" // key-value or list details
)
