package com.example.roomdatabase

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [User::class], version = 1, exportSchema = false)
abstract class Database: RoomDatabase() {
    abstract fun Dao(): Dao
    companion object {
        @Volatile
        private var INSTANCE: com.example.roomdatabase.Database? = null
        fun getDatabase(context: Context): com.example.roomdatabase.Database {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    com.example.roomdatabase.Database::class.java,
                    "my_database"
                ).build()
                INSTANCE = instance
                return instance
            }

        }
    }
}