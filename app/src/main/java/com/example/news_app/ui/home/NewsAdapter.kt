package com.example.news_app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.news_app.R
import com.example.news_app.data.model.Article
import com.example.news_app.databinding.NewsListItemBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class NewsAdapter(
    private var articles: List<Article>,
    private val onItemClick: (Article) -> Unit,
    private val onShareClick: (Article) -> Unit,
    // Handle bookmark click (add/remove)
    private val onBookmarkClick: (Article, Boolean) -> Unit,
    //Check if article exists in DB
    private val isBookmarked: suspend (String) -> Boolean
) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    inner class NewsViewHolder(val binding: NewsListItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val binding = NewsListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NewsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val article = articles[position]

        holder.binding.apply {
            tvTitle.text = article.title ?: ""
            Glide.with(root.context)
                .load(article.urlToImage)
                .placeholder(R.drawable.placeholder_img)
                .error(R.drawable.ic_news_logo)
                .into(imgLogo)

            tvTime.text = getTimeAgo(article.publishedAt)

          //Check if article is bookmarked from Room (Coroutine needed because suspend function)
            CoroutineScope(Dispatchers.Main).launch {
                val saved = article.url?.let { isBookmarked(it) } ?: false
                imgBookmark.setImageResource(
                    if (saved) R.drawable.ic_bookmark else R.drawable.ic_bookmark_border
                )
                imgBookmark.tag = if (saved) "filled" else "border"
            }

            // Handle bookmark icon click
            imgBookmark.setOnClickListener {
                val isCurrentlyBookmarked = imgBookmark.tag == "filled"

                // Update icon immediately
                if (isCurrentlyBookmarked) {
                    imgBookmark.setImageResource(R.drawable.ic_bookmark_border)
                    imgBookmark.tag = "border"
                } else {
                    imgBookmark.setImageResource(R.drawable.ic_bookmark)
                    imgBookmark.tag = "filled"
                }

                // Send result to ViewModel to save/remove bookmark
                onBookmarkClick(article, !isCurrentlyBookmarked)
            }

            imgShare.setOnClickListener { onShareClick(article) }
            root.setOnClickListener { onItemClick(article) }
        }
    }

    override fun getItemCount() = articles.size

    fun updateData(newArticles: List<Article>) {
        articles = newArticles
        notifyDataSetChanged()
    }

    private fun getTimeAgo(publishedAt: String?): String {
        if (publishedAt.isNullOrEmpty()) return ""
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            val time = sdf.parse(publishedAt)?.time ?: return ""
            val now = System.currentTimeMillis()
            val diff = now - time

            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            val days = TimeUnit.MILLISECONDS.toDays(diff)

            when {
                minutes < 60 -> "$minutes minutes ago"
                hours < 24 -> "$hours hours ago"
                else -> "$days days ago"
            }
        } catch (e: Exception) {
            ""
        }
    }
}

