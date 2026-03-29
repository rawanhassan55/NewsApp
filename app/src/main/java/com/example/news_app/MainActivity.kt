package com.example.news_app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.news_app.databinding.ActivityMainBinding


class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //  NavHostFragment
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment_container) as NavHostFragment
        navController = navHostFragment.navController


        // show or hide bottom navigation depend on fragment
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.splashFragment,
                R.id.loginFragment,
                R.id.signUpFragment,
                R.id.verifyEmailFragment,
                R.id.forgotPasswordFragment,
                R.id.setNewPasswordFragment2 -> {
                    binding.bottomNav.visibility = View.GONE
                }
                else -> {
                    binding.bottomNav.visibility = View.VISIBLE
                }
            }
        }

        // prevent double click and handle navigation manually
        binding.bottomNav.setOnItemSelectedListener { item ->
            val options = NavOptions.Builder()
                .setLaunchSingleTop(true) // prevent opening same destination twice
                .setRestoreState(true)     // restore previous state
                .setPopUpTo(navController.graph.startDestinationId, false)
                .build()
            try {
                navController.navigate(item.itemId, null, options)
                true
            } catch (e: Exception) {
                false
            }
        }

        // for firebase links
        handleFirebaseLink(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleFirebaseLink(intent)
    }

    private fun handleFirebaseLink(intent: Intent?) {
        val data: Uri = intent?.data ?: return

        val mode = data.getQueryParameter("mode")
        val oobCode = data.getQueryParameter("oobCode")

        when (mode) {
            "resetPassword" -> {
                val bundle = Bundle().apply { putString("oobCode", oobCode) }
                navController.navigate(R.id.setNewPasswordFragment2, bundle)
            }
            "verifyEmail" -> {
                val bundle = Bundle().apply { putString("oobCode", oobCode) }
                navController.navigate(R.id.verifyEmailFragment, bundle)
            }
        }
    }
}
