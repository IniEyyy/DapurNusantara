package com.dapurnusantara.ui

import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import coil.load

fun ImageView.loadRecipeImage(imageUrl: String?, imageLocal: String?) {
    val data = when {
        imageLocal == null -> imageUrl
        imageLocal.startsWith("file:") ||
            imageLocal.startsWith("content:") ||
            imageLocal.startsWith("/") -> imageLocal
        else -> "file:///android_asset/$imageLocal"
    }
    load(data) {
        placeholder(ColorDrawable(0xFFFDE68A.toInt()))
        error(ColorDrawable(0xFFE5E7EB.toInt()))
        crossfade(true)
    }
}
