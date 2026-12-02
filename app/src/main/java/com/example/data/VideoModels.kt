package com.example.data

data class Video(
    val id: String,
    val title: String,
    val channelName: String,
    val duration: String,
    val views: String,
    val publishedAt: String,
    val category: String,
    val description: String
) {
    val thumbnailUrl: String
        get() = "https://img.youtube.com/vi/$id/hqdefault.jpg"

    val watchUrl: String
        get() = "https://www.youtube.com/watch?v=$id"
    
    val embedUrl: String
        get() = "https://www.youtube.com/embed/$id?autoplay=1"
}
