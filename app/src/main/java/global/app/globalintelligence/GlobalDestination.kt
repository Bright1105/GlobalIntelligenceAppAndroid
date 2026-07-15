package global.app.globalintelligence

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

@Serializable object Stories
@Serializable object StoriesDetails
@Serializable object Posts
@Serializable object CreatePost
@Serializable data class PostProfile(val userId: String? = null)
@Serializable data class PostDetails(val postId: String? = null)
@Serializable object Profile
@Serializable object ProfileSettings
@Serializable data class Reels(val reelId: String? = null)

@Serializable object CreateReels
@Serializable object Notification
@Serializable object RegistrationLogin

@Serializable data class Follow(val isFollower: Boolean)
@Serializable object Reward
sealed class BottomBarDestination<T : Any>(
    val route: T,
    @param:DrawableRes val icon: Int,
    val label: String,
    val title: String = label
) {
    object StoriesTab : BottomBarDestination<Stories>(Stories,R.drawable.home , "Stories", title = "Global Intelligence")
    object PostTab : BottomBarDestination<Posts>(Posts, R.drawable.post, "Posts")
    object ReelsTab : BottomBarDestination<Reels>(Reels(), R.drawable.play, "Reels")
    object NotificationTab : BottomBarDestination<Notification>(Notification,R.drawable.bell, "Notification")
    object ProfileTab : BottomBarDestination<Profile>(Profile, R.drawable.user, "Profile")
}

val bottomNavigationItems = listOf(
    BottomBarDestination.StoriesTab,
    BottomBarDestination.PostTab,
    BottomBarDestination.ReelsTab,
    BottomBarDestination.NotificationTab,
    BottomBarDestination.ProfileTab
)