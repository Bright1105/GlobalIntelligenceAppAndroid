package global.app.globalintelligence.ui.screens.posts

import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import global.app.globalintelligence.model.AiSuggestState
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.NewCategory
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.model.PreviousTranslation
import global.app.globalintelligence.model.Reel
import global.app.globalintelligence.model.UserBasicInfo
import global.app.globalintelligence.model.UserStats
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import global.app.globalintelligence.service.generate.GenerateService
import global.app.globalintelligence.service.translation.AvailableLanguage
import global.app.globalintelligence.service.translation.TranslationResult
import global.app.globalintelligence.service.translation.TranslationService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.emptyList
import kotlin.collections.plus


data class PostUiState(
    val post: Post = Post(),
    val isFetchingPosts: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val newCategoryLabel: String = "",
    val availableNewCategories: List<NewCategory> = emptyList(),
    val newCategoriesLoading: Boolean = false,
    val savingNewCategory: Boolean = false,

    // fetching user post by id
    val isFetchingUserPosts: Boolean = false,
    val userBasicInfo: UserBasicInfo = UserBasicInfo(),
    val userStats: UserStats = UserStats(),
    val fetchingUserProfile: Boolean = false,

    // fetch user post by id
    val fetchingUserPost: Boolean = false,
    val postById: Post = Post(),

    // comment
    val commentText: String = "",
    val isCommenting: Boolean = false,
    val fetchingComment: Boolean = false,
    val currentUserProfilePic: String? = null,
    val currentUsername: String = "",

    // replay
    val replyingToCommentId: String? = null,
    val replyingToUsername: String? = null,
    val userReply: String = "",

    val selectedImage: String = "",
    val selectedPostId: String = "",


    // following
    val isOwnProfile: Boolean = false,
    val isFollowing: Boolean = false,
    val isMutualFollow: Boolean = false,

    val totalReelCount: Int = 0,
    val totalPostCount: Int = 0,

    val translationLoading: Boolean = false,
    val translatedResult: TranslationResult = TranslationResult(),
    val availableLanguages: List<AvailableLanguage> = emptyList(),
    val loadLanguages: Boolean = false,

    val currentTranslation: PreviousTranslation? = null,
    val previousTranslations: List<PreviousTranslation> = emptyList(),
    val clearingTranslations: Boolean = false
)


