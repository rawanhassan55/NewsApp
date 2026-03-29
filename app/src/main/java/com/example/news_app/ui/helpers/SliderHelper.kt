package com.example.news_app.ui.helpers

import android.os.Handler
import android.os.Looper
import com.example.news_app.databinding.FragmentHomeBinding
import com.example.news_app.ui.home.SliderAdapter
import com.example.news_app.utils.extensions.openUrl

// Setup news slider and auto-scroll using Handler & Runnable
fun setupSlider(binding: FragmentHomeBinding): Pair<Handler, Runnable> {
    val sliderAdapter = SliderAdapter(emptyList()) { binding.root.context.openUrl(it.url) }
    binding.newsSlider.adapter = sliderAdapter
    binding.indicator.setViewPager(binding.newsSlider)

    // This handler runs code on the UI thread
    val handler = Handler(Looper.getMainLooper())

    // Runnable executes code repeatedly every 3 seconds
    val runnable = object : Runnable {
        ////This function updates the current slider item to the next one
        override fun run() {
            val count = sliderAdapter.itemCount
            if (count > 0) {
                // Move to the next item, loop back to first after last
                binding.newsSlider.currentItem = (binding.newsSlider.currentItem + 1) % count
            }
            handler.postDelayed(this, 3000)
        }
    }

    return Pair(handler, runnable)
}
