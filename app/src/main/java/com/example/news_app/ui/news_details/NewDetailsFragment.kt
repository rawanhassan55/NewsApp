package com.example.news_app.ui.news_details

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.view.*
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.news_app.R
import com.example.news_app.data.local.BookmarkEntity
import com.example.news_app.data.local.DatabaseInstance
import com.example.news_app.data.model.Article
import com.example.news_app.data.network.RetrofitInstance
import com.example.news_app.data.repository.NewsRepository
import com.example.news_app.databinding.FragmentNewDetailsBinding
import com.example.news_app.utils.extensions.shareArticle
import com.example.news_app.viewmodel.news.NewsViewModel
import com.example.news_app.viewmodel.news.NewsViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class NewDetailsFragment : Fragment() {

    private var _binding: FragmentNewDetailsBinding? = null
    private val binding get() = _binding!!

    private val args: NewDetailsFragmentArgs by navArgs()

    private val viewModel: NewsViewModel by viewModels {
        NewsViewModelFactory(
            NewsRepository(
                RetrofitInstance.api,
                DatabaseInstance.getDatabase(requireContext()).bookmarkDao()
            )
        )
    }

    private var isBookmarked = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val article = args.article

        // show data
        binding.apply {
            tvTitle.text = article.title
            tvDescription.text = article.description ?: "No description available"
            tvDate.text = formatDate(article.publishedAt)

            Glide.with(requireContext())
                .load(article.urlToImage)
                .placeholder(R.drawable.slider_image_bg)
                .error(R.drawable.slider_image_bg)
                .into(headerImage)

            toolbar.setNavigationOnClickListener {
                requireActivity().onBackPressedDispatcher.onBackPressed()
            }
        }
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)


        // fav state
        lifecycleScope.launch {
            article.url?.let { url ->
                isBookmarked = viewModel.isBookmarked(url)
                // update icon
                requireActivity().invalidateOptionsMenu()
            }
        }


        //  Toolbar Menu
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {

            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.news_details_menu, menu)
                val bookmarkItem = menu.findItem(R.id.ic_bookmark)
                updateBookmarkIcon(bookmarkItem)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.ic_share -> {
                        requireContext().shareArticle(article.url)
                        true
                    }
                    R.id.ic_bookmark -> {
                        toggleBookmark(article, menuItem)
                        true
                    }
                    else -> false
                }
            }

        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    // data
    private fun formatDate(originalDate: String?): String {
        if (originalDate.isNullOrEmpty()) return ""
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(originalDate)
            val formatter = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
            formatter.format(date ?: Date())
        } catch (e: Exception) {
            originalDate
        }
    }

    private fun updateBookmarkIcon(item: MenuItem) {
        if (isBookmarked) {
            item.setIcon(R.drawable.ic_bookmark)
        } else {
            item.setIcon(R.drawable.ic_bookmark_border)
        }
    }

    private fun toggleBookmark(article: Article, item: MenuItem) {
        val entity = BookmarkEntity(
            title = article.title ?: "",
            description = article.description ?: "",
            url = article.url ?: "",
            urlToImage = article.urlToImage,
            publishedAt = article.publishedAt
        )

        if (isBookmarked) {
            viewModel.deleteBookmark(entity)
            item.setIcon(R.drawable.ic_bookmark_border)
        } else {
            viewModel.addBookmark(entity)
            item.setIcon(R.drawable.ic_bookmark)
        }

        isBookmarked = !isBookmarked
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
