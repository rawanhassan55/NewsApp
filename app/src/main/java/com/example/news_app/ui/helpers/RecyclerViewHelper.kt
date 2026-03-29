package com.example.news_app.ui.helpers

import android.content.Context
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.news_app.ui.home.NewsAdapter
import com.example.news_app.data.local.BookmarkEntity
import com.example.news_app.data.model.Article
import com.example.news_app.viewmodel.news.NewsViewModel
import kotlinx.coroutines.launch
import com.example.news_app.utils.extensions.shareArticle
import com.example.news_app.utils.extensions.showSnack

fun setupRecyclerView(
    recyclerView: RecyclerView,
    context: Context,
    viewModel: NewsViewModel,
    lifecycleScope: LifecycleCoroutineScope,
    onItemClick: (Article) -> Unit,
): NewsAdapter {   //  return adapter
    val newsAdapter = NewsAdapter(
        emptyList(),
        onItemClick = onItemClick,
        onShareClick = { context.shareArticle(it.url) },
        onBookmarkClick = { article, isAdding ->
            lifecycleScope.launch {
                val entity = BookmarkEntity(
                    title = article.title ?: "",
                    description = article.description ?: "",
                    url = article.url ?: "",
                    urlToImage = article.urlToImage,
                    publishedAt = article.publishedAt
                )
                if (isAdding) {
                    viewModel.addBookmark(entity)
                  recyclerView.showSnack("Added to bookmarks")
                } else {
                    viewModel.deleteBookmark(entity)
                  recyclerView.showSnack("Removed from bookmarks")
                }
            }
        },
        isBookmarked = { url -> viewModel.isBookmarked(url) }
    )

    recyclerView.apply {
        layoutManager = LinearLayoutManager(context)
        adapter = newsAdapter
    }

    return newsAdapter
}
