package global.app.globalintelligence.ui.screens.posts

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.R
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.ui.screens.profile.GlobalTextField
import global.app.globalintelligence.ui.screens.stories.StoriesIcon
import global.app.globalintelligence.ui.screens.stories.StoriesTab
import global.app.globalintelligence.ui.theme.AppDimens
import okhttp3.internal.format

enum class PostTab(val title: String, @param:DrawableRes val image: Int) {
    JOKE("Joke", R.drawable.lol),
    News("News", R.drawable.news),
    RIDDLES("Riddles", R.drawable.puzzle),
    ENTERTAINMENT("Entertainment", R.drawable.cinema),
    OTHERS("Others", R.drawable.idea)
}



@Composable
fun PostScreen(
    createNewPost: Boolean,
    onCreateNewPostBack: () -> Unit,
    viewModel: PostViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    val posts by viewModel.posts.collectAsStateWithLifecycle()


    Column(modifier = Modifier.fillMaxSize()) {

        if (createNewPost) {
            CreatePostAppbar(
                onBackClick = onCreateNewPostBack,
                onPostClicked = { viewModel.createPost { onCreateNewPostBack() }},
                viewModel = viewModel
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(AppDimens.paddingMedium)
            ) {
                CreatePostCard(viewModel)
            }
        } else {

            Column {
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = AppDimens.paddingMedium,
                    containerColor = Color.White,
                    divider = {
                        HorizontalDivider(
                            color = Color.Black.copy(0.1f),
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    indicator = {}
                ) {
                    PostTab.entries.forEachIndexed { index, tabs ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = {},
                            text = {
                                StoriesTab(
                                    text = tabs.title,
                                    selected = selectedTab == index,
                                    onClick = {
                                        selectedTab = index
                                    }
                                )
                            },
                            modifier = Modifier.padding(AppDimens.paddingSmall)
                        )
                    }
                }

                Button(
                    onClick = onCreateNewPostBack,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                    elevation = ButtonDefaults.buttonElevation(AppDimens.cardElevation),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall)
                ) {
                    Text(
                        text = stringResource(R.string.createNewPost),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(AppDimens.dp_250),
                    contentPadding = PaddingValues(AppDimens.paddingMedium),
                    horizontalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.paddingSmall),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(posts, key = { it.postId }) { post ->
                        PostCard(
                            posts = post,
                            onPostClicked = {},
                            onProfileClicked = {}
                        )
                    }
                }
            }
        }
    }

}

@Composable
private fun PostCard(
    posts: Post,
    onProfileClicked: () -> Unit,
    onPostClicked: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingMedium, vertical = AppDimens.paddingSmall)
    ) {
        Column(
            modifier = Modifier.padding(AppDimens.paddingMedium)
        ) {
            PostPicAndUser(
                image = posts.userProfilePic ?: "",
                name = posts.userFullName,
                userName = posts.userName,
                onClicked = onProfileClicked
            )
            Spacer(Modifier.height(AppDimens.paddingMedium))
            PostBodyAndStats(
                body = posts.content,
                image = posts.imageUrl,
                other = posts.category,
                onPostClicked = onPostClicked,
                numOfLikes = posts.likesCount,
                numOfComments = posts.commentsCount,
                numOfReposts = posts.reshareCount,
                onLikesClicked = {},
                onCommentsClicked = {},
                onRepostsClicked = {},
                time = formateTimeStamp(posts.timestamp)
            )
        }
    }
}

private fun formateTimeStamp(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "$days days ago"
        hours > 0 -> "$hours hours ago"
        minutes > 0 -> "$minutes minutes ago"
        else -> "Just now"
    }
}

