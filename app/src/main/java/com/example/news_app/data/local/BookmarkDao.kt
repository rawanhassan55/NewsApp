package com.example.news_app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    //Add a news article to bookmarks
    @Insert
    suspend fun insertBookmark(article: BookmarkEntity)

    //Delete a bookmarked article by its URL
    @Query("DELETE FROM bookmarks WHERE url = :url")
    suspend fun deleteBookmarkByUrl(url: String)

    //Get all bookmarked articles (auto updates when data changes)
    @Query("SELECT * FROM bookmarks ORDER BY id DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()

    //Check if an article is already bookmarked
    @Query("SELECT * FROM bookmarks WHERE url = :url LIMIT 1")
    suspend fun isBookmarked(url: String): BookmarkEntity?
    /*
    This means: search in the "bookmarks" table for a row that has the same URL as the one given.
    LIMIT 1 means we only need one result.
    It returns a BookmarkEntity? (can be null if the article is not bookmarked).
    */
}
