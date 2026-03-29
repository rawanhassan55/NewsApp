package com.example.news_app.viewmodel.news

import androidx.lifecycle.*
import com.example.news_app.data.local.BookmarkEntity
import com.example.news_app.data.model.Article
import com.example.news_app.data.repository.NewsRepository
import kotlinx.coroutines.launch
import java.io.IOException

class NewsViewModel(private val repository: NewsRepository) : ViewModel() {

    // all news from API
    private val _newsState = MutableLiveData<NewsState>()
    val newsState: LiveData<NewsState> = _newsState

    fun loadNews(query: String = "news") {
        viewModelScope.launch {
            _newsState.value = NewsState.Loading
            try {
                val articles = repository.getAllNews(query)
                _newsState.value = NewsState.Success(articles)
            } catch (e: IOException) {
                _newsState.value = NewsState.Error("Network error. Check your internet connection.")
            } catch (e: Exception) {
                _newsState.value = NewsState.Error(e.message ?: "Unknown error")
            }
        }
    }

    // by category
    fun fetchCategoryNews(category: String) {
        viewModelScope.launch {
            _newsState.value = NewsState.Loading
            try {
                val articles = repository.getTopHeadlines(category)
                _newsState.value = NewsState.Success(articles)
            } catch (e: IOException) {
                _newsState.value = NewsState.Error("Network error. Check your internet connection.")
            } catch (e: Exception) {
                _newsState.value = NewsState.Error(e.message ?: "Unknown error")
            }
        }
    }

    // for slider
    private val _sliderNews = MutableLiveData<List<Article>>()

    fun fetchLatestNews() {
        viewModelScope.launch {
            try {
                val latest = repository.getLatestNews()
                _sliderNews.value = latest
            } catch (_: Exception) {
                _sliderNews.value = emptyList()
            }
        }
    }

    // Bookmarks (Offline Mode)
    private val _bookmarksLive = MutableLiveData<List<BookmarkEntity>>()
    val bookmarksLive: LiveData<List<BookmarkEntity>> = _bookmarksLive

    /*
    * `repository.getAllBookmarks()` returns **Flow<List<BookmarkEntity>>** → a data stream that updates whenever the database changes.
    * `collect { list -> ... }` → receives each update from the Flow, `list` is the current list of bookmarks.
    * `_bookmarksLive.postValue(list)` → updates the LiveData from a background thread so the UI updates automatically.
    */

    init {
        // Observe any changes in Bookmarks from Room
        viewModelScope.launch {
            repository.getAllBookmarks().collect { bookmarks ->
                _bookmarksLive.value = bookmarks
            }
        }
    }

    /*
     * We use init to start observing bookmarks as soon as the ViewModel is created.
    * Inside it, we launch a Coroutine that listens to the Flow from "repository.getAllBookmarks()".
    * Any change in Room emits a new list → collect receives it → update "_bookmarksLive.value" → UI updates automatically.
    */


    // Add a Bookmark and update the list after adding
    fun addBookmark(article: BookmarkEntity) {
        viewModelScope.launch {
            repository.addBookmark(article)
        }
    }

    // Delete a Bookmark and update the list after deletion
    fun deleteBookmark(article: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmark(article)
        }
    }

    //Check if the article is bookmarked
    suspend fun isBookmarked(url: String): Boolean {
        return repository.isBookmarked(url)
    }
}
