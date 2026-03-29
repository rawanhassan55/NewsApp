package com.example.news_app.viewmodel.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.LiveData
import com.example.news_app.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    //Sign Up
    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val user = repository.signUp(email, password)
                if (user != null) {
                    repository.sendEmailVerification(user)
                    _authState.value = AuthState.NavigateToVerifyEmail(
                        "Account created! Please check your email to verify your account."
                    )
                } else {
                    _authState.value = AuthState.Error("Failed to create account.")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Unknown error occurred.")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val state = repository.login(email, password)
            _authState.value = state
        }
    }


    //Resend Email Verification
    fun resendVerificationEmail(user: FirebaseUser?) {
        viewModelScope.launch {
            if (user == null) {
                _authState.value = AuthState.Error("User not found.")
                return@launch
            }
            try {
                repository.sendEmailVerification(user)
                _authState.value =
                    AuthState.SuccessMessage("Verification email sent again. Please check your inbox.")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Failed to resend verification email.")
            }
        }
    }

    //Reset Password
    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val success = repository.resetPassword(email)
                if (success) {
                    _authState.value =
                        AuthState.SuccessMessage("Password reset link sent to your email.")
                } else {
                    _authState.value = AuthState.Error("Failed to send reset link.")
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Something went wrong.")
            }
        }
    }

    //Confirm Password Reset
    fun confirmPasswordReset(code: String, newPassword: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val success = repository.confirmPasswordReset(code, newPassword)
            if (success) {
                _authState.value =
                    AuthState.SuccessMessage("Password has been updated successfully.")
            } else {
                _authState.value = AuthState.Error("Failed to reset password.")
            }
        }
    }

    //Sign Out
    fun signOut() {
        repository.signOut()
        _authState.value = AuthState.SuccessMessage("Signed out successfully.")
    }

    fun getCurrentUser(): FirebaseUser? {
        return repository.getCurrentUser()
    }

    fun deactivateAccount(email: String,password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            try {
                repository.deleteAccount(email, password)
                repository.signOut()

                _authState.value = AuthState.SuccessMessage("Account deleted successfully")

            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Delete failed")
            }
        }
    }


}
