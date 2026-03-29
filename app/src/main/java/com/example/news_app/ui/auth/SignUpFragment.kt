package com.example.news_app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.news_app.R
import com.example.news_app.databinding.FragmentSignUpBinding
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.utils.saveUserData
import com.example.news_app.viewmodel.auth.AuthState
import com.example.news_app.viewmodel.auth.AuthViewModel

class SignUpFragment : Fragment() {

    private var _binding: FragmentSignUpBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignup.setOnClickListener {
            val name = binding.etUser.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                view.showSnack("Please fill all fields")
                return@setOnClickListener
            }

            viewModel.signUp(email, password)
        }

        binding.tvAlreadyHaveAccount.setOnClickListener {
            findNavController().navigate(R.id.action_signUpFragment_to_loginFragment)
        }

        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> binding.progressBar.visibility = View.VISIBLE

                is AuthState.NavigateToVerifyEmail -> {
                    binding.progressBar.visibility = View.GONE
                    view.showSnack(state.message)

                    val name = binding.etUser.text.toString().trim()
                    val email = binding.etEmail.text.toString().trim()
                    requireContext().saveUserData(username = name, email = email)

                    findNavController().navigate(R.id.action_signUpFragment_to_verifyEmailFragment)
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
