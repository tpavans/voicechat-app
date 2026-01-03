package com.example.voicechat.utils

import android.content.Context
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object CloudinaryManager {

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            val config = HashMap<String, String>()
            config["cloud_name"] = CloudinaryConfig.CLOUD_NAME
            config["api_key"] = CloudinaryConfig.API_KEY
            config["api_secret"] = CloudinaryConfig.API_SECRET
            
            try {
                 MediaManager.init(context, config)
                 isInitialized = true
            } catch (e: Exception) {
                // Already initialized or config error
            }
        }
    }

    suspend fun uploadAudio(filePath: String): String = suspendCancellableCoroutine { continuation ->
        val requestId = MediaManager.get().upload(filePath)
            .option("resource_type", "video") // Cloudinary treats audio as video/resource_type often
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as? String ?: ""
                    continuation.resume(url)
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception(error.description))
                }

                override fun onReschedule(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception("Rescheduled: ${error.description}"))
                }
            })
            .dispatch()
    }

    suspend fun uploadImage(filePath: String): String = suspendCancellableCoroutine { continuation ->
        val requestId = MediaManager.get().upload(filePath)
            .option("resource_type", "image")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as? String ?: ""
                    continuation.resume(url)
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception(error.description))
                }

                override fun onReschedule(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception("Rescheduled: ${error.description}"))
                }
            })
            .dispatch()
    }

    suspend fun uploadImage(uri: android.net.Uri): String = suspendCancellableCoroutine { continuation ->
        val requestId = MediaManager.get().upload(uri)
            .option("resource_type", "image")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url = resultData["secure_url"] as? String ?: ""
                    continuation.resume(url)
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception(error.description))
                }

                override fun onReschedule(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception("Rescheduled: ${error.description}"))
                }
            })
            .dispatch()
    }
}
