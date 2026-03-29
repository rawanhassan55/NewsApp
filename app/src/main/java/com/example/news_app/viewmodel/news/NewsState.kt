package com.example.news_app.viewmodel.news

import com.example.news_app.data.model.Article

sealed class NewsState {
    data object Loading : NewsState()
    data class Success(val articles: List<Article>) : NewsState()
    data class Error(val message: String) : NewsState()
}