@Composable
private fun PostBodyAndStats(
    body: String,
    image: String?,
    other: String,
    onPostClicked: () -> Unit,
    numOfLikes: Int,
    numOfComments: Int,
    numOfReposts: Int,
    onLikesClicked: () -> Unit,
    onCommentsClicked: () -> Unit,
    onRepostsClicked: () -> Unit,
    time: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onPostClicked)
        ) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Black,
                maxLines = 6
            )
            if (image != null) {
                Spacer(Modifier.padding(AppDimens.paddingSmall))
                AsyncImage(
                    model = image,
                    contentDescription = stringResource(R.string.userPostImage),
                    placeholder = painterResource(R.drawable.loading_img),
                    error = painterResource(R.drawable.ic_connection_error),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }
            Spacer(Modifier.padding(AppDimens.paddingSmall))
            Surface(
                color = Color.Blue.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.extraSmall
            ) {
                Text(
                    text = other,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Blue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.padding(AppDimens.paddingSmall))
        HorizontalDivider(
            color = Color.Black.copy(0.1f),
            thickness = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.paddingSmall)
        ) {
            StoriesIcon(
                icon = R.drawable.heart,
                description = R.string.favourite,
                numOf = if (numOfLikes > 0) numOfLikes.toString() else "",
                onClick = onLikesClicked
            )
            StoriesIcon(
                icon = R.drawable.comment,
                description = R.string.comment,
                numOf = if (numOfComments > 0) numOfComments.toString() else "",
                onClick = onCommentsClicked
            )
            StoriesIcon(
                icon = R.drawable.arrows,
                description = R.string.repost,
                numOf = if (numOfReposts > 0) numOfReposts.toString() else "",
                onClick = onRepostsClicked
            )
        }
        Text(
            text = time,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(Modifier.padding(AppDimens.paddingSmall))
    }
}

@Composable
private fun PostPicAndUser(
    image: String,
    name: String,
    userName: String,
    onClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClicked)
            .padding(AppDimens.paddingSmall)
    ) {
        AsyncImage(
            model = image,
            contentDescription = name,
            placeholder = painterResource(R.drawable.handshake),
            error = painterResource(R.drawable.handshake),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(AppDimens.iconLarge)
                .clip(CircleShape)
        )
        Spacer(Modifier.width(AppDimens.paddingMedium))
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall,
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (userName.startsWith("@")) userName else "@$userName",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
        }
    }
}

