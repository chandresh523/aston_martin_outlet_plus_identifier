package com.example.astonmartinoutlet

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

// --- 1. THE DAO (COMMANDS) ---
@Dao
interface AppDao {

    // --- WISHLIST COMMANDS ---
    @Insert
    suspend fun insertWishlist(item: WishlistItem)

    @Delete
    suspend fun deleteWishlist(item: WishlistItem)

    @Query("SELECT * FROM wishlist_table")
    suspend fun getAllWishlist(): List<WishlistItem>

    @Query("SELECT * FROM wishlist_table WHERE userEmail = :email")
    suspend fun getWishlistForUser(email: String): List<WishlistItem>

    // --- USER COMMANDS (THE FIX IS HERE) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun registerUser(user: User)

    // Note: Assuming your User entity table is named "User" (the default).
    // If you explicitly named it "user_table" in User.kt, change "User" to "user_table" here.
    @Query("SELECT * FROM user_table WHERE email = :email LIMIT 1")
    suspend fun getUser(email: String): User?
}

// --- 2. THE DATABASE CONNECTION ---
@Database(entities = [WishlistItem::class, User::class], version = 4)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "aston_martin_db"
                )
                    .fallbackToDestructiveMigration() // Wipes database if you change tables
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}