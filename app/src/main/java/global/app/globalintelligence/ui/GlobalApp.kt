package global.app.globalintelligence.ui

import android.net.http.SslCertificate.saveState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import coil.compose.AsyncImage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.messaging.FirebaseMessaging
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.BottomBarDestination
import global.app.globalintelligence.CreatePost
import global.app.globalintelligence.CreateReels
import global.app.globalintelligence.Follow
import global.app.globalintelligence.Notification
import global.app.globalintelligence.PostDetails
import global.app.globalintelligence.PostProfile
import global.app.globalintelligence.Posts
import global.app.globalintelligence.Profile
import global.app.globalintelligence.ProfileSettings
import global.app.globalintelligence.R
import global.app.globalintelligence.Reels
import global.app.globalintelligence.RegistrationLogin
import global.app.globalintelligence.Reward
import global.app.globalintelligence.Stories
import global.app.globalintelligence.StoriesDetails
import global.app.globalintelligence.bottomNavigationItems
import global.app.globalintelligence.model.Reel
import global.app.globalintelligence.rememberAppState
import global.app.globalintelligence.ui.screens.ads.RewardScreen
import global.app.globalintelligence.ui.screens.reels.ReelsScreen
import global.app.globalintelligence.ui.screens.followerAndFollowing.FollowItemScreen
import global.app.globalintelligence.ui.screens.followerAndFollowing.FollowViewModel
import global.app.globalintelligence.ui.screens.notification.NotificationScreen
import global.app.globalintelligence.ui.screens.notification.NotificationViewModel
import global.app.globalintelligence.ui.screens.posts.PostDetails
import global.app.globalintelligence.ui.screens.posts.PostProfile
import global.app.globalintelligence.ui.screens.posts.PostScreen
import global.app.globalintelligence.ui.screens.posts.PostViewModel
import global.app.globalintelligence.ui.screens.profile.ProfileLoginRegistrationViewModel
import global.app.globalintelligence.ui.screens.profile.ProfileScreen
import global.app.globalintelligence.ui.screens.profile.RegistrationLoginScreen
import global.app.globalintelligence.ui.screens.reels.ReelsViewModel
import global.app.globalintelligence.ui.screens.stories.StoriesDetailsScreen
import global.app.globalintelligence.ui.screens.stories.StoriesScreen
import global.app.globalintelligence.ui.screens.stories.StoriesViewModel
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalApp(
    contentId: String?,
    type: String?,
    userId: String?
) {

    val currentUser = remember { mutableStateOf(Firebase.auth.currentUser) }



    //var isSettings by rememberSaveable { mutableStateOf(false) }
   // var createNewPost by rememberSaveable { mutableStateOf(false) }
    val appState = rememberAppState()
    val navBackStackEntry by appState.navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination




    val isReels = currentDestination?.hasRoute(Reels::class) == true
   // val isPostProfile = currentDestination?.hasRoute(PostProfile::class) == true
    val showTopBar = appState.showTopBar(currentDestination) && !isReels


    var isBarsVisible by rememberSaveable { mutableStateOf(true) }


    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -5) isBarsVisible = false
                if (available.y > 5) isBarsVisible = true
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(currentDestination) {
        isBarsVisible = true
    }

    var isFriends by rememberSaveable { mutableStateOf(false) }



    val title = remember(currentDestination) {
        bottomNavigationItems.find { item ->
            currentDestination?.hasRoute(item.route::class) == true
        }?.title ?: "Global intelligence"
    }

    val postViewModel: PostViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val storiesViewModel: StoriesViewModel  = viewModel(factory = AppViewModelProvider.Factory)
    val reelViewModel: ReelsViewModel = viewModel(factory = AppViewModelProvider.Factory)

    val profileViewModel: ProfileLoginRegistrationViewModel  = viewModel(factory = AppViewModelProvider.Factory)
    val notificationViewModel: NotificationViewModel  = viewModel(factory = AppViewModelProvider.Factory)
    val userState by profileViewModel.userUiState.collectAsStateWithLifecycle()

    val unreadCount by notificationViewModel.unreadCount.collectAsStateWithLifecycle(initialValue = 0)

    val userUiState by profileViewModel.userUiState.collectAsStateWithLifecycle()

    val startDestination by remember(userUiState.info, userUiState.isLoading) {
        derivedStateOf {
            when {
                userUiState.isLoading -> RegistrationLogin

                currentUser.value == null -> RegistrationLogin

                userUiState.info.username.isBlank() || userUiState.info.fullName.isBlank() || userUiState.info.profileImageUri == null -> ProfileSettings

                else -> Stories
            }
        }
    }

    val isProfileIncomplete = userUiState.info.username.isBlank() || userUiState.info.fullName.isBlank() || userUiState.info.profileImageUri == null
    val showBottomBar = appState.showBottomBar(currentDestination) && !isProfileIncomplete


    LaunchedEffect(contentId, type) {
        if (contentId == null && type == null) return@LaunchedEffect

        if (isProfileIncomplete) {
            appState.navigate(ProfileSettings)
            return@LaunchedEffect
        }
            when (type) {
                "FOLLOW" -> {
                    userId?.let { appState.navigate(PostProfile(userId = it)) }
                }

                "LIKE_REEL", "COMMENT_REEL" -> appState.navigate(Reels(contentId))

                "LIKE_POST", "COMMENT_POST", "NEW_POST" -> appState.navigate(PostDetails(contentId))

                else -> {
                    appState.navigate(Notification)
                }
            }
    }

    LaunchedEffect(currentUser.value?.uid, userUiState.isLoading) {
        val user = currentUser.value
        if (user != null && !userUiState.isLoading) {

            kotlinx.coroutines.delay(1000)
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    profileViewModel.updateFcmToken(token)
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.White,
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        topBar = {
            AnimatedVisibility(
                visible = isBarsVisible && showTopBar,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                MyTopAppBar(
                    title = title,
                    onAdsClicked = { appState.navigate(Reward) }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                AnimatedVisibility(
                    visible = isBarsVisible,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    MyBottomNavigation(
                        currentDestination =  currentDestination,
                        onTabSelected = { appState.navigateToTab(it) },
                        profileImage = userState.info.profileImageUri,
                        bottomNavigationItems,
                        unreadCount
                    )
                }
            }

        }
    ) { innerPadding ->
        NavHost(
            navController = appState.navController,
            startDestination = startDestination,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) },
            modifier = Modifier.padding(innerPadding).fillMaxSize()
        ) {
            composable<RegistrationLogin> {
                RegistrationLoginScreen(
                    navigateToHome = {
                        appState.navigateAndPopUp(Stories)
                    }
                )
            }
            composable<Stories> {
                StoriesScreen(
                    onNavigate = {
                        appState.navigate(StoriesDetails)
                    },
                    viewModel = storiesViewModel
                )
            }
            composable<StoriesDetails> {
                StoriesDetailsScreen(
                    onBackClicked = {
                        appState.popUp()
                    },
                    viewModel = storiesViewModel
                )
            }
            composable<Posts> {
                PostScreen(
                    createNewPost = false,
                    onCreateNewPostBack = {
                        appState.navigate(CreatePost)
                    },
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails())
                    },
                    viewModel = postViewModel
                )
            }
            composable<CreatePost> {
                PostScreen(
                    createNewPost = true,
                    onCreateNewPostBack = {
                        appState.popUp()
                    },
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails())
                    },
                    viewModel = postViewModel
                )
            }
            composable<PostProfile>(
                deepLinks = listOf(navDeepLink<PostProfile>(basePath = "https://globalintelligence.app/profile"))
            ) { backstackEntry ->

                val profileRoute: PostProfile = backstackEntry.toRoute()
                LaunchedEffect(profileRoute.userId) {
                    profileRoute.userId?.let {  id ->
                        postViewModel.fetchUserProfile(id)
                    }
                }
                PostProfile(
                    viewModel = postViewModel,
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails())
                    },
                    onBackClicked = {
                        appState.popUp()
                    },
                    onEditProfileClicked = {
                        appState.navigate(ProfileSettings)
                    },
                    navigateToReel = {
                        appState.navigate(Reels(it))
                    }
                )
            }
            composable<PostDetails>(
                deepLinks = listOf(navDeepLink<PostDetails>(basePath = "https://globalintelligence.app/posts"))
            ) { backStackEntry ->
                val detailRoute: PostDetails = backStackEntry.toRoute()

                LaunchedEffect(detailRoute.postId) {
                    detailRoute.postId?.let {  id ->
                        postViewModel.setCommentId(id)
                    }
                }
                PostDetails(
                    viewModel = postViewModel,
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    onBackClicked = {
                        appState.popUp()
                    }
                )
            }
            composable<Follow>(
               // deepLinks = listOf(navDeepLink<PostDetails>(basePath = "https://globalintelligence.app/follow"))
            ) { backStackEntry ->
                val followRoute: Follow = backStackEntry.toRoute()

                val followViewModel: FollowViewModel = viewModel(factory = AppViewModelProvider.Factory)

                LaunchedEffect(followRoute) {
                    followViewModel.setInitialType(followRoute.isFollower)
                }
                FollowItemScreen(
                    onUserClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    viewModel = followViewModel,
                    onBackClicked = { appState.popUp() },

                )
            }
            composable<Reels>(
                deepLinks = listOf(
                    navDeepLink<Reels>(basePath = "https://globalintelligence.app/reels")
                )
            ) { backStackEntry ->
                val reelsRoute: Reels = backStackEntry.toRoute()

                LaunchedEffect(reelsRoute.reelId) {
                    reelsRoute.reelId?.let { id ->
                        reelViewModel.loadSpecificReel(id)
                    }
                }
                ReelsScreen(
                    viewModel = reelViewModel,
                    createReel = false,
                    onCreateReel = {
                        appState.navigate(CreateReels)
                    },
                    onImageClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    reelId = reelsRoute.reelId
                )
            }
            composable<CreateReels> {
                ReelsScreen(
                    viewModel = reelViewModel,
                    createReel = true,
                    onUploadSuccess = { appState.popUp() },
                    onBack = { appState.popUp() }
                )
            }
            composable<Profile> {
                ProfileScreen(
                    isSettings = false,
                    onSettingClicked = {
                        appState.navigate(ProfileSettings)
                    },
                    onLogoutClicked = {
                        appState.navigateAndPopUp(RegistrationLogin)
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails())
                    },
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    navigateToReel = {
                        appState.navigate(Reels(it))
                    },
                    navigateToFollow = { bool ->
                        appState.navigate(Follow(isFollower = bool))
                    }
                )
            }
            composable<ProfileSettings> {
                ProfileScreen(
                    isSettings = true,
                    onSettingClicked = {
                        appState.popUp()
                    },
                    onLogoutClicked = {
                        appState.navigateAndPopUp(RegistrationLogin)
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails())
                    },
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile())
                    },
                    navigateToFollow = { appState.navigate(Follow(isFollower = it)) }
                )
            }
            composable<Notification> {
                NotificationScreen(
                    viewModel = notificationViewModel,
                    navigateTo = { contentId, userId, type ->
                        when(type) {
                            "LIKE_REEL", "COMMENT_REEL" -> appState.navigate(Reels(contentId))
                            "LIKE_POST", "COMMENT_POST", "NEW_POST" -> appState.navigate(PostDetails(contentId))
                            "FOLLOW" -> appState.navigate(PostProfile(userId))
                            else -> appState.navigate(Notification)
                        }
                    },
                )
            }

            composable<Reward> {
                RewardScreen(popUp = { appState.popUp() })
            }

        }
    }

}

