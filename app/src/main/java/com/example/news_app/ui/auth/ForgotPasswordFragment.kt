package com.example.news_app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.news_app.databinding.FragmentForgotPasswordBinding
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.viewmodel.auth.AuthState
import com.example.news_app.viewmodel.auth.AuthViewModel

class ForgotPasswordFragment : Fragment() {

    private lateinit var binding: FragmentForgotPasswordBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSendLink.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
               view.showSnack("Please enter your email")
                return@setOnClickListener
            }

            viewModel.resetPassword(email)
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
}
