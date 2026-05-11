package com.sb.quickmart

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addresses")
data class AddressEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,              // Home, Work, Office
    val addressLine1: String,       // Flat/House + Area
    val addressLine2: String,       // City, Landmark, Pincode

    val fullName: String = "",
    val phoneNumber: String = "",

    val latitude: Double = 0.0,
    val longitude: Double = 0.0,

    val isDefault: Boolean = false,

    val createdAt: Long = System.currentTimeMillis()
)