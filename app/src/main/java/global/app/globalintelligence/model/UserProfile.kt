package global.app.globalintelligence.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String = "",
    val info: UserBasicInfo = UserBasicInfo(),
    val contact: UserContactInfo = UserContactInfo(),
    val preferences: UserPreferences = UserPreferences(),
    val stats: UserStats = UserStats(),
    val followerIds: List<String> = emptyList(),
    val followingIds: List<String> = emptyList(),
    val activeChatIds: List<String> = emptyList()
)

@Serializable
data class UserBasicInfo(
    val fullName: String = "",
    val username: String = "",
    val bio: String = "",
    val profileImageUri: String? = null,
    val dateJoined: Long = 0L
)

@Serializable
data class UserContactInfo(
    val email: String = "",
    val location: String = "",
    val website: String = "www.https://",
)

@Serializable
data class UserPreferences(
    val isPrivateAccount: Boolean = false,

    val allowNotification: Boolean = true,


    val showActivityStatus: Boolean = true
)

@Serializable
data class UserStats(
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val postsCount: Int = 0,
    val reelsCount: Int = 0
)

@Serializable
data class ChatPreview(
    val chatId: String = "",
    val lastMessage: String = "",
    val timeStamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val otherUser: UserBasicInfo = UserBasicInfo()
)

@Serializable
data class FollowerInfo(
    val userId: String = "",
    val username: String = "",
    val profileImageUri: String? = null,
    val isFollowingBack: Boolean = false
)
