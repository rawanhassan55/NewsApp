package com.example.news_app.ui.auth

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.news_app.R
import com.example.news_app.databinding.FragmentLoginBinding
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.utils.getUsername
import com.example.news_app.utils.saveUserData
import com.example.news_app.viewmodel.auth.AuthState
import com.example.news_app.viewmodel.auth.AuthViewModel

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (viewModel.getCurrentUser() != null) {
            findNavController().navigate(R.id.action_loginFragment_to_homeFragment2)
            return
        }

        // Login Button
        binding.btnLogin.setOnClickListener {
            hideKeyboard()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
               view.showSnack("Please fill all fields")
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                view.showSnack("Enter a valid email")
                return@setOnClickListener
            }


            binding.btnLogin.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE

                viewModel.login(email, password)

        }

        //Navigate to Sign Up
        binding.tvSignup.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signUpFragment)
        }

        //Navigate to Forgot Password
        binding.tvForgetPassword.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_forgotPasswordFragment)
        }

        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.isEnabled = false
                }

                is AuthState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true

                    view.showSnack("Login successful!")

                    val savedUsername = requireContext().getUsername() ?: "News Explorer"
                    val email = binding.etEmail.text.toString().trim()

                    requireContext().saveUserData(username = savedUsername, email = email)

                    hideKeyboard()

                    if (isAdded && findNavController().currentDestination?.id == R.id.loginFragment) {
                        findNavController().navigate(R.id.action_loginFragment_to_homeFragment2)
                    }

                }


                is AuthState.EmailNotVerified -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                  view.showSnack("Your email is not verified yet.")

                    val bundle = Bundle().apply {
                        putString("email", binding.etEmail.text.toString().trim())
                    }
                    findNavController().navigate(
                        R.id.action_loginFragment_to_verifyEmailFragment,
                        bundle
                    )
                }

                is AuthState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    view.showSnack(state.message)

                }

                is AuthState.SuccessMessage -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.isEnabled = true
                    view.showSnack(state.message)
                }

                else -> Unit
            }
        }
    }


    private fun hideKeyboard() {
        val imm = requireActivity()
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
