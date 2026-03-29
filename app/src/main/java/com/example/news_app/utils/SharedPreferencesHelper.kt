package com.example.news_app.utils

import android.content.Context
import androidx.core.content.edit

private const val PREFS_NAME = "news_app_prefs"
private const val KEY_USERNAME = "username"
private const val KEY_EMAIL = "email"
private const val KEY_PHONE = "phone"
private const val KEY_PROFILE_IMAGE = "profile_image_uri"

private val Context.prefs get() = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

//name & email
fun Context.getUsername(): String? = prefs.getString(KEY_USERNAME, null)
fun Context.getEmail(): String? = prefs.getString(KEY_EMAIL, null)

fun Context.saveUserData(username: String, email: String) {
    prefs.edit {
        putString(KEY_USERNAME, username)
        putString(KEY_EMAIL, email)
    }
}

// phone number
fun Context.getPhone(): String? = prefs.getString(KEY_PHONE, null)
fun Context.savePhone(phone: String) {
    prefs.edit { putString(KEY_PHONE, phone) }
}

// image
fun Context.getProfileImageUri(): String? = prefs.getString(KEY_PROFILE_IMAGE, null)
fun Context.saveProfileImageUri(uri: String) {
    prefs.edit { putString(KEY_PROFILE_IMAGE, uri) }
}

// clear all data
fun Context.clearUserData() {
    prefs.edit { clear() }
}



