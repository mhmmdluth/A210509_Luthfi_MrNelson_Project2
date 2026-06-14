package com.example.a210509_mrnelson_lab4

import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.a210509_mrnelson_lab4.data.CommunityPost
import com.example.a210509_mrnelson_lab4.data.local.AppDatabase
import com.example.a210509_mrnelson_lab4.data.local.WaterEntryEntity
import com.example.a210509_mrnelson_lab4.data.remote.ApiService
import com.example.a210509_mrnelson_lab4.data.remote.FirestoreManager
import com.example.a210509_mrnelson_lab4.data.remote.StorageManager
import com.example.a210509_mrnelson_lab4.data.remote.WaterTip
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Calendar

class HyPulseViewModel(private val database: AppDatabase) : ViewModel() {
    private val waterDao = database.waterDao()
    private val firestoreManager = FirestoreManager()
    private val storageManager = StorageManager()

    private val apiService = Retrofit.Builder()
        .baseUrl("https://raw.githubusercontent.com/Nelson-Luthfi/HyPulse/main/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    var userName by mutableStateOf("User")
    var avatarColorIndex by mutableIntStateOf(0)
    var dailyGoal by mutableIntStateOf(3000)
    var isCommunityMapView by mutableStateOf(true)
    var showAddPostDialog by mutableStateOf(false)
    var selectedFountainImageUri by mutableStateOf<Uri?>(null)

    val allEntries: Flow<List<WaterEntryEntity>> = waterDao.getAllEntries()
    val todayTotal: Flow<Int> = waterDao.getTodayTotal(getStartOfDay()).map { it ?: 0 }

    private val _tips = MutableStateFlow<List<WaterTip>>(emptyList())
    val tips: StateFlow<List<WaterTip>> = _tips

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts

    var isUploading by mutableStateOf(false)
    var uploadError by mutableStateOf<String?>(null)

    init {
        _communityPosts.value = getMockCommunityPosts()
        fetchTips()
        observeCommunityPosts()
    }

    private fun getMockCommunityPosts(): List<CommunityPost> {
        return listOf(
            CommunityPost(
                id = "mock-ftsm-01",
                userName = "Aniq",
                imageUrl = "https://i.redd.it/rc2hz3xtjtea1.jpg",
                locationName = "FTSM Block G Water Station, UKM",
                latitude = 2.9289,
                longitude = 101.7801,
                timestamp = System.currentTimeMillis()
            ),
            CommunityPost(
                id = "mock-sepang-02",
                userName = "Hariz",
                imageUrl = "https://upload.wikimedia.org/wikipedia/commons/f/fe/Bubbler.jpg",
                locationName = "Sepang Eco Hydration Smart Dispenser",
                latitude = 2.9213,
                longitude = 101.6548,
                timestamp = System.currentTimeMillis() - 3600000
            )
        )
    }

    private fun observeCommunityPosts() {
        viewModelScope.launch {
            firestoreManager.getCommunityPosts()
                .catch { e -> 
                    Log.e("HyPulse", "Firestore flow observer error: ${e.message}")
                }
                .collect { livePosts ->
                    // FIXED: Do not append historical memory cache (currentList). 
                    // Only take live network posts and safely attach offline mocks if needed!
                    val nonConflictingMocks = getMockCommunityPosts().filter { mock ->
                        livePosts.none { live -> live.id == mock.id }
                    }
                    _communityPosts.value = (livePosts + nonConflictingMocks).sortedByDescending { it.timestamp }
                }
        }
    }

    fun updateProfile(newName: String, newColorIndex: Int) {
        userName = newName
        avatarColorIndex = newColorIndex
    }

    fun addCommunityPost(post: CommunityPost, imageUri: Uri?) {
        viewModelScope.launch {
            // OPTIMISTIC LOCAL UPDATE
            val temporaryPost = post.copy(imageUrl = imageUri?.toString() ?: "")
            _communityPosts.value = listOf(temporaryPost) + _communityPosts.value

            try {
                isUploading = true
                uploadError = null
                var finalizedPost = post

                if (imageUri != null) {
                    try {
                        val uploadedUrl = storageManager.uploadFountainPhoto(imageUri)
                        finalizedPost = post.copy(imageUrl = uploadedUrl)
                    } catch (storageException: Exception) {
                        Log.e("HyPulse", "Storage bucket unconfigured, using local uri string reference", storageException)
                        // FIXED: Retains the actual local image URI instead of swapping it for a placeholder image link
                        finalizedPost = post.copy(imageUrl = imageUri.toString())
                    }
                }

                firestoreManager.addCommunityPost(finalizedPost)
                Log.d("HyPulse", "Post pushed successfully onto Cloud Nodes")
            } catch (e: Exception) {
                Log.e("HyPulse", "Cloud database synchronization error: ", e)
                uploadError = e.message
            } finally {
                isUploading = false
            }
        }
    }

    private fun fetchTips() {
        viewModelScope.launch {
            try {
                val liveTips = apiService.getTips()
                _tips.value = liveTips
                Log.d("HyPulse", "Successfully fetched ${liveTips.size} global tips via Retrofit.")
            } catch (e: Exception) {
                Log.e("HyPulse", "Network failed, loading fallback local storage data: ${e.message}")
                _tips.value = listOf(
                    WaterTip(1, "Hydration 101", "Drink a glass of water first thing in the morning."),
                    WaterTip(2, "Energy Boost", "Feeling tired? You might just be dehydrated!"),
                    WaterTip(3, "Glass or Bottle?", "Reusable bottles help track intake better.")
                )
            }
        }
    }

    fun addWater(amount: Int) {
        viewModelScope.launch {
            val entry = WaterEntryEntity(amountMl = amount)
            waterDao.insertEntry(entry)
            try { firestoreManager.syncEntry(entry) } catch (_: Exception) { Log.e("HyPulse", "Sync failed") }
        }
    }

    fun deleteEntry(entry: WaterEntryEntity) {
        viewModelScope.launch {
            // 1. Instantly clear it out from local Room cache memory
            waterDao.deleteEntry(entry)
            
            // 2. Fire an async background request to drop the record from the Cloud
            try {
                // Assumes your entity stores its unique string key as entry.id or entry.firebaseId
                firestoreManager.deleteWaterLogFromCloud(entry.id.toString())
                Log.d("HyPulseSync", "Successfully deleted entry ${entry.id} from Firebase.")
            } catch (e: Exception) {
                Log.e("HyPulseSync", "Cloud delete sync failed: ${e.message}")
            }
        }
    }

    private fun getStartOfDay(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

class HyPulseViewModelFactory(private val database: AppDatabase) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return HyPulseViewModel(database) as T
    }
}
