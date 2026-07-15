package global.app.globalintelligence.model

import kotlinx.serialization.Serializable


@Serializable
data class ChatRoom(
    val chatId: String = "",
    val memberIds: List<String> = emptyList(),
    val memberInfo: Map<String, UserBasicInfo> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val unReadCount: Map<String, Int> = emptyMap(),
    val onlineStatus: Map<String, Boolean> = emptyMap()
)


@Serializable
data class FollowerItem(
    val userId: String = "",
    val fullName: String = "",
    val username: String = "",
    val bio: String = "",
    val profileImageUri: String? = null,
    val mutual: Boolean = false,
    val following: Boolean = false
)

@Serializable
data class Message(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUri: String? = null,
    val timeStamp: Long = System.currentTimeMillis(),
    val isSeen: Boolean = false
)