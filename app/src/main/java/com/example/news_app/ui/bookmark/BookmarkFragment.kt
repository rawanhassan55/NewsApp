package com.example.news_app.ui.bookmark

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.news_app.data.local.DatabaseInstance
import com.example.news_app.data.model.Article
import com.example.news_app.data.network.RetrofitInstance
import com.example.news_app.data.repository.NewsRepository
import com.example.news_app.databinding.FragmentBookmarkBinding
import com.example.news_app.ui.home.NewsAdapter
import com.example.news_app.viewmodel.news.NewsViewModel
import com.example.news_app.viewmodel.news.NewsViewModelFactory
import com.example.news_app.ui.helpers.setupRecyclerView


class BookmarkFragment : Fragment() {

    private lateinit var binding: FragmentBookmarkBinding
    private lateinit var viewModel: NewsViewModel
    private lateinit var newsAdapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBookmarkBinding.inflate(inflater, container, false)

        val dao = DatabaseInstance.getDatabase(requireContext()).bookmarkDao()
        val repository = NewsRepository(RetrofitInstance.api, dao)
        viewModel = ViewModelProvider(this, NewsViewModelFactory(repository))[NewsViewModel::class.java]

        newsAdapter = setupRecyclerView(binding.recyclerViewBookmarks, requireContext(), viewModel, lifecycleScope){ article ->
            val action = BookmarkFragmentDirections.actionBookmarkFragmentToNewDetailsFragment(article)
            findNavController().navigate(action)
        }

        observeBookmarks()

        return binding.root
    }

    private fun observeBookmarks() {
        viewModel.bookmarksLive.observe(viewLifecycleOwner) { bookmarks ->
            binding.progressBarBookmarks.isVisible = false
            if (bookmarks.isEmpty()) {
                binding.recyclerViewBookmarks.isVisible = false
                binding.tvEmpty.isVisible = true
            } else {
                binding.recyclerViewBookmarks.isVisible = true
                binding.tvEmpty.isVisible = false

                //transform from BookmarkEntity to Article for adapter use it
                val articles = bookmarks.map {
                    Article(
                        title = it.title,
                        description = it.description,
                        url = it.url,
                        urlToImage = it.urlToImage,
                        publishedAt = it.publishedAt
                    )
                }
                newsAdapter.updateData(articles)
            }
        }
    }
}
