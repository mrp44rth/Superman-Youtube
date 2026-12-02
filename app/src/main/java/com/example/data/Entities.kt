package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val channelName: String,
    val duration: String,
    val views: String,
    val publishedAt: String,
    val category: String,
    val description: String,
    val watchedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "liked_videos")
data class LikedVideoEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val channelName: String,
    val duration: String,
    val views: String,
    val publishedAt: String,
    val category: String,
    val description: String,
    val likedAt: Long = System.currentTimeMillis()
)
