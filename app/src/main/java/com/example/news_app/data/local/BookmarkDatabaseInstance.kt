package com.example.news_app.data.local

import android.content.Context
import androidx.room.Room

object DatabaseInstance {

    @Volatile
    private var INSTANCE: BookmarkDatabase? = null

    fun getDatabase(context: Context): BookmarkDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                BookmarkDatabase::class.java,
                "bookmark_database"
            )
                .fallbackToDestructiveMigration()
                .build()

            //I can replace those 2 linens with .also { INSTANCE = it }
            INSTANCE = instance
            instance
        }
    }
}