@Composable
fun MyTopAppBar(
    title: String,
    onAdsClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.Blue,
                shape = MaterialTheme.shapes.extraSmall,
            ) {
                Text(
                    text = " Gl ",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onAdsClicked
            ) {
                Icon(
                    painterResource(R.drawable.ads),
                    contentDescription = stringResource(R.string.ads),
                    tint = Color.Blue,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun MyBottomNavigation(
    currentDestination: NavDestination?,
    onTabSelected: (Any) -> Unit,
    profileImage: String?,
    bottomBarItems: List<BottomBarDestination<out Any>>,
    unreadNotificationCount: Int
) {
    Surface(
        color = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.navigationBars)
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomBarItems.forEach { items ->
                val isSelected = currentDestination?.hasRoute(items.route::class) ?: false

                val isReels = items.route is Reels

                val isProfile = items.route is Profile
                val isNotificationTab = items.route is Notification

                if (isReels) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(50.dp)
                            .clip(CircleShape)
                            .background(gradient)
                            .clickable {onTabSelected(items.route)}
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = Color.White.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            painter = painterResource(items.icon),
                            contentDescription = items.label,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabSelected(items.route) }
                        )
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isProfile && profileImage != null) {
                            AsyncImage(
                                model = profileImage,
                                contentDescription = items.label,
                                placeholder = painterResource(R.drawable.loading),
                                error = painterResource(R.drawable.user),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(28.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) Color.Blue else Color.Transparent,
                                        shape = CircleShape
                                    )
                            )
                        } else {
                            BadgedBox(
                                badge = {
                                    if (isNotificationTab && unreadNotificationCount > 0) {
                                        Badge(
                                            containerColor = Color.Red,
                                            contentColor = Color.White
                                        ) {
                                            if (unreadNotificationCount < 10) Text(unreadNotificationCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(items.icon),
                                    contentDescription = items.label,
                                    tint = if (isSelected) Color.Blue else Color.Black,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                        }

                    }
                }
            }

        }
    }
}

