package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val customerId: String, // Links to Customer.id
    val title: String,
    val content: String,
    val tags: String, // Comma separated tags (e.g. "payment,pending,visit")
    val amount: Double? = null, // Optional financial/amount representation in default INR
    val timestamp: Long = System.currentTimeMillis() // Auto set
)
