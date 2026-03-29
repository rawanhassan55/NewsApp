package com.example.news_app.ui.helpers

import android.text.Editable
import android.text.TextWatcher
import android.os.Handler
import android.os.Looper
import com.example.news_app.databinding.FragmentSearchBinding
import com.example.news_app.ui.home.NewsAdapter
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.viewmodel.news.NewsViewModel

fun setupSearchBar(
    binding: FragmentSearchBinding,
    viewModel: NewsViewModel,
    newsAdapter: NewsAdapter
) {
    val handler = Handler(Looper.getMainLooper())
    var searchRunnable: Runnable? = null

    binding.etSearch.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            val query = s.toString().trim()
            searchRunnable?.let { handler.removeCallbacks(it) }
            searchRunnable = Runnable {
                if (query.isNotEmpty()) {
                    viewModel.loadNews(query)
                } else {
                    newsAdapter.updateData(emptyList())
                }
            }
            handler.postDelayed(searchRunnable!!, 500)
        }
    })

    binding.btnSearch.setOnClickListener {
        val query = binding.etSearch.text.toString().trim()
        if (query.isNotEmpty()) {
            viewModel.loadNews(query)
        } else {
            binding.root.showSnack("Please enter a keyword")

        }
    }
}
