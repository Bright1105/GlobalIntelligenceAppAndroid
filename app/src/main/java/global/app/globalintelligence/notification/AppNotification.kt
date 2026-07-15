package global.app.globalintelligence.notification

import global.app.globalintelligence.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import global.app.globalintelligence.GlobalIntelligenceApplication
import global.app.globalintelligence.MainActivity
import global.app.globalintelligence.service.firebase.AccountService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
enum class NotificationType {
    LIKE_POST, LIKE_REEL, COMMENT_POST, COMMENT_REEL, FOLLOW, NEW_POST
}

@Serializable
data class AppNotification(
    val id: String = "",
    val type: NotificationType = NotificationType.LIKE_POST,
    val fromUserId: String = "",
    val fromUserName: String = "",
    val fromUserProfilePic: String? = null,
    val toUserId: String = "",
    val contentId: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

class MyFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        val app = application as GlobalIntelligenceApplication
        val accountService = app.container.accountService

        serviceScope.launch {
            accountService.updateFromToken(token)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: message.data["title"]
        val body = message.notification?.body ?: message.data["body"]
        val type = message.data["type"]
        val userId = message.data["userId"]
        val contentId = message.data["contentId"]

        showNotification(title, body, contentId, type, userId)
    }

    private fun showNotification(title: String?, body: String?, contentId: String?, type: String?, userId: String?) {
        val channelId = "global_notifications"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            channelId,
            "Global Intelligence Alerts",
            NotificationManager.IMPORTANCE_HIGH
        )

        notificationManager.createNotificationChannel(channel)

        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("contentId", contentId)
            putExtra("type", type)
            putExtra("userId", userId)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.bell)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        notificationManager.notify(Random.nextInt(), notification)

    }

}

//if (!isCurrentlyLiked) { // Only notify on Like, not unlike
//        val notification = AppNotification(
//            id = UUID.randomUUID().toString(),
//            type = NotificationType.LIKE,
//            fromUserId = myId,
//            fromUserName = myProfile.info.username,
//            fromUserProfilePic = myProfile.info.profileImageUri,
//            toUserId = targetReelOwnerId,
//            contentId = reelId,
//            text = "liked your reel"
//        )
//        firestore.collection("notifications").document(notification.id).set(notification)
//    }
