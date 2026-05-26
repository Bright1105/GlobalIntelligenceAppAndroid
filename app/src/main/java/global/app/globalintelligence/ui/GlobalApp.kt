package global.app.globalintelligence.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import global.app.globalintelligence.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import global.app.globalintelligence.About
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.BottomBarDestination
import global.app.globalintelligence.Chat
import global.app.globalintelligence.PostDetails
import global.app.globalintelligence.PostProfile
import global.app.globalintelligence.Posts
import global.app.globalintelligence.Profile
import global.app.globalintelligence.RegistrationLogin
import global.app.globalintelligence.Stories
import global.app.globalintelligence.StoriesDetails
import global.app.globalintelligence.bottomNavigationItems
import global.app.globalintelligence.rememberAppState
import global.app.globalintelligence.ui.screens.about.AboutScreen
import global.app.globalintelligence.ui.screens.chat.ChatScreen
import global.app.globalintelligence.ui.screens.posts.PostDetails
import global.app.globalintelligence.ui.screens.posts.PostProfile
import global.app.globalintelligence.ui.screens.posts.PostScreen
import global.app.globalintelligence.ui.screens.posts.PostViewModel
import global.app.globalintelligence.ui.screens.profile.ProfileScreen
import global.app.globalintelligence.ui.screens.profile.RegistrationLoginScreen
import global.app.globalintelligence.ui.screens.stories.StoriesDetailsScreen
import global.app.globalintelligence.ui.screens.stories.StoriesScreen
import global.app.globalintelligence.ui.screens.stories.StoriesViewModel
import global.app.globalintelligence.ui.theme.AppDimens
import global.app.globalintelligence.ui.theme.gradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalApp() {

    var isSettings by rememberSaveable { mutableStateOf(false) }
    var createNewPost by rememberSaveable { mutableStateOf(false) }
    val appState = rememberAppState()
    val navBackStackEntry by appState.navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var isBarsVisible by rememberSaveable { mutableStateOf(true) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -1) isBarsVisible = false
                if (available.y > 1) isBarsVisible = true
                return Offset.Zero
            }
        }
    }

    val showTopAndBottomBar = currentDestination?.let { destination ->
        destination.hasRoute<Stories>() || if (createNewPost) false else destination.hasRoute<Posts>() || destination.hasRoute<Chat>() || destination.hasRoute<About>()
                || if (isSettings) false else destination.hasRoute<Profile>()
    } ?: false

    val currentUser = remember { mutableStateOf(Firebase.auth.currentUser) }

    val startDestination by remember(currentUser.value) {
        derivedStateOf {
            if (currentUser.value?.isEmailVerified == true) Stories else RegistrationLogin
        }
    }

    val storiesViewModel: StoriesViewModel  = viewModel(factory = AppViewModelProvider.Factory)
    val postViewModel: PostViewModel = viewModel(factory = AppViewModelProvider.Factory)
    Scaffold(
        containerColor = Color.White,
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        topBar = {
            if (showTopAndBottomBar) {
                val title = when {
                    currentDestination.hasRoute<Stories>() -> "Global Intelligence"
                    currentDestination.hasRoute<Posts>() -> "Posts"
                    currentDestination.hasRoute<Profile>() -> "Profile"
                    else -> "About"
                }
                AnimatedVisibility(
                    visible = isBarsVisible,
                    enter = slideInVertically(initialOffsetY = { -it }),
                    exit = slideOutVertically(targetOffsetY = { -it })
                ) {
                    MyTopAppBar(
                        title = title
                    )
                }
            }
        },
        bottomBar = {
            if (showTopAndBottomBar && !isSettings) {
                AnimatedVisibility(
                    visible = isBarsVisible,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it })
                ) {
                    MyBottomNavigation(
                        currentDestination =  currentDestination,
                        onTabSelected = { appState.navigateToTab(it) },
                        bottomNavigationItems
                    )
                }
            }

        }
    ) { innerPadding ->
        NavHost(
            navController = appState.navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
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
                    createNewPost = createNewPost,
                    onCreateNewPostBack = {
                        createNewPost = !createNewPost
                    },
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile)
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails)
                    },
                    viewModel = postViewModel
                )
            }
            composable<PostProfile> {
                PostProfile(
                    viewModel = postViewModel,
                    onBackClicked = {
                        appState.popUp()
                    }
                )
            }
            composable<PostDetails> {
                PostDetails(
                    viewModel = postViewModel,
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile)
                    },
                    onBackClicked = {
                        appState.popUp()
                    }
                )
            }
            composable<Chat> {
                ChatScreen()
            }
            composable<Profile> {
                ProfileScreen(
                    isSettings = isSettings,
                    onSettingClicked = {
                        isSettings = !isSettings
                    },
                    onLogoutClicked = {
                        appState.navigateAndPopUp(RegistrationLogin)
                    },
                    onPostClicked = { post, user ->
                        postViewModel.fetchUserPost(postId = post, userId = user)
                        appState.navigate(PostDetails)
                    },
                    onProfileClicked = {
                        postViewModel.fetchUserProfile(it)
                        appState.navigate(PostProfile)
                    }
                )
            }
            composable<About> {
                AboutScreen()
            }

        }
    }

}

@Composable
fun MyTopAppBar(
    title: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        tonalElevation = AppDimens.cardElevation,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.Blue,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = " Gl ",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                Spacer(Modifier.width(AppDimens.paddingMedium))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MyBottomNavigation(
    currentDestination: NavDestination?,
    onTabSelected: (Any) -> Unit,
    bottomBarItems: List<BottomBarDestination<out Any>>
) {
    Column(
        Modifier.background(Color.White)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Row(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth()
            ,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            bottomBarItems.forEach { items ->
                val isSelected = currentDestination?.hasRoute(items.route::class) ?: false

                val isSpecial = items.route is Chat
                if (isSpecial) {
                    Surface(
                        color = if (isSelected) Color.Blue else Color.Blue.copy(0.1f),
                        shape = CircleShape,
                        tonalElevation = 4.dp,
                        modifier = Modifier
                            .clickable { onTabSelected(items.route) }
                            .size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(items.icon),
                                contentDescription = items.label,
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.clickable(
                            onClick = { onTabSelected(items.route) }
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painter = painterResource(items.icon),
                            contentDescription = items.label,
                            tint = if (isSelected) Color.Blue else Color.Black,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.padding(5.dp))
                        Text(
                            text = items.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.Blue else Color.Black
                        )
                    }
                }
            }

        }
    }
}

