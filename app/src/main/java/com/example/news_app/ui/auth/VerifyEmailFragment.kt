package com.example.news_app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.news_app.R
import com.example.news_app.databinding.FragmentVerifyEmailBinding
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.viewmodel.auth.AuthState
import com.example.news_app.viewmodel.auth.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

class VerifyEmailFragment : Fragment() {

    private var _binding: FragmentVerifyEmailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()
    private val firebaseAuth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentVerifyEmailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentUser = firebaseAuth.currentUser


        binding.btnResendEmail.setOnClickListener {
            if (currentUser != null) {
                viewModel.resendVerificationEmail(currentUser)
            } else {
                view.showSnack("No user found.")
            }
        }


        binding.btnContinueLogin.setOnClickListener {
            currentUser?.reload()?.addOnSuccessListener {
                if (firebaseAuth.currentUser?.isEmailVerified == true) {
                   view.showSnack("Email verified successfully!")
                    findNavController().navigate(R.id.action_verifyEmailFragment_to_loginFragment)
                } else {
                   view.showSnack("Please verify your email first.")
                }
            }
        }


        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> binding.progressBar.visibility = View.VISIBLE
                is AuthState.SuccessMessage -> {
                    binding.progressBar.visibility = View.GONE
                    view.showSnack(state.message)
                }
                is AuthState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    view.showSnack(state.message)
                }
                else -> Unit
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
