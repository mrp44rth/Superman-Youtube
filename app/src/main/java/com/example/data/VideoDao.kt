package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    // Watch History
    @Query("SELECT * FROM watch_history ORDER BY watchedAt DESC")
    fun getWatchHistory(): Flow<List<WatchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchHistory(video: WatchHistoryEntity)

    @Query("DELETE FROM watch_history WHERE videoId = :videoId")
    suspend fun deleteWatchHistoryById(videoId: String)

    @Query("DELETE FROM watch_history")
    suspend fun clearWatchHistory()

    // Liked Videos
    @Query("SELECT * FROM liked_videos ORDER BY likedAt DESC")
    fun getLikedVideos(): Flow<List<LikedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLikedVideo(video: LikedVideoEntity)

    @Query("DELETE FROM liked_videos WHERE videoId = :videoId")
    suspend fun deleteLikedVideoById(videoId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM liked_videos WHERE videoId = :videoId LIMIT 1)")
    fun isVideoLikedFlow(videoId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM liked_videos WHERE videoId = :videoId LIMIT 1)")
    suspend fun isVideoLiked(videoId: String): Boolean
}
