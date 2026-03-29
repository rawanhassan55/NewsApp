package com.example.news_app.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.news_app.R
import com.example.news_app.data.model.Article
import com.example.news_app.databinding.ItemSliderBinding

class SliderAdapter(
    private var articles: List<Article>,
    private val onItemClick: (Article) -> Unit
) : RecyclerView.Adapter<SliderAdapter.SliderViewHolder>() {

    inner class SliderViewHolder(val binding: ItemSliderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val binding = ItemSliderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SliderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        val article = articles[position]
        val context = holder.binding.root.context

        holder.binding.apply {
            Glide.with(context)
                .load(article.urlToImage)
                .apply(
                    RequestOptions()
                        .placeholder(R.drawable.placeholder_img)
                        .error(R.drawable.ic_news_logo)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                )
                .into(logoImg)

            tvTitle.text = article.title ?: article.description ?: "No description"


            root.setOnClickListener {
                onItemClick(article)
            }
        }
    }

    override fun getItemCount(): Int = articles.size

    fun updateData(newArticles: List<Article>) {
        articles = newArticles
        notifyDataSetChanged()
    }
}
