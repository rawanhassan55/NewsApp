package com.example.news_app.ui.home

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.news_app.R
import com.example.news_app.data.local.DatabaseInstance
import com.example.news_app.data.network.RetrofitInstance
import com.example.news_app.data.repository.NewsRepository
import com.example.news_app.databinding.FragmentHomeBinding
import com.example.news_app.utils.extensions.isNetworkAvailable
import com.example.news_app.viewmodel.news.NewsViewModel
import com.example.news_app.viewmodel.news.NewsViewModelFactory
import com.example.news_app.viewmodel.news.NewsState
import com.example.news_app.ui.helpers.setupRecyclerView
import com.example.news_app.ui.helpers.setupSlider
import com.example.news_app.ui.helpers.setupTabs
import com.example.news_app.utils.extensions.showNetworkError
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.utils.getProfileImageUri
import com.example.news_app.utils.getUsername

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
   private lateinit var newsAdapter: NewsAdapter

    private lateinit var handler: android.os.Handler
    private var sliderRunnable: Runnable? = null

    private val viewModel: NewsViewModel by viewModels {
        val dao = DatabaseInstance.getDatabase(requireContext()).bookmarkDao()
        NewsViewModelFactory(NewsRepository(RetrofitInstance.api, dao))
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvUserName.text = requireContext().getUsername() ?: "News Explorer"

        requireContext().getProfileImageUri()?.let { uriString ->
            Glide.with(this)
                .load(Uri.parse(uriString))
                .circleCrop()
                .placeholder(R.drawable.ic_default_profile)
                .into(binding.ivProfile)
        }

            // Setup category tabs
        setupTabs(binding, viewModel)

        // Setup RecyclerView with adapter and bookmark/share handling
        newsAdapter = setupRecyclerView(
            binding.recyclerViewNews,
            requireContext(),
            viewModel,
            lifecycleScope
        ) { article ->
            val action = HomeFragmentDirections.actionHomeFragment2ToNewDetailsFragment(article)
            findNavController().navigate(action)
        }

        // Setup slider with auto-scroll
        val (h, r) = setupSlider(binding)
        handler = h
        sliderRunnable = r

        // Observe LiveData for news updates
        observeNews()

        // Check network and fetch data
        if (requireContext().isNetworkAvailable()) {
            binding.shimmerLayout.startShimmer()
            viewModel.fetchLatestNews()
            viewModel.loadNews()
        } else {
            binding.shimmerLayout.stopShimmer()
            view.showNetworkError()
        }
    }

    private fun observeNews() {
        viewModel.newsState.observe(viewLifecycleOwner) { state ->
            when(state) {
                is NewsState.Loading -> {
                    binding.shimmerLayout.startShimmer()
                    binding.shimmerLayout.visibility = View.VISIBLE
                }
                is NewsState.Success -> {
                    binding.shimmerLayout.stopShimmer()
                    binding.shimmerLayout.visibility = View.GONE
                    newsAdapter.updateData(state.articles)
                    //Update Slider with first 3 articles
                    val sliderArticles = state.articles.take(3)
                    (binding.newsSlider.adapter as SliderAdapter).updateData(sliderArticles)
                }
                is NewsState.Error -> {
                    binding.shimmerLayout.stopShimmer()
                    binding.shimmerLayout.visibility = View.GONE
                    view?.showSnack(state.message)
                }
            }

        }

    }

    // In onResume, run the slider Runnable only when fragment is visible
    override fun onResume() {
        super.onResume()
        sliderRunnable?.let { handler.postDelayed(it, 3000) }
    }

    // Stop Runnable when fragment is paused to save memory and avoid memory leaks
    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(sliderRunnable!!)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
