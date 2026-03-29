package com.example.news_app.data.repository

import com.example.news_app.viewmodel.auth.AuthState
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()

    //Create new account
    suspend fun signUp(email: String, password: String): FirebaseUser? {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user
        } catch (e: Exception) {
            throw e
        }
    }

    //Send email verification link
    suspend fun sendEmailVerification(user: FirebaseUser) {
        try {
            user.sendEmailVerification().await()
        } catch (e: Exception) {
            throw e
        }
    }

    //login
    suspend fun login(email: String, password: String): AuthState {
        return try {
            val result = FirebaseAuth.getInstance()
                .signInWithEmailAndPassword(email, password)
                .await()

            val user = result.user

            if (user != null) {
                if (user.isEmailVerified) {
                    AuthState.Success(user)
                } else {
                    FirebaseAuth.getInstance().signOut()
                    AuthState.EmailNotVerified // return state not exception
                }
            } else {
                AuthState.Error("Login failed")
            }

        } catch (e: Exception) {
            val message = when (e) {

                is FirebaseAuthInvalidCredentialsException ->
                    "Invalid email or password "

                is FirebaseAuthInvalidUserException ->
                    "Invalid email or password "

                else ->
                    "Something went wrong. Please try again "
            }

            AuthState.Error(message)
        }
    }

    // Reset password
    suspend fun resetPassword(email: String): Boolean {
        return try {
            auth.sendPasswordResetEmail(email).await()
            true
        } catch (e: Exception) {
            false
        }
    }


    //Sign out
    fun signOut() {
        auth.signOut()
    }

    //Get current logged-in user
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }


    suspend fun confirmPasswordReset(code: String, newPassword: String): Boolean {
        return try {
            auth.confirmPasswordReset(code, newPassword).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteAccount(email: String, password: String) {
        val user = FirebaseAuth.getInstance().currentUser

        if (user != null) {

            val credential = EmailAuthProvider.getCredential(email, password)

            user.reauthenticate(credential).await()


            user.delete().await()
        } else {
            throw Exception("User not found")
        }
    }


}
