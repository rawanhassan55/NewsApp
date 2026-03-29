package com.example.news_app.data.repository

import com.example.news_app.data.local.BookmarkDao
import com.example.news_app.data.local.BookmarkEntity
import com.example.news_app.data.model.Article
import com.example.news_app.data.network.NewsApiService
import com.example.news_app.utils.Constants

import kotlinx.coroutines.flow.Flow
import java.io.IOException

class NewsRepository(
    private val api: NewsApiService,
    private val dao: BookmarkDao
) {

    // get all news
    suspend fun getAllNews(query: String): List<Article> {
        return try {
            val response = api.getAllNews(query, Constants.API_KEY)
            if (response.isSuccessful) {
                response.body()?.articles ?: emptyList()
            } else {
                throw IOException("Server error: ${response.code()} ${response.message()}")
            }
        } catch (e: IOException) {
            throw IOException("Network error. Check your internet connection.")
        } catch (e: Exception) {
            throw Exception(e.message ?: "Unknown error")
        }
    }


    suspend fun getTopHeadlines(category: String): List<Article> {
        return try {
            val response = api.getTopHeadlines("us", category, Constants.API_KEY)
            if (response.isSuccessful) {
                response.body()?.articles ?: emptyList()
            } else {
                throw IOException("Server error: ${response.code()} ${response.message()}")
            }
        } catch (e: IOException) {
            throw IOException("Network error. Check your internet connection.")
        }
    }

    suspend fun getLatestNews(): List<Article> {
        return try {
            val response = api.getTopHeadlines("us", "general", Constants.API_KEY)
            if (response.isSuccessful) {
                response.body()?.articles?.take(3) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    //Bookmarks
    suspend fun addBookmark(article: BookmarkEntity) {
        dao.insertBookmark(article)
    }

    suspend fun deleteBookmark(article: BookmarkEntity) {
        article.url?.let { dao.deleteBookmarkByUrl(it) }
    }



    fun getAllBookmarks(): Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
    /*
    This restores all the news saved as favorites :
It restores them in a flow format, meaning the ViewModel can "monitor" them, and if any changes occur
 (like adding or deleting content), the UI updates automatically.
     */

    suspend fun isBookmarked(url: String): Boolean = dao.isBookmarked(url) != null
}
