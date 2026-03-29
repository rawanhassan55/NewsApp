package com.example.news_app.ui.auth

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.news_app.R
import com.example.news_app.databinding.FragmentSetNewPasswordBinding
import com.example.news_app.utils.extensions.showSnack
import com.example.news_app.viewmodel.auth.AuthState
import com.example.news_app.viewmodel.auth.AuthViewModel

class SetNewPasswordFragment : Fragment() {

    private var _binding: FragmentSetNewPasswordBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    private var oobCode: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSetNewPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // receive code come from main activity
        oobCode = arguments?.getString("oobCode")
        Log.d("SetNewPassword", "oobCode = $oobCode")

        binding.btnContinue.setOnClickListener {
            val newPassword = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.confirmPasswordEt.text.toString().trim()


            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
             view.showSnack("Please fill in all fields.")
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
             view.showSnack("Passwords do not match.")
                return@setOnClickListener
            }

            if (oobCode.isNullOrEmpty()) {
               view.showSnack("Invalid or missing reset link.")
                return@setOnClickListener
            }


            viewModel.confirmPasswordReset(oobCode!!, newPassword)
        }


        viewModel.authState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> binding.progressBar.visibility = View.VISIBLE

                is AuthState.SuccessMessage -> {
                    binding.progressBar.visibility = View.GONE
                    view.showSnack(state.message)
                    findNavController().navigate(R.id.action_setNewPasswordFragment2_to_passwordChangedFragment)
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
