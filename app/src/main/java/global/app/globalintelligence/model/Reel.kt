package global.app.globalintelligence.model

import kotlinx.serialization.Serializable


@Serializable
data class Reel(
    val reelId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userProfilePic: String? = null,
    val videoUrl: String = "",
    val thumbnailUrl: String? = null, // Used as a placeholder while video loads
    val caption: String = "",
    val audioTitle: String = "Original Audio",
    val audioAuthor: String = "",
    val likesCount: Int = 0,
    val commentCount: Int = 0,
    val sharesCount: Int = 0,
    val bookmarksCount: Int = 0,
    val likedBy: List<String> = emptyList(),
    val followBy: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()

)
