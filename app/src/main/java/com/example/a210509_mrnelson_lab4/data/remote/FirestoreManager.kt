package com.example.a210509_mrnelson_lab4.data.remote

import android.util.Log
import com.example.a210509_mrnelson_lab4.data.CommunityPost
import com.example.a210509_mrnelson_lab4.data.local.WaterEntryEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import com.google.firebase.firestore.PersistentCacheSettings

class FirestoreManager {
    private val db = FirebaseFirestore.getInstance().apply {
        firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build()) // Enable disk cache for offline resilience
            .build()
    }
    private val waterCollection = db.collection("water_logs")
    private val communityCollection = db.collection("community_posts")

    suspend fun syncEntry(entry: WaterEntryEntity) {
        try {
            val data = hashMapOf(
                "amountMl" to entry.amountMl,
                "timestamp" to entry.timestamp,
                "userId" to "default_user"
            )
            waterCollection.add(data).await()
            Log.d("FirestoreManager", "Entry synced: ${entry.id}")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Sync failed: ${e.message}", e)
            throw e
        }
    }

    suspend fun addCommunityPost(post: CommunityPost) {
        try {
            communityCollection.document(post.id).set(post).await()
            Log.d("FirestoreManager", "Post added with ID: ${post.id}")
        } catch (e: Exception) {
            Log.e("FirestoreManager", "Add post failed: ${e.message}", e)
            throw e
        }
    }

    fun getCommunityPosts(): Flow<List<CommunityPost>> = callbackFlow {
        val subscription = communityCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Log.e("FirestoreManager", "Listen failed: ${e.message}", e)
                    // Don't close the flow, just wait for reconnection
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val posts = snapshot.toObjects(CommunityPost::class.java)
                    val source = if (snapshot.metadata.isFromCache) "Local Cache" else "Server"
                    Log.d("FirestoreManager", "Fetched ${posts.size} posts from $source")
                    trySend(posts)
                }
            }
        awaitClose { 
            Log.d("FirestoreManager", "Closing listener")
            subscription.remove() 
        }
    }

    fun deleteWaterLogFromCloud(entryId: String) {
        if (entryId.isBlank()) return
        
        // Locates the exact matching document ID token inside your collection rows and deletes it
        waterCollection.document(entryId)
            .delete()
            .addOnSuccessListener { Log.d("FirestoreManager", "Document cleanly dropped.") }
            .addOnFailureListener { e -> Log.e("FirestoreManager", "Error dropping document", e) }
    }
}
