package com.example.news_app.utils.extensions

import android.content.Context
import android.view.View
import com.example.news_app.databinding.ItemSettingBinding
import com.google.android.material.snackbar.Snackbar
import androidx.appcompat.app.AlertDialog

fun View.showNetworkError() {
    Snackbar.make(
        this,
        "⚠️ Network error. Check your internet connection.",
        Snackbar.LENGTH_LONG
    ).show()
}

fun View.showSnack(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, message, duration).show()
}

fun Context.showConfirmationDialog(
    title: String,
    message: String = "Are you sure you want to $title?",
    onConfirm: () -> Unit
) {
    AlertDialog.Builder(this)
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton("Yes") { _, _ -> onConfirm() }
        .setNegativeButton("Cancel", null)
        .show()
}

fun ItemSettingBinding.setup(
    iconRes: Int,
    title: String,
    onClick: () -> Unit
) {
    ivIcon.setImageResource(iconRes)
    tvTitle.text = title
    ivArrow.visibility = View.VISIBLE
    root.setOnClickListener { onClick() }
}