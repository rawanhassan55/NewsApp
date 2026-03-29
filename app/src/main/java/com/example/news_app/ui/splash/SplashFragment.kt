package com.example.news_app.ui.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.news_app.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            delay(2000)

            val currentUser = FirebaseAuth.getInstance().currentUser

            if (isAdded && findNavController().currentDestination?.id == R.id.splashFragment) {
                if (currentUser != null) {
                    // user log in
                    findNavController().navigate(R.id.action_splashFragment_to_homeFragment2)
                } else {
                    // user not log in
                    findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
                }
            }

        }
    }
}
