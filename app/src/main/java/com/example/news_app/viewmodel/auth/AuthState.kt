package com.example.news_app.viewmodel.auth

import com.google.firebase.auth.FirebaseUser

 sealed class AuthState {
    data object Loading : AuthState()
    data class Success(val user: FirebaseUser?) : AuthState()
    data class SuccessMessage(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
    data class NavigateToVerifyEmail(val message: String) : AuthState()
    data object EmailNotVerified : AuthState()
}
