package com.example.utils

import android.content.Context
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object PetImagePreloader {
    fun preloadImages(context: Context, imageUrls: List<String>) {
        // Defer execution using Coroutines to simulate requestIdleCallback and prevent blocking the main thread
        CoroutineScope(Dispatchers.IO).launch {
            delay(1000) // Defer by 1 second
            val imageLoader = context.imageLoader
            for (url in imageUrls) {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .build()
                imageLoader.enqueue(request)
            }
        }
    }
}
