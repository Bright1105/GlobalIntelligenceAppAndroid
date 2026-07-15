package global.app.globalintelligence.ui.screens.reels

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.google.firebase.firestore.DocumentSnapshot
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.model.Reel
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import java.io.File
import java.io.FileOutputStream

data class ReelState(
    val videoUri: Uri? = null,
    val thumbUri: Uri? = null,
    val caption: String = "",
    val error: String? = null,
    val isProcessing: Boolean = false,
    val isLoading: Boolean = false,

    val isFollowing: Boolean = false,
    val commentText: String = "",
    val isCommenting: Boolean = false,
    val replyingToCommentId: String? = null,
    val reelId: String = "",

    val userReply: String = "",
    val replyingToUsername: String? = null,
    val profilePic: String? = null
)

class ReelsViewModel(
    private val accountService: AccountService,
    application: Application
) : AndroidViewModel(application) {


    private val _uiState = MutableStateFlow(ReelState())
    val uiState = _uiState.asStateFlow()

    var isMuted = mutableStateOf(false)
        private set

    var reelState = mutableStateOf(PaginationState<Reel>())
        private set

    var commentState = mutableStateOf(PaginationState<Comment>())
        private set

    var isPlayerPlaying by mutableStateOf(false)

    var isPlayerBuffering by mutableStateOf(true)

    val currentUserId = accountService.currentUser?.uid ?: ""


    // SINGLE PLAYER INSTANCE (Reused across all reels)
    private val _videoPlayer = ExoPlayer.Builder(getApplication()).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
    }
    val videoPlayer = _videoPlayer


    fun onCaptionChanged(
        text: String
    ) {
        _uiState.update { it.copy(
            caption = text
        ) }
    }

    fun onCommentChanged(text: String) {
        _uiState.update { it.copy(
            commentText = text
        ) }
    }

    fun onUserReply(text: String) {
        _uiState.update { it.copy(
            userReply = text
        ) }
    }

    fun uploadVideo(onSuccess: () -> Unit) {
        if (_uiState.value.videoUri == null) {
            _uiState.value =_uiState.value.copy(error = "Please select a video")
            return
        }
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            when (val result = accountService.uploadReel(videoUri = _uiState.value.videoUri!!, thumbnail = _uiState.value.thumbUri!!, caption = _uiState.value.caption)) {
                is AuthResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null,
                        caption = "",
                        videoUri = null
                    )
                    onSuccess()
                }

                is AuthResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.message
                    )
                }

            }
        }
    }

    fun processSelectedVideo(uri: Uri) {
        _uiState.value = _uiState.value.copy( videoUri = null, thumbUri = null, error = null, isProcessing = true )

        viewModelScope.launch(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(getApplication(), uri)

                // duration check
                val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                val durationMs = durationStr?.toLong() ?: 0L

                if (durationMs > 60500) {
                    _uiState.value = _uiState.value.copy(
                        error = "Video is too lone. Please select a clip under 60 seconds.",
                        isProcessing = false
                    )
                    return@launch
                }

                // extract thumbail
                val bitmap = retriever.getFrameAtTime(1000000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)

                if (bitmap != null) {
                    val thumbUri = saveBitmapToCache(bitmap)

                    withContext(Dispatchers.Main) {
                        _uiState.value = _uiState.value.copy(
                            videoUri = uri,
                            thumbUri = thumbUri,
                            isProcessing = false,
                            error = null
                        )
                    }

                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Processing failed", isProcessing = false)
            } finally {
                retriever.release()
            }
        }
    }

    private fun saveBitmapToCache(bitmap: Bitmap): Uri {
        val imageFolder = File(getApplication<Application>().cacheDir, "reels_thumbs")
        imageFolder.mkdirs()
        val file = File(imageFolder, "thumb_${System.currentTimeMillis()}.jpg")

        val stream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        stream.flush()
        stream.close()

        return Uri.fromFile(file)
    }


    private val reelPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { loading, initial ->
            reelState.value = reelState.value.copy(isLoading = loading, isInitialLoading = initial)
        },
        onRequest = { lastDoc -> accountService.getReelsPaginated(10, lastDoc) },
        getNextKey = { it.lastOrNull()?.second },
        onError = {},
        onSuccess = { pairs, _ ->
            reelState.value = reelState.value.copy(
                items = reelState.value.items + pairs.map { it.first },
                endReached = pairs.isEmpty()
            )
        }
    )

    private val commentPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { isLoading, isInitial ->
            commentState.value = commentState.value.copy(isLoading = isLoading, isInitialLoading = isInitial)},
        onRequest = { lastDoc ->
            val commentPostId = _uiState.value.reelId
            if (commentPostId.isBlank()) {
                Result.success(emptyList())
            } else {
                accountService.getCommentPaginated(
                    postId = commentPostId,
                    pageSize = 10,
                    lastDocument = lastDoc
                )
            }
        },
        getNextKey = { results -> results.lastOrNull()?.second },
        onError = { commentState.value = commentState.value.copy(error = it?.localizedMessage) },
        onSuccess = { newPairs, _ ->
            commentState.value = commentState.value.copy(
                items = commentState.value.items + newPairs.map { it.first },
                endReached = newPairs.isEmpty(),
                error = null
            )
        }
    )


    fun setCommentId(reelId: String) {
        _uiState.update { it.copy(reelId = reelId) }


        viewModelScope.launch {
            val profile = accountService.getUserProfile()

            withContext(Dispatchers.Main) {
                _uiState.update { it.copy(profilePic = profile.info.profileImageUri) }
            }
        }

        commentState.value = PaginationState()
        commentPaginator.reset()
        loadNextComment()
    }
    fun refreshReels() {
        reelPaginator.reset()

        reelState.value = PaginationState()

        _videoPlayer.stop()

        loadNextReels()
    }

    fun toggleMute() {
        isMuted.value = !isMuted.value
        _videoPlayer.volume = if (isMuted.value) 0f else 1f
    }

    fun playVideo(url: String) {
       // isPlayerBuffering = true

        _videoPlayer.stop()
        _videoPlayer.clearMediaItems()

        val mediaItem = MediaItem.fromUri(url)
        videoPlayer.setMediaItem(mediaItem)
        videoPlayer.prepare()
        videoPlayer.playWhenReady = true
    }


    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            isPlayerPlaying = isPlaying
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            isPlayerBuffering = playbackState == Player.STATE_BUFFERING
                    || playbackState == Player.STATE_IDLE
        }
    }



    fun loadNextComment() {
        if (commentState.value.isLoading || commentState.value.endReached) return
        viewModelScope.launch {
            commentPaginator.loadNextItems()
        }
    }
    fun loadNextReels() {
        if (reelState.value.isLoading || reelState.value.endReached) return
        viewModelScope.launch {
            reelPaginator.loadNextItems()
        }
    }

    init {
        videoPlayer.addListener(playerListener)
        loadNextReels()
    }

    fun togglePlayPause() {
        if (videoPlayer.isPlaying) videoPlayer.pause()
        else videoPlayer.play()
    }

    fun onLikeClick(reelId: String) {
        val oldItems = reelState.value.items
        val updatedItems = oldItems.map { reel ->
            if (reel.reelId == reelId) {
                val isLiked = reel.likedBy.contains(currentUserId)
                reel.copy(
                    likedBy = if (isLiked) reel.likedBy - currentUserId else reel.likedBy + currentUserId,
                    likesCount = if (isLiked) reel.likesCount - 1 else reel.likesCount + 1
                )
            } else reel
        }
        reelState.value = reelState.value.copy(items = updatedItems)

        viewModelScope.launch {
            if (accountService.toggleReelLike(reelId) is AuthResult.Error) {
                reelState.value = reelState.value.copy(items = oldItems)
            }
        }
    }


    fun onFollowClick(targetUserId: String) {
        val oldItems = reelState.value.items
        val updatedItems = oldItems.map { reel ->
            if (reel.userId == targetUserId) {
                val isFollowed = reel.followBy.contains(currentUserId)
                reel.copy(
                    followBy = if (isFollowed) reel.followBy - currentUserId else reel.followBy + currentUserId
                )
            } else reel
        }
        reelState.value = reelState.value.copy(items = updatedItems)

        viewModelScope.launch {
            if (accountService.toggleFollow(targetUserId) is AuthResult.Error) {
                reelState.value = reelState.value.copy(items = oldItems)
            }
        }
    }


    fun sendComment(reelId: String) {
        val text = _uiState.value.commentText
        val state = _uiState.value
        if (text.isBlank()) return

        _uiState.update { it.copy(isCommenting = true) }

        viewModelScope.launch {
            when (val result = accountService.addCommentReel(reelId, text, state.replyingToCommentId ?: "")) {
                is AuthResult.Success -> {

                    val profile = accountService.getUserProfile()

                    withContext(Dispatchers.Main) {
                        updateLocalReel(reelId) { it.copy(commentCount = it.commentCount + 1)}


                        val newComment = Comment(
                            commentId = "temp_$${System.currentTimeMillis()}",
                            postId = reelId,
                            userId = currentUserId,
                            userName = profile.info.username,
                            userProfilePic = profile.info.profileImageUri,
                            text = text,
                            timestamp = System.currentTimeMillis()
                        )
                        commentState.value = commentState.value.copy(
                            items = listOf(newComment) + commentState.value.items
                        )
                        _uiState.update { it.copy(commentText = "", isCommenting = false) }
                    }

                }

                is AuthResult.Error -> {
                    _uiState.update { it.copy(error = result.message, isCommenting = false) }
                }
            }
        }
    }

    fun sendReply(reelId: String, parentCommentId: String, username: String) {
        val text = uiState.value.userReply
        if (text.isBlank()) return

        val finalText = "@$username --> $text"

        viewModelScope.launch {
            _uiState.update { it.copy(isCommenting = true) }

            when (val result = accountService.addCommentReel(reelId, finalText, parentCommentId)) {
                is AuthResult.Success -> {
                    val profile = accountService.getUserProfile()

                    withContext(Dispatchers.Main) {
                        updateLocalReel(reelId) { it.copy(commentCount = it.commentCount + 1)}

                        val newComment = Comment(
                            commentId = "temp_${System.currentTimeMillis()}",
                            postId = reelId,
                            userId = currentUserId,
                            userName = profile.info.username,
                            userProfilePic = profile.info.profileImageUri,
                            text = text,
                            timestamp = System.currentTimeMillis()
                        )
                        commentState.value = commentState.value.copy(
                            items = listOf(newComment) + commentState.value.items
                        )
                        _uiState.update { it.copy(
                            userReply = "",
                            isCommenting = false,
                        )}
                    }

                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(error = result.message, isCommenting = false) }
                }
            }
        }
    }



    fun toggleCommentLike(commentId: String) {
        val userId = currentUserId

        updateLocalComment(commentId) { reel ->
            val isLiked = reel.likedBy.contains(userId)
            reel.copy(
                likedBy = if (isLiked) reel.likedBy - userId else reel.likedBy + userId,
                likesCount = if (isLiked) (reel.likesCount - 1).coerceAtLeast(0) else reel.likesCount + 1
            )
        }
        viewModelScope.launch {
            val result = accountService.toggleCommentLike(commentId)

            if (result is AuthResult.Error) {
                updateLocalComment(commentId) { reel ->
                    val isLiked = reel.likedBy.contains(userId)
                    reel.copy(
                        likedBy = if (isLiked) reel.likedBy - userId else reel.likedBy + userId,
                        likesCount = if (isLiked) (reel.likesCount - 1).coerceAtLeast(0) else reel.likesCount + 1
                    )
                }
                _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun onReplyClicked(commentId: String, userName: String) {
        if (_uiState.value.replyingToCommentId == commentId) {
            onCancelReply()
        }
        _uiState.update { it.copy(replyingToCommentId = commentId, replyingToUsername = userName) }
    }

    fun onCancelReply() {
        _uiState.update { it.copy(replyingToCommentId = null, replyingToUsername = null) }
    }


    private fun updateLocalReel(reelId: String, update: (Reel) -> Reel) {
        reelState.value = reelState.value.copy(
            items = reelState.value.items.map { if (it.reelId == reelId) update(it) else it }
        )
    }

    private fun updateLocalComment(commentId: String, update: (Comment) -> Comment) {
        commentState.value = commentState.value.copy(
            items = commentState.value.items.map { if (it.commentId == commentId) update(it) else it }
        )
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun loadSpecificReel(reelId: String) {
        val currentItems = reelState.value.items
        if (currentItems.firstOrNull()?.reelId == reelId) return

       val existingReel = currentItems.find { it.reelId == reelId }

        if (existingReel != null) {
            val otherItems = currentItems.filter { it.reelId != reelId }
            reelState.value = reelState.value.copy(
                items = listOf(existingReel) + otherItems
            )
        } else {
            viewModelScope.launch {
                val reel = accountService.getReelById(reelId)
                reel?.let { reel ->
                    reelState.value = reelState.value.copy(
                        items = listOf(reel) + currentItems
                    )
                }
            }
        }

    }

    override fun onCleared() {
        videoPlayer.removeListener(playerListener)
        videoPlayer.release()
        super.onCleared()

    }
}