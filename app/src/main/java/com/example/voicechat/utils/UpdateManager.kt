package com.example.voicechat.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.app.AlertDialog
import com.example.voicechat. BuildConfig
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UpdateManager(private val context: Context) {

    private val db = FirebaseFirestore.getInstance()

    // Config: Collection "config", Document "app_version"
    // Fields: versionCode (number), downloadUrl (string), forceUpdate (boolean)
    
    suspend fun checkForUpdate(onNoUpdate: () -> Unit) {
        try {
            // Add timeout to prevent hanging on Splash Screen
            kotlinx.coroutines.withTimeout(5000) {
                val doc = db.collection("config").document("app_version").get().await()
                if (doc.exists()) {
                    val latestVersionCode = doc.getLong("versionCode")?.toInt() ?: 0
                    val downloadUrl = doc.getString("downloadUrl") ?: ""
                    val forceUpdate = doc.getBoolean("forceUpdate") ?: false
                    
                    val currentVersionCode = BuildConfig.VERSION_CODE
                    
                    // Get skipped version
                    val prefs = context.getSharedPreferences("update_prefs", Context.MODE_PRIVATE)
                    val skippedVersion = prefs.getInt("skipped_version", 0)
                    
                    if (latestVersionCode > currentVersionCode && downloadUrl.isNotEmpty()) {
                        // Check if user skipped this specific version (unless forced)
                        if (!forceUpdate && latestVersionCode == skippedVersion) {
                            onNoUpdate()
                        } else {
                            showUpdateDialog(latestVersionCode, downloadUrl, forceUpdate, onNoUpdate)
                        }
                    } else {
                        onNoUpdate()
                    }
                } else {
                    // Config not set up yet, proceed
                    onNoUpdate()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // If check fails (offline or timeout), just let them in for now
            onNoUpdate()
        }
    }

    private fun showUpdateDialog(versionCode: Int, url: String, forceUpdate: Boolean, onNoUpdate: () -> Unit) {
        val builder = AlertDialog.Builder(context)
            .setTitle("New Update Available")
            .setMessage("A newer version of the app is available. Please update to continue using the app.")
            .setPositiveButton("Update") { _, _ ->
                downloadApk(url)
            }
            .setCancelable(false) // Prevent clicking outside

        if (!forceUpdate) {
            builder.setNegativeButton("Skip") { dialog, _ ->
                // Save this version as skipped
                val prefs = context.getSharedPreferences("update_prefs", Context.MODE_PRIVATE)
                prefs.edit().putInt("skipped_version", versionCode).apply()
                
                dialog.dismiss()
                onNoUpdate()
            }
            builder.setNeutralButton("Later") { dialog, _ ->
                 dialog.dismiss()
                 onNoUpdate()
            }
        } else {
            // No escape from force update
            builder.setNegativeButton("Exit") { _, _ ->
                System.exit(0)
            }
        }
        
        builder.show()
    }

    private fun downloadApk(url: String) {
        val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as android.app.DownloadManager
        val uri = Uri.parse(url)
        val request = android.app.DownloadManager.Request(uri)
        val fileName = "update.apk"
        

        request.setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        request.setDestinationInExternalFilesDir(context, android.os.Environment.DIRECTORY_DOWNLOADS, fileName)
        request.setTitle("Downloading Update")
        request.setDescription("Downloading new version of Voice Chat App...")
        
        val downloadId = downloadManager.enqueue(request)
        
        // Listen for completion
        val onComplete = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctxt: Context, intent: Intent) {
                if (intent.getLongExtra(android.app.DownloadManager.EXTRA_DOWNLOAD_ID, -1) == downloadId) {
                    installApk(fileName)
                    context.unregisterReceiver(this)
                }
            }
        }
        
        // Use ContextCompat to handle flags based on API level
        androidx.core.content.ContextCompat.registerReceiver(
            context,
            onComplete,
            android.content.IntentFilter(android.app.DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
            
        android.widget.Toast.makeText(context, "Downloading in background...", android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun installApk(fileName: String) {
        try {
            val file = java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS), fileName)
            if (file.exists()) {
                val uri = androidx.core.content.FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                
                val intent = Intent(Intent.ACTION_VIEW)
                intent.setDataAndType(uri, "application/vnd.android.package-archive")
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                
                context.startActivity(intent)
            } else {
                android.widget.Toast.makeText(context, "Update file not found", android.widget.Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(context, "Install failed: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}
