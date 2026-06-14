package com.example.a210509_mrnelson_lab4.data

data class CommunityPost(
    var id: String = "",
    var userName: String = "",
    var imageUrl: String = "",
    var locationName: String = "",
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var timestamp: Long = 0L
)
