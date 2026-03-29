package com.example.news_app.ui.search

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
import com.example.news_app.data.network.RetrofitInstance
import com.example.news_app.data.repository.NewsRepository
import com.example.news_app.databinding.FragmentSearchBinding
import com.example.news_app.ui.home.NewsAdapter
import com.example.news_app.viewmodel.news.NewsState
import com.example.news_app.viewmodel.news.NewsViewModel
import com.example.news_app.viewmodel.news.NewsViewModelFactory
import com.example.news_app.ui.helpers.setupRecyclerView
import com.example.news_app.ui.helpers.setupSearchBar
import com.example.news_app.utils.extensions.showSnack

class SearchFragment : Fragment() {

    private lateinit var binding: FragmentSearchBinding
    private lateinit var viewModel: NewsViewModel
    private lateinit var newsAdapter: NewsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchBinding.inflate(inflater, container, false)

        val dao = DatabaseInstance.getDatabase(requireContext()).bookmarkDao()
        val repository = NewsRepository(RetrofitInstance.api, dao)
        viewModel = ViewModelProvider(this, NewsViewModelFactory(repository))[NewsViewModel::class.java]

        //  Return the adapter and assign it to fragment property
        newsAdapter = setupRecyclerView(binding.rvSearchResults, requireContext(), viewModel, lifecycleScope){ article ->
            val action = SearchFragmentDirections.actionSearchFragment2ToNewDetailsFragment(article)
            findNavController().navigate(action)
        }

        setupSearchBar(binding, viewModel, newsAdapter)
        observeNewsState()

        return binding.root
    }


    private fun observeNewsState() {
        viewModel.newsState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is NewsState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.rvSearchResults.isVisible = false
                }
                is NewsState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.rvSearchResults.isVisible = true
                    newsAdapter.updateData(state.articles)
                }
                is NewsState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.rvSearchResults.isVisible = false
                    view?.showSnack(state.message)
                }
            }
        }
    }
}
