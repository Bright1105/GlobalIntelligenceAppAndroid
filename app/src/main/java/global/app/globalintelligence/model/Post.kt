package global.app.globalintelligence.model

import kotlinx.serialization.Serializable
import okhttp3.internal.http2.ErrorCode
import okio.Source
import java.util.UUID

@Serializable
data class Post(
    val postId: String = "",
    val userId: String = "", // Link to UserProfile.id
    val userName: String = "", // Denormalized for fast display
    val userFullName: String = "",
    val userProfilePic: String? = null, // Denormalized for fast display
    val content: String = "",
    val imageUrl: String? = null,
    val category: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val reshareCount: Int = 0,

    val likedBy: List<String> = emptyList(),
    val resharedBy: List<String> = emptyList(),
    val isReshared: Boolean = false,
    val userTranslations: Map<String, Map<String, Map<String, String>>> = emptyMap()
)

@Serializable
data class PreviousTranslation(
    val id: String = UUID.randomUUID().toString(),
    val sourceLangCode: String = "",
    val targetLangCode: String = "",
    val sourceLangName: String = "",
    val targetLangName: String = "",
    val translatedTitle: String = "",
    val translatedText: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class Comment(
    val commentId: String = "",
    val postId: String = "", // Links the comment to a specific post
    val userId: String = "",
    val parentCommentId: String? = null,
    val userName: String = "",
    val userProfilePic: String? = null,
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likedBy: List<String> = emptyList(),
    val likesCount: Int = 0
)

@Serializable
data class NewCategory(
    val categoryId: String = "",
    val newCategory: String = "",
    val author: String = ""
)