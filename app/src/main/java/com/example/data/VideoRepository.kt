package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VideoRepository(private val videoDao: VideoDao) {

    // Curated real popular YouTube video dataset
    val staticVideos = listOf(
        Video(
            id = "jfKfPfyJRdk",
            title = "lofi hip hop radio 📚 beats to relax/study to",
            channelName = "Lofi Girl",
            duration = "Live 24/7",
            views = "98M views",
            publishedAt = "Live Now",
            category = "Lofi",
            description = "A peaceful livestream of relaxing lofi beats to help you focus, study, or chill. Enjoy the smooth environment rhythms with millions around the globe."
        ),
        Video(
            id = "dQw4w9WgXcQ",
            title = "Rick Astley - Never Gonna Give You Up (Official Music Video)",
            channelName = "Rick Astley",
            duration = "3:32",
            views = "1.5B views",
            publishedAt = "14 years ago",
            category = "Music",
            description = "The official video for Never Gonna Give You Up by Rick Astley. Essential internet culture history! Play with custom t=0.1s start timer!"
        ),
        Video(
            id = "XZg1FZY2-t0",
            title = "Apple Vision Pro Review: The Guided Tour",
            channelName = "MKBHD",
            duration = "29:54",
            views = "18M views",
            publishedAt = "1 year ago",
            category = "Tech",
            description = "The definitive tech review of Apple Vision Pro. Is this spatial computing headset the future of personal computers? Let's check out Marques' immersive exploration."
        ),
        Video(
            id = "QdBZY2fkU-0",
            title = "Grand Theft Auto VI Trailer 1",
            channelName = "Rockstar Games",
            duration = "1:30",
            views = "220M views",
            publishedAt = "1 year ago",
            category = "Gaming",
            description = "Grand Theft Auto VI heads to the state of Leonida, home to the neon-soaked streets of Vice City and beyond in the biggest, most immersive evolution of the GTA series yet."
        ),
        Video(
            id = "JyECrGpps5g",
            title = "What If We Detonated All Nuclear Bombs at Once?",
            channelName = "Kurzgesagt – In a Nutshell",
            duration = "8:12",
            views = "38M views",
            publishedAt = "5 years ago",
            category = "Science",
            description = "What happens if we put all 15,000 nuclear weapons in a folder, put them in a mining hole in the Amazon rainforest and blow them up at once? Let's find out scientifically."
        ),
        Video(
            id = "Yykjpe592Cc",
            title = "Coldplay - Hymn For The Weekend (Official Video)",
            channelName = "Coldplay",
            duration = "4:20",
            views = "2.1B views",
            publishedAt = "8 years ago",
            category = "Music",
            description = "Coldplay's official music video for Hymn For The Weekend. Filmed on location in Mumbai, featuring Beyonce."
        ),
        Video(
            id = "7wtfhZwyrcc",
            title = "Imagine Dragons - Believer (Official Music Video)",
            channelName = "Imagine Dragons",
            duration = "3:43",
            views = "2.8B views",
            publishedAt = "7 years ago",
            category = "Music",
            description = "Official music video for Believer by Imagine Dragons. Rock anthem about taking back power and growing through pain."
        ),
        Video(
            id = "PXaLc9AYIcg",
            title = "We Built the Ultimate Custom Gaming PC!",
            channelName = "Linus Tech Tips",
            duration = "21:18",
            views = "6.2M views",
            publishedAt = "6 months ago",
            category = "Tech",
            description = "Linus Tech Tips takes on building the supreme water-cooled custom desk gaming PC with state of the art components and extreme benchmark performance."
        ),
        Video(
            id = "hFZFjoX2cGg",
            title = "Backyard Squirrel Maze - Obstacle Course",
            channelName = "Mark Rober",
            duration = "14:15",
            views = "110M views",
            publishedAt = "4 years ago",
            category = "Tech",
            description = "Mark Rober returns with a custom backyard ninja warrior squirrel maze for the local squirrels. High stakes, hilarious tricks, and cool mechanical designs!"
        ),
        Video(
            id = "7nSAs78s8eM",
            title = "I Survived 50 Hours In Antarctica",
            channelName = "MrBeast",
            duration = "12:14",
            views = "190M views",
            publishedAt = "2 years ago",
            category = "Gaming",
            description = "MrBeast and the crew land in Antarctica for an ultimate 50-hour freezing survival challenge. From building shelters to trekking snowstorms."
        ),
        Video(
            id = "C-MAt_iCaww",
            title = "Minecraft 1.21 Tricky Trials Update Official Trailer",
            channelName = "Minecraft",
            duration = "2:10",
            views = "12M views",
            publishedAt = "8 months ago",
            category = "Gaming",
            description = "Explore the Tricky Trials Update for Minecraft! Discover trial chambers, tricky wind breezes, trial spawner challenges, and the powerful new Mace weapon."
        ),
        Video(
            id = "uHGShqcAHlI",
            title = "The Legend of Zelda: Tears of the Kingdom - Final Trailer",
            channelName = "Nintendo",
            duration = "3:54",
            views = "15M views",
            publishedAt = "1 year ago",
            category = "Gaming",
            description = "Link returns to a transformed Hyrule. Discover new creative building abilities, expansive sky islands, ancient constructs, and a dark threatening presence."
        ),
        Video(
            id = "Uj3_KqzI9Zo",
            title = "The Infinite Hotel Paradox - Famous Math Riddle",
            channelName = "Veritasium",
            duration = "10:33",
            views = "22M views",
            publishedAt = "3 years ago",
            category = "Science",
            description = "How can an infinitely large hotel with infinite occupied rooms accommodate an infinite number of new guests? Discover David Hilbert's mind-bending math paradox."
        ),
        Video(
            id = "WUvTyaaNkzM",
            title = "The Essence of Calculus - Chapter 1",
            channelName = "3Blue1Brown",
            duration = "17:05",
            views = "10M views",
            publishedAt = "6 years ago",
            category = "Science",
            description = "A visual, graphic-backed introduction to calculus. Why is it so useful? Underneath the formulas, what is the geometric beauty and central core of change models?"
        ),
        Video(
            id = "L45Q1_psDqk",
            title = "Is Anything Real?",
            channelName = "Vsauce",
            duration = "16:47",
            views = "39M views",
            publishedAt = "12 years ago",
            category = "Science",
            description = "Vsauce explores solipsism, brain-in-a-vat theories, human senses, and the philosophical question of whether the physical outer world actually exists."
        )
    )

    // Search and category utilities
    fun searchVideos(query: String): List<Video> {
        if (query.isBlank()) return staticVideos
        return staticVideos.filter {
            it.title.lowercase().contains(query.lowercase()) ||
            it.channelName.lowercase().contains(query.lowercase()) ||
            it.category.lowercase().contains(query.lowercase())
        }
    }

    // Watch History
    val watchHistory: Flow<List<Video>> = videoDao.getWatchHistory().map { list ->
        list.map { it.toVideo() }
    }

    suspend fun addToWatchHistory(video: Video) {
        videoDao.insertWatchHistory(video.toWatchHistory())
    }

    suspend fun removeFromWatchHistory(videoId: String) {
        videoDao.deleteWatchHistoryById(videoId)
    }

    suspend fun clearWatchHistory() {
        videoDao.clearWatchHistory()
    }

    // Liked Videos
    val likedVideos: Flow<List<Video>> = videoDao.getLikedVideos().map { list ->
        list.map { it.toVideo() }
    }

    suspend fun toggleLikedVideo(video: Video) {
        val isCurrentlyLiked = videoDao.isVideoLiked(video.id)
        if (isCurrentlyLiked) {
            videoDao.deleteLikedVideoById(video.id)
        } else {
            videoDao.insertLikedVideo(video.toLikedVideo())
        }
    }

    fun isVideoLikedFlow(videoId: String): Flow<Boolean> = videoDao.isVideoLikedFlow(videoId)

    // Helper mappings
    private fun Video.toWatchHistory() = WatchHistoryEntity(
        videoId = id,
        title = title,
        channelName = channelName,
        duration = duration,
        views = views,
        publishedAt = publishedAt,
        category = category,
        description = description
    )

    private fun Video.toLikedVideo() = LikedVideoEntity(
        videoId = id,
        title = title,
        channelName = channelName,
        duration = duration,
        views = views,
        publishedAt = publishedAt,
        category = category,
        description = description
    )

    private fun WatchHistoryEntity.toVideo() = Video(
        id = videoId,
        title = title,
        channelName = channelName,
        duration = duration,
        views = views,
        publishedAt = publishedAt,
        category = category,
        description = description
    )

    private fun LikedVideoEntity.toVideo() = Video(
        id = videoId,
        title = title,
        channelName = channelName,
        duration = duration,
        views = views,
        publishedAt = publishedAt,
        category = category,
        description = description
    )
}
