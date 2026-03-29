package com.example.news_app.ui.helpers

import com.example.news_app.databinding.FragmentHomeBinding
import com.example.news_app.utils.Constants.CATEGORY_ALL
import com.example.news_app.viewmodel.news.NewsViewModel
import com.google.android.material.tabs.TabLayout
import com.example.news_app.utils.extensions.isNetworkAvailable
import com.example.news_app.utils.extensions.showNetworkError

// Setup the category tabs and handle tab selection
fun setupTabs(binding: FragmentHomeBinding, viewModel: NewsViewModel) {
    var lastClickTime = 0L

    val categories = listOf(
        binding.root.context.getString(com.example.news_app.R.string.category_all),
        binding.root.context.getString(com.example.news_app.R.string.category_business),
        binding.root.context.getString(com.example.news_app.R.string.category_entertainment),
        binding.root.context.getString(com.example.news_app.R.string.category_general),
        binding.root.context.getString(com.example.news_app.R.string.category_health),
        binding.root.context.getString(com.example.news_app.R.string.category_science),
        binding.root.context.getString(com.example.news_app.R.string.category_sports),
        binding.root.context.getString(com.example.news_app.R.string.category_technology)
    )

    // Add tabs
    categories.forEach {
        binding.tabLayoutCategories.addTab(binding.tabLayoutCategories.newTab().setText(it))
    }

    // Handle tab selection
    binding.tabLayoutCategories.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
        override fun onTabSelected(tab: TabLayout.Tab) {
            val now = System.currentTimeMillis()
            if (now - lastClickTime < 1000) return // Debounce: ignore clicks within 1 second
            lastClickTime = now

            val category = tab.text.toString()
            if (binding.root.context.isNetworkAvailable()) {
                if (category == CATEGORY_ALL) viewModel.loadNews()
                else viewModel.fetchCategoryNews(category.lowercase())
            } else binding.root.showNetworkError()
        }

        override fun onTabUnselected(tab: TabLayout.Tab) {}
        override fun onTabReselected(tab: TabLayout.Tab) {}
    })

    // Select first tab by default
    binding.tabLayoutCategories.getTabAt(0)?.select()
}
