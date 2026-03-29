package com.example.news_app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [BookmarkEntity::class],
    version = 1,
    exportSchema = false
)
abstract class BookmarkDatabase : RoomDatabase() {

    // will deal with dao
    abstract fun bookmarkDao(): BookmarkDao
}