/**
 * Create Post
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePostAppbar(
    onBackClick: () -> Unit,
    onPostClicked: () -> Unit,
    viewModel: PostViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CenterAlignedTopAppBar(
        modifier = Modifier.fillMaxWidth(),
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        title = {
            Text(
                text = stringResource(R.string.createPost),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    painter = painterResource(R.drawable.back),
                    contentDescription = stringResource(R.string.back),
                    tint = Color.Black,
                    modifier = Modifier.size(AppDimens.iconMedium)
                )
            }
        },
        actions = {
            Button(
                onClick = onPostClicked,
                enabled = !uiState.isLoading && uiState.post.content.isNotBlank(),
                shape = MaterialTheme.shapes.small,
                contentPadding = PaddingValues(horizontal = AppDimens.paddingMedium),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Blue),
                modifier = Modifier.padding(end = AppDimens.paddingSmall)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.sharepost),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(
                    text = stringResource(R.string.post),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreatePostCard(
    viewModel: PostViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedImageUri by viewModel.selectedImageUri.collectAsStateWithLifecycle()
    var selectedCategory by rememberSaveable { mutableStateOf(PostTab.JOKE) }
    val carouselState = rememberCarouselState { PostTab.entries.size }


    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        viewModel.onImageSelected(uri)
    }

    var expanded by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()


    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(AppDimens.cardElevation),
        modifier = Modifier
            .fillMaxWidth().padding(horizontal = AppDimens.paddingMedium)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = AppDimens.paddingMedium)
        ) {
            Text(
                text = stringResource(R.string.selectCategory),
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = AppDimens.paddingMedium)
            )
            Spacer(Modifier.height(AppDimens.paddingSmall))

            HorizontalMultiBrowseCarousel(
                state = carouselState,
                preferredItemWidth = 110.dp,
                itemSpacing = AppDimens.paddingSmall,
                contentPadding = PaddingValues(horizontal = AppDimens.paddingMedium),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) { index ->
                val tab = PostTab.entries[index]
                val isSelected = selectedCategory == tab

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) Color.Blue else Color.LightGray.copy(alpha = 0.2f),
                    label = "color"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color.Black,
                    label = "textColor"
                )

                Surface(
                    onClick = {
                        selectedCategory = tab
                        if (tab != PostTab.OTHERS) viewModel.onCategoryChanged(tab.title)
                        else viewModel.onCategoryChanged(uiState.newCategoryLabel)
                    },
                    shape = MaterialTheme.shapes.medium,
                    color = containerColor,
                    modifier = Modifier.fillMaxSize().maskClip(MaterialTheme.shapes.medium)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(AppDimens.paddingSmall)
                    ) {
                        Image(
                            painter = painterResource(tab.image),
                            contentDescription = tab.title,
                            modifier = Modifier.size(36.dp),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            AnimatedVisibility(selectedCategory == PostTab.OTHERS) {
                Column {
                    Spacer(Modifier.height(AppDimens.paddingSmall))
                    GlobalTextField(
                        value = uiState.newCategoryLabel,
                        onValueChange = { viewModel.onNewCategoryLabel(it) },
                        label = stringResource(R.string.newCategory),
                        singleLine = true,
                        trailingIcon = {
                            if (uiState.post.newCategory.isNotEmpty()) {
                                IconButton(
                                    onClick = { expanded = true }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.downarrow),
                                        contentDescription = stringResource(R.string.listOfCategory),
                                        tint = Color.Black
                                    )
                                }
                            }
                        },
                        maxLines = 1,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppDimens.paddingMedium)
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        scrollState = scrollState
                    ) {
                        uiState.post.newCategory.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = item,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.Black
                                    )
                                },
                                onClick = {
                                    viewModel.onNewCategoryLabel(item)
                                }
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(AppDimens.paddingLarge))
            CreateField(
                postText = uiState.post.content,
                onPostTextChanged = { viewModel.onContentChanged(it) },
                onImagePicker = {
                    imagePickerLauncher.launch("image/*")
                },
                onRemoveImage = { viewModel.onImageSelected(null) },
                selectedImageUri = selectedImageUri
            )
        }
    }
}

@Composable
private fun CreateField(
    postText: String,
    onPostTextChanged: (String) -> Unit,
    selectedImageUri: Uri?,
    onImagePicker: () -> Unit,
    onRemoveImage: () -> Unit
) {
    val maxChar = 500

    val shape = MaterialTheme.shapes.medium
    val dashedStroke = Stroke(
        width = 4f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingMedium)
    ) {
        Text(
            text = stringResource(R.string.whatIsOnM),
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )
        Spacer(Modifier.height(AppDimens.paddingSmall))
        GlobalTextField(
            value = postText,
            onValueChange = {
                if (it.length <= maxChar) onPostTextChanged(it)
            },
            label = stringResource(R.string.shareSomething),
            singleLine = false,
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimens.dp_300)
        )
        Text(
            text = "${postText.length}/$maxChar",
            style = MaterialTheme.typography.labelSmall,
            color = if (postText.length >= maxChar) Color.Red else Color.LightGray,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
        )
        Spacer(Modifier.height(AppDimens.paddingMedium))
        Text(
            text = stringResource(R.string.addImage),
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )
        Spacer(Modifier.height(AppDimens.paddingSmall))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (selectedImageUri == null) 200.dp else 400.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(Color.LightGray.copy(alpha = 0.1f))
                .drawWithContent {
                    drawContent()
                    if (selectedImageUri == null) {
                        val outline = shape.createOutline(size, layoutDirection, this)
                        drawOutline(
                            outline = outline,
                            color = Color.LightGray,
                            style = dashedStroke
                        )
                    }
                }
                .clickable {
                    onImagePicker()
                },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        painter = painterResource(R.drawable.image),
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(AppDimens.iconLarge)
                    )
                    Spacer(Modifier.height(AppDimens.paddingSmall))
                    Text(
                        text = stringResource(R.string.tabToAddImage),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Gray
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()

                    )

                    IconButton(
                        onClick = onRemoveImage,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(AppDimens.paddingSmall)
                            .background(Color.Red, CircleShape)
                            .size(30.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.cancelr),
                            contentDescription = stringResource(R.string.remove),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(AppDimens.paddingLarge))
    }
}