class PostViewModel(
    private val accountService: AccountService,
    private val translationService: TranslationService,
    private val generateService: GenerateService
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    private val _aiSuggestState = MutableStateFlow(AiSuggestState())
    val aiState = _aiSuggestState.asStateFlow()

    val currentUserId: String = accountService.currentUser?.uid ?: ""

    var postState = mutableStateOf(PaginationState<Post>())
        private set

    var userPostState = mutableStateOf(PaginationState<Post>())
        private set

    var commentState = mutableStateOf(PaginationState<Comment>())
        private set

    var newCategoryState = mutableStateOf(PaginationState<NewCategory>())
        private set



    private val postPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { isLoading, isInitial ->
            postState.value = postState.value.copy(isLoading = isLoading, isInitialLoading = isInitial)
        },
        onRequest = { lastDoc ->
            accountService.getPostsPaginated(pageSize = 10, lastDocument = lastDoc)
        },
        getNextKey = { results -> results.lastOrNull()?.second },
        onError = { postState.value = postState.value.copy(error = it?.localizedMessage) },
        onSuccess = { newPairs, _ ->
            postState.value = postState.value.copy(
                items = postState.value.items + newPairs.map { it.first },
                endReached = newPairs.isEmpty(),
                error = null
            )
        }
    )

    private val _targetUserId = MutableStateFlow<String?>(null)

    private val userPostPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { isLoading, isInitial ->
            userPostState.value = userPostState.value.copy(isLoading = isLoading, isInitialLoading = isInitial)
         },
        onRequest = { lastDoc ->
            val userId = _targetUserId.value
            if (userId.isNullOrBlank()) {
                Result.success(emptyList())
            } else {
                accountService.getUserPostsPaginated(
                    userId = userId,
                    pageSize = 10,
                    lastDocument = lastDoc
                )
            }
        },
        getNextKey = { results -> results.lastOrNull()?.second },
        onError = { userPostState.value = userPostState.value.copy(error = it?.localizedMessage) },
        onSuccess = { newPairs, _ ->
            userPostState.value = userPostState.value.copy(
                items = userPostState.value.items + newPairs.map { it.first },
                endReached = newPairs.isEmpty(),
                error = null
            )
        }
    )


    private val _currentPostId = MutableStateFlow<String?>(null)


    private val commentPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { isLoading, isInitial ->
            commentState.value = commentState.value.copy(isLoading = isLoading, isInitialLoading = isInitial)},
        onRequest = { lastDoc ->
            val commentPostId = _currentPostId.value
            if (commentPostId.isNullOrBlank()) {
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

    private val newCategoryPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { isLoading, isInitial ->
            newCategoryState.value = newCategoryState.value.copy(isLoading = isLoading, isInitialLoading = isInitial)},
        onRequest = { lastDoc ->
            accountService.getCategories(
                pageSize = 10,
                lastDocument = lastDoc
            )
        },
        getNextKey = { results -> results.lastOrNull()?.second },
        onError = { newCategoryState.value = newCategoryState.value.copy(error = it?.localizedMessage) },
        onSuccess = { newPairs, _ ->
            newCategoryState.value = newCategoryState.value.copy(
                items = newCategoryState.value.items + newPairs.map { it.first },
                endReached = newPairs.isEmpty(),
                error = null
            )
        }
    )


    fun toggleFollow() {
        val targetId = _targetUserId.value ?: return
        val wasFollowing = _uiState.value.isFollowing

        _uiState.update { it.copy(
            isFollowing = !wasFollowing,
            isMutualFollow = if (wasFollowing) false else it.isMutualFollow,
            userStats = it.userStats.copy(
                followersCount = if (wasFollowing)
                it.userStats.followersCount - 1 else it.userStats.followersCount + 1
            )
        ) }

        viewModelScope.launch {
            val result = accountService.toggleFollow(targetId)
            if (result is AuthResult.Error) {
                _uiState.update { it.copy(
                    isFollowing = wasFollowing,
                    errorMessage = result.message,
                    userStats = it.userStats.copy(
                        followersCount = if (wasFollowing)
                            it.userStats.followersCount else it.userStats.followersCount - 1
                    )
                ) }
                checkMutualStatus(targetId)
            } else if (!wasFollowing) {
                checkMutualStatus(targetId)
            }
        }
    }

    private fun checkMutualStatus(userId: String) {
        viewModelScope.launch {
            val isMutual = accountService.checkMutualFollow(userId)
            _uiState.update { it.copy(isMutualFollow = isMutual) }
        }
    }

    fun getCategories() {
        newCategoryState.value = PaginationState()
        newCategoryPaginator.reset()
        loadNextCategories()
        _uiState.update { it.copy(newCategoriesLoading = true) }
        _uiState.update { it.copy(availableNewCategories = newCategoryState.value.items, newCategoriesLoading = false) }
    }



    init {
        loadNextPosts()
    }

    fun loadNextCategories() {
        viewModelScope.launch { newCategoryPaginator.loadNextItems() }
    }

    fun loadNextPosts() {
        viewModelScope.launch { postPaginator.loadNextItems() }
    }


    fun getMyHistory(post: Post) {
        val myMap = post.userTranslations[currentUserId] ?: emptyMap()

        val history = myMap.map { (code, data) ->
            PreviousTranslation(
                targetLangCode = code.uppercase(),
                targetLangName = data["targetName"] ?: "Unknown",
                sourceLangName = data["sourceName"] ?: "Detect",
                translatedText = data["text"] ?: ""
            )
        }

        _uiState.update { it.copy(previousTranslations = history) }
    }



    @OptIn(ExperimentalCoroutinesApi::class)
    val postById: StateFlow<Post> = _currentPostId
        .filterNotNull()
        .flatMapLatest { postId ->
            accountService.getUserPostById(postId = postId)
                .onStart { _uiState.update { it.copy(fetchingUserPost = true) } }
                .onEach { post ->
                    _uiState.update { it.copy(fetchingUserPost = false) }
                    if (post == null) {
                        _uiState.update { it.copy(errorMessage = "This post no longer exists") }
                    } else {
                        getMyHistory(post)
                    }
                }
                .catch { e ->
                    _uiState.update { it.copy(
                        fetchingUserPost = false,
                        errorMessage = e.localizedMessage
                    ) }
                }
        }
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Post()
        )




    private fun fetchLoggedInUserProfile() {
        viewModelScope.launch {
            try {
                val profile = accountService.getUserProfile()
                _uiState.update { it.copy(
                    currentUserProfilePic = profile.info.profileImageUri,
                    currentUsername = profile.info.username
                ) }
            } catch (e: Exception) {

            }
        }
    }

    init {
        fetchLoggedInUserProfile()
    }

    private fun updateLocalPost(postId: String, update: (Post) -> Post) {
        postState.value = postState.value.copy(
            items = postState.value.items.map { if (it.postId == postId) update(it) else it }
        )

        userPostState.value = userPostState.value.copy(
            items = userPostState.value.items.map { if (it.postId == postId) update(it) else it }
        )
    }

    private fun updateLocalComment(commentId: String, update: (Comment) -> Comment) {
        commentState.value = commentState.value.copy(
            items = commentState.value.items.map { if (it.commentId == commentId) update(it) else it }
        )
    }

    fun loadNextComment() {
        viewModelScope.launch { commentPaginator.loadNextItems() }
    }

    fun fetchUserPost(postId: String, userId: String) {
        if (postId == _currentPostId.value) return
        setCommentId(postId)
        viewModelScope.launch {
            fetchUserProfile(userId)
        }
    }

    fun setCommentId(postId: String) {
        _currentPostId.value = postId

        commentState.value = PaginationState()
        commentPaginator.reset()
        loadNextComment()
    }

    fun setTargetUser(userId: String) {
        if (userId == _targetUserId.value) return

        _targetUserId.value = userId
        userPostState.value = PaginationState()
        userReelState.value = PaginationState()

        _uiState.update { it.copy(
            userBasicInfo = UserBasicInfo(),
            userStats = UserStats(),
            totalReelCount = 0,
            totalPostCount = 0
        ) }

        userPostPaginator.reset()
        userReelsPaginator.reset()

        loadNextUserPosts()
        loadNextUserReels()

        getReelsCount()
        getPostsCount()

    }

    fun loadNextUserPosts() {
        viewModelScope.launch {
            userPostPaginator.loadNextItems()
        }
    }

    fun fetchUserProfile(userId: String) {
        if (userId.isBlank()) return
        setTargetUser(userId)
        _uiState.update { it.copy(
            isOwnProfile = userId == currentUserId,
            fetchingUserProfile = true
        ) }
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingUserPosts = true) }
            try {
                val profile = accountService.getUserProfileById(userId)

                val isMutual = accountService.checkMutualFollow(userId)
                val isFollowing = profile.followerIds.contains(currentUserId)

                _uiState.update { it.copy(
                    userBasicInfo = profile.info,
                    userStats = profile.stats,
                    isFollowing = isFollowing,
                    isMutualFollow = isMutual,
                    fetchingUserProfile = false
                ) }
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    fetchingUserProfile = false
                ) }
            }
        }
    }


    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri = _selectedImageUri

    var userReelState = mutableStateOf(PaginationState<Reel>())
        private set

    private val userReelsPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { loading, initial ->
            userReelState.value = userReelState.value.copy(isLoading = loading, isInitialLoading = initial)
        },
        onRequest = { lastDoc ->
            val userId = _targetUserId.value
            if (userId.isNullOrBlank()) {
                Result.success(emptyList())
            } else {
                accountService.getUserReelsPaginated(userId, pageSize = 12, lastDocument = lastDoc)
            }
        },
        getNextKey = { it.lastOrNull()?.second },
        onError = { userReelState.value = userReelState.value.copy(error = it?.localizedMessage) },
        onSuccess = { newReels, _ ->
            userReelState.value = userReelState.value.copy(
                items = userReelState.value.items + newReels.map { it.first },
                endReached = newReels.isEmpty()
            )
        }
    )

    fun loadNextUserReels() {
        if (userReelState.value.endReached || userReelState.value.isLoading) return
        viewModelScope.launch { userReelsPaginator.loadNextItems() }
    }

    fun getReelsCount() {
        viewModelScope.launch {
            val userId = _targetUserId.value
            if (userId != null) {
                val count =  accountService.getUserReelsCount(userId)
                _uiState.update { it.copy(totalReelCount = count) }
            }

        }
    }

    fun getPostsCount() {
        viewModelScope.launch {
            val userId = _targetUserId.value
            if (userId != null) {
                val count =  accountService.getUserPostsCount(userId)
                _uiState.update { it.copy(totalPostCount = count) }
            }

        }
    }

    init {

    }


    fun onUserReplyChanged(text: String) {
        _uiState.update { it.copy(userReply = text) }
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

    fun onCommentTextChanged(text: String) {
        _uiState.update { it.copy(commentText = text) }
    }

    fun toggleCommentLike(commentId: String) {
        val userId = currentUserId

        updateLocalComment(commentId) { post ->
            val isLiked = post.likedBy.contains(userId)
            post.copy(
                likedBy = if (isLiked) post.likedBy - userId else post.likedBy + userId,
                likesCount = if (isLiked) (post.likesCount - 1).coerceAtLeast(0) else post.likesCount + 1
            )
        }
        viewModelScope.launch {
            val result = accountService.toggleCommentLike(commentId)

            if (result is AuthResult.Error) {
                updateLocalComment(commentId) { post ->
                    val isLiked = post.likedBy.contains(userId)
                    post.copy(
                        likedBy = if (isLiked) post.likedBy - userId else post.likedBy + userId,
                        likesCount = if (isLiked) (post.likesCount - 1).coerceAtLeast(0) else post.likesCount + 1
                    )
                }
                _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun toggleLike(postId: String) {
        val userId = currentUserId

        updateLocalPost(postId) { post ->
            val isLiked = post.likedBy.contains(userId)
            post.copy(
                likedBy = if (isLiked) post.likedBy - userId else post.likedBy + userId,
                likesCount = if (isLiked) (post.likesCount - 1).coerceAtLeast(0) else post.likesCount + 1
            )
        }


        viewModelScope.launch {
            val result = accountService.toggleLike(postId = postId)
            if (result is AuthResult.Error) {
                updateLocalPost(postId) { post ->
                    val isLiked = post.likedBy.contains(userId)
                    post.copy(
                        likedBy = if (isLiked) post.likedBy - userId else post.likedBy + userId,
                        likesCount = if (isLiked) (post.likesCount - 1).coerceAtLeast(0) else post.likesCount + 1
                    )
                }
                _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }


    fun setPostIdAndImage(postId: String, image: String) {
        if (_uiState.value.selectedPostId == postId) return

        _uiState.update { it.copy(selectedPostId = postId, selectedImage = image) }
    }

    fun sendComment(postId: String) {
        val text = uiState.value.commentText
        val state = _uiState.value
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCommenting = true) }
            when (val result = accountService.addComment(postId, text, state.replyingToCommentId ?: "")) {
                is AuthResult.Success -> {
                    updateLocalPost(postId) { it.copy(commentsCount = it.commentsCount + 1)}

                    val newComment = Comment(
                        commentId = "temp_${System.currentTimeMillis()}",
                        postId = postId,
                        userId = currentUserId,
                        userName = _uiState.value.currentUsername,
                        userProfilePic = _uiState.value.currentUserProfilePic,
                        text = text,
                        timestamp = System.currentTimeMillis()
                    )
                    commentState.value = commentState.value.copy(
                        items = listOf(newComment) + commentState.value.items
                    )
                    _uiState.update { it.copy(commentText = "", isCommenting = false, replyingToCommentId = null, replyingToUsername = null) }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message, isCommenting = false) }
                }
            }
        }
    }

    fun sendReply(postId: String, parentCommentId: String, username: String) {
        val text = uiState.value.userReply
        if (text.isBlank()) return

        val finalText = "@$username --> $text"

        viewModelScope.launch {
            _uiState.update { it.copy(isCommenting = true) }

            when (val result = accountService.addComment(postId, finalText, parentCommentId)) {
                is AuthResult.Success -> {
                    updateLocalPost(postId) { it.copy(commentsCount = it.commentsCount + 1)}

                    val newComment = Comment(
                        commentId = "temp_${System.currentTimeMillis()}",
                        postId = postId,
                        userId = currentUserId,
                        userName = _uiState.value.currentUsername,
                        userProfilePic = _uiState.value.currentUserProfilePic,
                        text = text,
                        timestamp = System.currentTimeMillis()
                    )
                    commentState.value = commentState.value.copy(
                        items = listOf(newComment) + commentState.value.items
                    )
                    _uiState.update { it.copy(
                        userReply = "",
                        isCommenting = false,
                        replyingToCommentId = null,
                        replyingToUsername = null
                    )}
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message, isCommenting = false) }
                }
            }
        }
    }

    fun onNewCategoryLabel(label: String) {
        _uiState.update { it.copy(newCategoryLabel = label) }
    }

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun onCategoryChanged(category: String) {
        _uiState.update { it.copy(post = it.post.copy(category = category)) }
    }

    fun onContentChanged(content: String) {
        _uiState.update { it.copy(post = it.post.copy(content = content)) }
    }




    fun onSaveCategoryClicked() {
        val label = _uiState.value.newCategoryLabel
        _uiState.update { it.copy(savingNewCategory = true) }
        if (label.isNotBlank()) {
            val categoryToSave = NewCategory(
                newCategory = label
            )
            viewModelScope.launch {
                accountService.saveCategory(categoryToSave)
                _uiState.update { currentState ->
                    currentState.copy(
                        post = currentState.post.copy(
                            category = label
                        ),
                        savingNewCategory = false
                    )
                }
            }

        }
    }

    /**
     * Creates a new post using the current state.
     * @param onSuccess Callback triggered when the post is successfully uploaded.
     */
    fun createPost(onSuccess: () -> Unit) {
        val currentState = _uiState.value
        val label = _uiState.value.newCategoryLabel

        if (currentState.post.content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter some text") }
            return
        }

        val postToSave = currentState.post.copy(
            category = label.ifBlank { currentState.post.category }
        )



        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }


            when (val result = accountService.createPost(postToSave, _selectedImageUri.value)) {
                is AuthResult.Success -> {

                    val newlyCreatedPost = Post(
                        postId = "temp_${System.currentTimeMillis()}",
                        userId = currentUserId,
                        userName = currentState.userBasicInfo.username,
                        userFullName = currentState.userBasicInfo.fullName,
                        userProfilePic = currentState.userBasicInfo.profileImageUri,
                        content = postToSave.content,
                        imageUrl = _selectedImageUri.value?.toString(), // Local URI works for Coil display
                        category = postToSave.category,
                        timestamp = System.currentTimeMillis()
                    )

                    postState.value = postState.value.copy(
                        items = listOf(newlyCreatedPost) + postState.value.items
                    )

                    if (currentState.isOwnProfile || _targetUserId.value == currentUserId) {
                        userPostState.value = userPostState.value.copy(
                            items = listOf(newlyCreatedPost) + userPostState.value.items
                        )
                    }
                    _uiState.update { PostUiState(userBasicInfo = currentState.userBasicInfo) }
                    _selectedImageUri.value = null
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun loadLanguages() {
        if (_uiState.value.availableLanguages.isNotEmpty()) return
        _uiState.update { it.copy(loadLanguages = true) }
        viewModelScope.launch {
            translationService.getSupportedLanguages()
                .onSuccess { list ->
                _uiState.update {
                    it.copy(availableLanguages = list, loadLanguages = false)
                } }

                .onFailure { e -> _uiState.update { it.copy(loadLanguages = false, errorMessage = e.localizedMessage) } }
        }
    }


    fun translateText(
        postId: String,
        text: String,
        targetName: String,
        targetCode: String,
        sourceName: String?
    ) {
        _uiState.update { it.copy(translationLoading = true) }
        viewModelScope.launch {
            translationService.translateText(postId = postId, text = text,
                targetCode = targetCode,
                sourceName = sourceName ?: "Detect",
                targetName = targetName,
            )
                .onSuccess { translated ->
                    val result = PreviousTranslation(
                        targetLangCode = targetCode.uppercase(),
                        targetLangName = targetName,
                        translatedText = translated,
                        sourceLangName = sourceName ?: "Detect"
                    )
                    _uiState.update {
                        it.copy(currentTranslation = result, translationLoading = false)
                    } }
                .onFailure { e -> _uiState.update { it.copy(translationLoading = false, errorMessage = e.localizedMessage) } }
        }
    }


    fun clearAllMyTranslations(postId: String) {
        if (postId.isBlank()) return
        _uiState.update { it.copy(clearingTranslations = true) }
        viewModelScope.launch {
            _uiState.update { it.copy(
                previousTranslations = emptyList(),
                currentTranslation = null
            ) }

            when (val result = translationService.clearMyTranslationHistory(postId)) {
                is AuthResult.Success ->  _uiState.update { it.copy(clearingTranslations = false) }
                is AuthResult.Error -> _uiState.update { it.copy(errorMessage = "Failed to clear history: ${result.message}", clearingTranslations = false) }

            }
        }
    }

    fun updateCurrentTranslation(translation: PreviousTranslation) {
        _uiState.update { it.copy(currentTranslation = translation) }
    }

    fun clearOnlyCurrentTranslation() {
        _uiState.update { it.copy( currentTranslation = null) }
    }
    fun clearCurrentTranslation() { _uiState.update { it.copy( currentTranslation = null, previousTranslations = emptyList()) } } // This makes the big blue card disappear ) } }


    fun onLengthChanged(length: Int) {
        _aiSuggestState.update { it.copy(targetLength = length) }
    }

    fun onQueryChanged(query: String) {
        _aiSuggestState.update { it.copy(query = query) }
    }

    fun onIsOpen(isOpen: Boolean) {
        _aiSuggestState.update { it.copy(isOpen = isOpen) }
    }

    fun generateSuggestions(query: String) {
        if (query.isBlank()) return
        _aiSuggestState.update { it.copy(
            query = query,
            isLoading = true,
            suggestions = emptyList(),
            error = null,
            targetLength = _aiSuggestState.value.targetLength
        ) }

        viewModelScope.launch {
            generateService.generateSuggestions(
                query = _aiSuggestState.value.query,
                length = _aiSuggestState.value.targetLength
            )
                .onSuccess { suggestions ->
                    _aiSuggestState.update {
                        it.copy(
                            suggestions = suggestions,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _aiSuggestState.update {
                        it.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                }

        }
    }
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}