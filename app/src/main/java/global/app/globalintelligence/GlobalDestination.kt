package global.app.globalintelligence

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

@Serializable object Stories
@Serializable object StoriesDetails
@Serializable object Posts
@Serializable object CreatePost
@Serializable object PostProfile
@Serializable object PostDetails
@Serializable object Profile
@Serializable object ProfileSettings
@Serializable object Chat
@Serializable object About
@Serializable object RegistrationLogin

@Serializable data class Follow(val isFollower: Boolean)

sealed class BottomBarDestination<T : Any>(
    val route: T,
    @param:DrawableRes val icon: Int,
    val label: String,
    val title: String = label
) {
    object StoriesTab : BottomBarDestination<Stories>(Stories,R.drawable.home , "Stories", title = "Global Intelligence")
    object PostTab : BottomBarDestination<Posts>(Posts, R.drawable.post, "Posts")
    object ChatTab : BottomBarDestination<Chat>(Chat, R.drawable.chat, "Chat")
    object ProfileTab : BottomBarDestination<Profile>(Profile, R.drawable.user, "Profile")
    object AboutTab : BottomBarDestination<About>(About,R.drawable.about, "About")
}

val bottomNavigationItems = listOf(
    BottomBarDestination.StoriesTab,
    BottomBarDestination.PostTab,
    BottomBarDestination.ChatTab,
    BottomBarDestination.ProfileTab,
    BottomBarDestination.AboutTab
)