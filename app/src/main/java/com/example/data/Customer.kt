package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey
    val id: String, // User-defined or auto Customer ID (e.g. CUST-01)
    val name: String,
    val phoneNumber: String,
    val email: String = "",
    val currency: String = "INR", // Default INR
    val createdAt: Long = System.currentTimeMillis()
)
