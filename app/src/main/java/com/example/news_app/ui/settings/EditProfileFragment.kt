package com.example.news_app.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.news_app.R
import com.example.news_app.databinding.FragmentEditProfileBinding
import com.example.news_app.utils.*
import com.example.news_app.utils.extensions.showSnack

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private var selectedImageUri: Uri? = null

    // image profile
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            requireContext().contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            selectedImageUri = it
            requireContext().saveProfileImageUri(it.toString())
            showSelectedImage(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfileData()
        setupListeners()
    }

    //  (Listeners)
    private fun setupListeners() = with(binding) {

        // pick image
        editIcon.setOnClickListener {
            pickImageLauncher.launch(arrayOf("image/*"))
        }

        // name edit enable
        layoutFullName.setEndIconOnClickListener {
            editName.isEnabled = true
            editName.requestFocus()
        }

        layoutPhone.setEndIconOnClickListener {
            editPhone.isEnabled = true
            editPhone.requestFocus()
        }

        // update
        btnUpdate.setOnClickListener {
            val newName = editName.text.toString().trim()
            val newPhone = editPhone.text.toString().trim()

            saveProfileData(newName, newPhone)

            editName.isEnabled = false
            editPhone.isEnabled = false

            view?.showSnack("Profile updated successfully ")
        }
    }


    private fun loadProfileData() = with(binding) {
        val context = requireContext()


        context.getProfileImageUri()?.let {
            showSelectedImage(Uri.parse(it))
        }


        editName.setText(context.getUsername().orEmpty())
        editEmail.setText(context.getEmail().orEmpty())
        editEmail.isEnabled = false

        editPhone.setText(context.getPhone().orEmpty())
    }


    private fun saveProfileData(name: String?, phone: String?) {
        val context = requireContext()

        name?.takeIf { it.isNotEmpty() }?.let {
            context.saveUserData(it, context.getEmail().orEmpty())
        }

        phone?.takeIf { it.isNotEmpty() }?.let {
            context.savePhone(it)
        }
    }

    private fun showSelectedImage(uri: Uri) {
        Glide.with(this)
            .load(uri)
            .circleCrop()
            .placeholder(R.drawable.ic_default_profile)
            .into(binding.profileImage)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
