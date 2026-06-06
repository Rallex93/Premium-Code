package com.example.utils

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import java.nio.ByteBuffer

class MotionDetector(private val onMotionDetected: () -> Unit) : ImageAnalysis.Analyzer {
    private var previousPixels: IntArray? = null
    private var lastMotionTime = 0L
    private var bufferData: ByteArray? = null
    private var currentPixels: IntArray? = null

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(image: ImageProxy) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastMotionTime < 2000) {
            image.close()
            return
        }

        val yPlane = image.planes[0]
        val buffer: ByteBuffer = yPlane.buffer
        val remaining = buffer.remaining()
        
        if (bufferData == null || bufferData!!.size != remaining) {
            bufferData = ByteArray(remaining)
        }
        buffer.get(bufferData!!)
        
        val width = image.width
        val height = image.height
        
        val sampleSize = 10 
        val requiredSize = (width / sampleSize) * (height / sampleSize)
        if (currentPixels == null || currentPixels!!.size != requiredSize) {
            currentPixels = IntArray(requiredSize)
        }
        
        val pixels = currentPixels!!
        
        var index = 0
        for (y in 0 until height step sampleSize) {
            for (x in 0 until width step sampleSize) {
                if (index < pixels.size) {
                    pixels[index] = bufferData!![y * yPlane.rowStride + x].toInt() and 0xFF
                    index++
                }
            }
        }

        if (previousPixels != null) {
            var diffCount = 0
            val threshold = 30 
            
            for (i in pixels.indices) {
                val diff = Math.abs(pixels[i] - previousPixels!![i])
                if (diff > threshold) {
                    diffCount++
                }
            }
            
            if (diffCount > pixels.size * 0.05) {
                Log.d("MotionDetector", "Motion detected!")
                onMotionDetected()
                lastMotionTime = currentTime
            }
        } else {
            previousPixels = IntArray(requiredSize)
        }

        System.arraycopy(pixels, 0, previousPixels!!, 0, pixels.size)
        image.close()
    }
}
