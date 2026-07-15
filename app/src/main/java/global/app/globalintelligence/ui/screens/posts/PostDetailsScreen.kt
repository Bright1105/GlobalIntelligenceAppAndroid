package global.app.globalintelligence.ui.screens.posts

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import global.app.globalintelligence.AppViewModelProvider
import global.app.globalintelligence.R
import global.app.globalintelligence.ui.screens.common.GlobalTranslate
import global.app.globalintelligence.ui.screens.profile.GlobalTextField
import global.app.globalintelligence.ui.theme.AppDimens


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetails(
    viewModel: PostViewModel,
    onBackClicked: () -> Unit,
    onProfileClicked: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val postById by viewModel.postById.collectAsStateWithLifecycle()

    val commentState = viewModel.commentState.value
    val lazyListState = rememberLazyListState()

    val shouldLoadMoreComment = remember {
        derivedStateOf {
            val totalItems = lazyListState.layoutInfo.totalItemsCount
            val lastVisibleItem = lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisibleItem >= totalItems - 2 && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMoreComment.value) {
        if (shouldLoadMoreComment.value && !commentState.isLoading && !commentState.endReached) {
            viewModel.loadNextComment()
        }
    }

    val topLevelComments = remember(commentState.items) { commentState.items.filter { it.parentCommentId.isNullOrEmpty() }}


    val milkWhite = Color(0xFFF0F2F5)
    Scaffold(
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    modifier = Modifier.fillMaxWidth(),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Text(
                            text = stringResource(R.string.post),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClicked,
                            modifier = Modifier
                                .size(30.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.back),
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
                HorizontalDivider(
                    color = Color.Black.copy(0.1f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    ) { innerPadding ->
        if (!uiState.fetchingUserPost && !uiState.fetchingUserProfile) {
            LazyColumn (
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                item {
                    Spacer(Modifier.padding(AppDimens.paddingSmall))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppDimens.paddingMedium)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onProfileClicked(uiState.postById.userId) }
                    ) {
                        AsyncImage(
                            model = uiState.userBasicInfo.profileImageUri,
                            contentDescription = null,
                            placeholder = painterResource(R.drawable.loading),
                            error = painterResource(R.drawable.networkerror),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color.LightGray, CircleShape)
                        )
                        Spacer(Modifier.width(AppDimens.paddingMedium))
                        Column(
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = uiState.userBasicInfo.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.Black
                            )
                            Text(
                                text = "@${uiState.userBasicInfo.username}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.Gray
                            )
                        }
                    }
                    HorizontalDivider(
                        color = milkWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = AppDimens.paddingSmall,
                                horizontal = AppDimens.paddingMedium
                            )
                    )
                }
                item {
                    GlobalTranslate(
                        languages = uiState.availableLanguages,
                        isOpen = {
                            viewModel.loadLanguages()
                            viewModel.clearOnlyCurrentTranslation()
                        },
                        onTranslate = { source, target ->
                            viewModel.translateText(
                                postId = postById.postId,
                                text = postById.content,
                                targetName = target.name,
                                targetCode = target.code,
                                sourceName = source?.name,
                            )
                        },
                        loadLanguage = uiState.loadLanguages,
                        translating = uiState.translationLoading,
                        isPreviousTranslationAllowed = uiState.previousTranslations.isNotEmpty(),
                        history = uiState.previousTranslations,
                        currentTranslation = uiState.currentTranslation,
                        onClearAll = {
                            viewModel.clearAllMyTranslations(postById.postId)
                        },
                        onChipClick = {
                            viewModel.updateCurrentTranslation(it)
                        },
                        onTranslateAnother = { viewModel.clearCurrentTranslation() },
                        clearing = uiState.clearingTranslations
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = postById.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black,
                        textAlign = TextAlign.Justify,
                        modifier = Modifier.padding(horizontal = AppDimens.paddingMedium)
                    )
                    if (!postById.imageUrl.isNullOrEmpty()) {
                        Spacer(Modifier.padding(AppDimens.paddingSmall))
                        AsyncImage(
                            model = postById.imageUrl,
                            contentDescription = null,
                            placeholder = painterResource(R.drawable.loading_img),
                            error = painterResource(R.drawable.networkerror),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                        )
                    }
                    Spacer(Modifier.height(AppDimens.paddingMedium))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppDimens.paddingMedium)
                    ) {
                        Surface(
                            color = Color.Blue.copy(alpha = 0.2f),
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Text(
                                text = postById.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Blue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(AppDimens.paddingMedium))
                        Text(
                            text = formateTimeStamp(postById.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }

                item {
                    HorizontalDivider(
                        color = milkWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = AppDimens.paddingSmall,
                                horizontal = AppDimens.paddingMedium
                            )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ProfileStatItem(postById.likesCount, stringResource(R.string.likes), onClick = {})
                        ProfileStatItem(postById.commentsCount, stringResource(R.string.comments), onClick = {})
                        ProfileStatItem(postById.reshareCount, stringResource(R.string.reposts), onClick = {})
                    }
                    HorizontalDivider(
                        color = milkWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = AppDimens.paddingSmall,
                                horizontal = AppDimens.paddingMedium
                            )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PostLikeAndRepost(
                            icon = if (postById.likedBy.contains(viewModel.currentUserId)) R.drawable.heartr else R.drawable.heart,
                            label = R.string.favourite,
                            color = if (postById.likedBy.contains(viewModel.currentUserId)) Color.Red else Color.Black,
                            onClicked = { viewModel.toggleLike(postById.postId) },
                        )
                        PostLikeAndRepost(
                            icon = R.drawable.arrows,
                            label = R.string.repost,
                            onClicked = {},
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(AppDimens.paddingLarge))
                    Text(
                        text = stringResource(R.string.comments),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = AppDimens.paddingMedium)
                    )
                    HorizontalDivider(
                        color = milkWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                vertical = AppDimens.paddingSmall,
                                horizontal = AppDimens.paddingMedium
                            )
                    )
                    PostComment(
                        image = uiState.currentUserProfilePic,
                        value = uiState.commentText,
                        onValueChanged = {
                            viewModel.onCommentTextChanged(it)
                        },
                        onSendClicked = {
                            viewModel.sendComment(postId = postById.postId)
                        },
                        isLoading = uiState.isCommenting
                    )
                }
                if (commentState.isInitialLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = Color.Blue,
                                modifier = Modifier.size(AppDimens.iconMedium)
                            )
                        }
                    }

                } else if (commentState.items.isEmpty()) {
                    item {
                        EmptyPostsState(message = stringResource(R.string.no_comments_yet), "")
                    }
                } else {
                    items(topLevelComments, key = {it.commentId}) { parent ->

                        CommentItem(
                            comment = parent,
                            onReplyClick = { commentId, username ->
                                viewModel.onReplyClicked(commentId = commentId, userName = username)
                            },
                            onLikeClick = { viewModel.toggleCommentLike(it)},
                            currentUserId = viewModel.currentUserId,
                            showReplyButton = true,
                            onImageClick = { onProfileClicked(uiState.selectedImage) },
                            isReplying = uiState.replyingToCommentId == parent.commentId,
                            userComment = uiState.userReply,
                            userCommentChanged = { viewModel.onUserReplyChanged(it) },
                            onSendClicked = { commentId, username ->
                                viewModel.sendReply(
                                    postId = uiState.selectedPostId,
                                    parentCommentId = commentId,
                                    username = username
                                )
                            },
                            isLoading = uiState.isLoading,
                            onCancelReply = { viewModel.onCancelReply() },
                            replyToUsername = parent.userName
                        )

                        val replies = commentState.items.filter { it.parentCommentId == parent.commentId }


                        replies.forEach { reply ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(start = 48.dp)
                            ) {
                                CommentItem(
                                    comment = reply,
                                    onReplyClick = { commentId, username ->
                                        viewModel.onReplyClicked(commentId = commentId, userName = username)
                                    },
                                    onLikeClick = { viewModel.toggleCommentLike(it)},
                                    currentUserId = viewModel.currentUserId,
                                    showReplyButton = false,
                                    onImageClick = { onProfileClicked(uiState.selectedImage) },
                                    isReplying = uiState.replyingToCommentId == reply.commentId,
                                    userComment = uiState.userReply,
                                    userCommentChanged = { viewModel.onUserReplyChanged(it) },
                                    onSendClicked = { commentId, username ->
                                        viewModel.sendReply(
                                            postId = uiState.selectedPostId,
                                            parentCommentId = commentId,
                                            username = username
                                        )
                                    },
                                    isLoading = uiState.isLoading,
                                    onCancelReply = { viewModel.onCancelReply() },
                                    replyToUsername = reply.userName,
                                    imageSize = 35.dp,
                                    startDp = 30.dp
                                )
                            }
                        }
                    }

                    if (commentState.isLoading) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(24.dp), color = Color.Blue)
                            }
                        }
                    }
                }

            }
        } else {
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = Color.Blue,
                    modifier = Modifier.size(AppDimens.iconMedium)
                )
            }
        }
    }
}

