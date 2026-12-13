package com.dapurnusantara.ui

import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import coil.load

fun ImageView.loadRecipeImage(imageUrl: String?, imageLocal: String?) {
    val data = imageLocal?.let { "file:///android_asset/$it" } ?: imageUrl
    load(data) {
        placeholder(ColorDrawable(0xFFFDE68A.toInt()))
        error(ColorDrawable(0xFFE5E7EB.toInt()))
        crossfade(true)
    }
}
