package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Video
import com.example.data.VideoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VideoViewModel(private val repository: VideoRepository) : ViewModel() {

    // Filter and search state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Filtered video list matching search & category
    val videoList: StateFlow<List<Video>> = combine(
        _searchQuery,
        _selectedCategory
    ) { query, category ->
        var list = repository.searchVideos(query)
        if (category != "All") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }
        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.staticVideos
    )

    // Primary player selection state
    private val _currentVideo = MutableStateFlow<Video?>(null)
    val currentVideo: StateFlow<Video?> = _currentVideo.asStateFlow()

    // Watch history and Liked list reactive flows
    val watchHistory: StateFlow<List<Video>> = repository.watchHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val likedVideos: StateFlow<List<Video>> = repository.likedVideos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Force check if current video is liked
    val isCurrentVideoLiked: StateFlow<Boolean> = _currentVideo
        .flatMapLatest { video ->
            if (video == null) flowOf(false)
            else repository.isVideoLikedFlow(video.id)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    // User Operations
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectVideo(video: Video) {
        _currentVideo.value = video
        viewModelScope.launch {
            repository.addToWatchHistory(video)
        }
    }

    fun clearCurrentVideo() {
        _currentVideo.value = null
    }

    fun toggleLike(video: Video) {
        viewModelScope.launch {
            repository.toggleLikedVideo(video)
        }
    }

    fun removeVideoFromHistory(videoId: String) {
        viewModelScope.launch {
            repository.removeFromWatchHistory(videoId)
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearWatchHistory()
        }
    }

    // Manual viewmodel factory provider
    class Factory(private val repository: VideoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(VideoViewModel::class.java)) {
                return VideoViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
