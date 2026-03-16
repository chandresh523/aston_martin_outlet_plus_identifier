package com.example.astonmartinoutlet

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist_table")
data class WishlistItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val modelName: String,
    val price: String,
    val userEmail: String, // EXACT SPELLING HERE
    val configuration: String
)