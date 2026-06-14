package com.example.a210509_mrnelson_lab4.data.remote

import android.net.Uri
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.UploadTask
import kotlinx.coroutines.tasks.await
import java.util.*

class StorageManager {
    // Explicitly using the bucket URL from google-services.json to avoid potential resolution issues
    private val storage = FirebaseStorage.getInstance("gs://hypulse-5baed.firebasestorage.app")
    private val storageRef = storage.reference

    suspend fun uploadFountainPhoto(uri: Uri): String {
        return try {
            // Check if URI is valid before attempting upload
            if (uri == Uri.EMPTY) throw IllegalArgumentException("Empty URI")
            
            val fileName = "fountains/${UUID.randomUUID()}.jpg"
            val photoRef = storageRef.child(fileName)
            
            Log.d("StorageManager", "Initiating upload to bucket: ${storage.reference.bucket}")
            Log.d("StorageManager", "Target path: ${photoRef.path}")
            
            val uploadTask = photoRef.putFile(uri)
            
            // Monitor progress for better debugging
            uploadTask.addOnProgressListener { taskSnapshot ->
                val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount)
                Log.d("StorageManager", "Upload progress: $progress%")
            }

            uploadTask.await()
            
            val downloadUrl = photoRef.downloadUrl.await().toString()
            Log.d("StorageManager", "Upload successful, URL: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            val errorMessage = when (e) {
                is StorageException -> {
                    when (e.errorCode) {
                        StorageException.ERROR_OBJECT_NOT_FOUND -> "Bucket or object not found (404). Verify bucket initialization in Firebase Console."
                        StorageException.ERROR_NOT_AUTHORIZED -> "Not authorized (403). Check Security Rules and App Check."
                        else -> "Storage error: ${e.message} (Code: ${e.errorCode})"
                    }
                }
                else -> "Upload failed: ${e.message}"
            }
            Log.e("StorageManager", errorMessage, e)
            throw Exception(errorMessage)
        }
    }

}
