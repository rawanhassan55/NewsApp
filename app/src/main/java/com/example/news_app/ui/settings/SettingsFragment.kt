package com.example.news_app.ui.settings

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.news_app.R
import com.example.news_app.databinding.FragmentSettingsBinding
import com.example.news_app.utils.clearUserData
import com.example.news_app.utils.extensions.setup
import com.example.news_app.utils.extensions.showConfirmationDialog
import com.example.news_app.utils.getEmail
import com.example.news_app.utils.getUsername
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.utils.getProfileImageUri
import com.example.news_app.viewmodel.auth.AuthViewModel
import com.example.news_app.viewmodel.auth.AuthState

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUserInfo()
        setupGeneralSettings()
        setupAccountSettings()


        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {

                is AuthState.SuccessMessage -> {

                    when (state.message) {

                        "Signed out successfully." -> {
                            requireContext().clearUserData()
                            view.showSnack("Logged out successfully")
                            findNavController().navigate(R.id.action_settingsFragment2_to_loginFragment)
                        }

                        "Account deleted successfully" -> {
                            requireContext().clearUserData()
                            view.showSnack("Account deleted successfully")

                            findNavController().navigate(R.id.loginFragment)
                        }
                    }
                }

                is AuthState.Error -> {
                    view.showSnack(state.message)
                }

                else -> Unit
            }
        }
    }

    // show data
    private fun setupUserInfo() {
        binding.tvUserName.text = requireContext().getUsername() ?: "News Explorer"
        binding.tvUserEmail.text = requireContext().getEmail() ?: "user@example.com"

        // load image
        context?.getProfileImageUri()?.let { uriString ->
            Glide.with(this)
                .load(Uri.parse(uriString))
                .circleCrop()
                .placeholder(R.drawable.ic_default_profile)
                .into(binding.imgProfile)
        }
    }

    // general settings
    private fun setupGeneralSettings() {
        binding.itemProfile.setup(R.drawable.ic_default_profile, "Profile details") {
            findNavController().navigate(R.id.action_settingsFragment2_to_editProfileFragment)
        }

        binding.itemPassword.setup(R.drawable.ic_lock, "Password") {
            // TODO: navigate to password screen
        }

        binding.itemLanguage.setup(R.drawable.ic_language, "Language") {
            // TODO: show language dialog
        }
    }


    private fun setupAccountSettings() {
        binding.itemDeactivateMyAccount.setup(R.drawable.ic_delete, "Deactivate my account") {
            requireContext().showConfirmationDialog("Deactivate account") {
                showDeleteAccountDialog()
            }
        }

        binding.itemLogout.setup(R.drawable.ic_logout, "Log out") {
            requireContext().showConfirmationDialog("Log out") {
                viewModel.signOut()
            }
        }
    }

    private fun showDeleteAccountDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_confirm_delete, null)

        val etPassword = dialogView.findViewById<EditText>(R.id.etPassword)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Deactivate Account")
            .setView(dialogView)
            .setPositiveButton("Confirm") { _, _ ->
                val password = etPassword.text.toString()

                if (password.isNotEmpty()) {
                    val email = requireContext().getEmail() ?: return@setPositiveButton
                    viewModel.deactivateAccount(email, password)
                } else {
                    view?.showSnack("Please enter your password")
                }
            }
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