@Composable
private fun PostCommentAndImage(
    commentPic: String?,
    commentName: String,
    commentContent: String,
    commentTime: String
) {
    val milkWhite = Color(0xFFF0F2F5)
    Column {
        HorizontalDivider(
            color = milkWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AppDimens.paddingSmall, horizontal = AppDimens.paddingMedium)
        )
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimens.paddingMedium)

        ) {
            AsyncImage(
                model = commentPic,
                contentDescription = null,
                placeholder = painterResource(R.drawable.loading),
                error = painterResource(R.drawable.networkerror),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(AppDimens.iconLarge)
                    .clip(CircleShape)
                    .border(1.dp, Color.LightGray.copy(0.5f), CircleShape)
            )
            Spacer(Modifier.width(AppDimens.paddingSmall))
            Box(modifier = Modifier.weight(1f)) {
                PostCommentContentAndName(
                    commentContent = commentContent,
                    commentName = commentName,
                    commentTime = commentTime
                )
            }
        }
    }
}

@Composable
fun PostComment(
    image: String?,
    value: String,
    onValueChanged: (String) -> Unit,
    onSendClicked: () -> Unit,
    isLoading: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingSmall, vertical = AppDimens.paddingSmall)

    ) {
        AsyncImage(
            model = image,
            contentDescription = null,
            placeholder = painterResource(R.drawable.loading),
            error = painterResource(R.drawable.networkerror),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(AppDimens.iconLarge)
                .clip(CircleShape)
                .border(1.dp, Color.LightGray, CircleShape)
        )
        Spacer(Modifier.width(AppDimens.paddingSmall))
        GlobalTextField(
            value = value,
            onValueChange = onValueChanged,
            label = stringResource(R.string.addComment),
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Send
            ),
            keyboardActions = KeyboardActions(
                onSend = {
                    if (value.isNotBlank()) onSendClicked()
                }
            ),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(AppDimens.paddingSmall))
        IconButton(
            onClick = onSendClicked,
            enabled = value.isNotBlank() && !isLoading,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Blue,
                disabledContainerColor = Color.Blue.copy(0.3f),
                contentColor = Color.White
            ),
            shape = CircleShape,
            modifier = Modifier.size(40.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(AppDimens.iconSmall)
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.sharepost),
                    contentDescription = stringResource(R.string.send),
                    modifier = Modifier
                        .size(AppDimens.iconSmall)
                )
            }
        }
    }
}

@Composable
private fun PostCommentContentAndName(
    commentContent: String,
    commentName: String,
    commentTime: String
) {

    val milkWhite = Color(0xFFF0F2F5)
    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            colors = CardDefaults.cardColors(containerColor = milkWhite),
            shape = RoundedCornerShape(
                topStart = 4.dp, // Shorter corner near the profile pic
                topEnd = 16.dp,
                bottomEnd = 16.dp,
                bottomStart = 16.dp
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = commentName,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Black,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = commentContent,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black.copy(0.8f),
                    lineHeight = 20.sp
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = commentTime,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun PostLikeAndRepost(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    onClicked: () -> Unit,
    color: Color = Color.Black
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable { onClicked() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = stringResource(label),
            tint = color,
            modifier = Modifier
                .size(AppDimens.iconMedium)
        )
        Spacer(Modifier.width(AppDimens.paddingSmall))
        Text(
            text = stringResource(label),
            color = Color.Black,
            style = MaterialTheme.typography.labelMedium
        )
    }
}