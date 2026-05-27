package global.app.globalintelligence.ui.screens.posts

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.NewCategory
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.model.UserBasicInfo
import global.app.globalintelligence.model.UserStats
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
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

    // replay
    val replyingToCommentId: String? = null,
    val replyingToUsername: String? = null,
    val userReply: String = "",

    val selectedImage: String = "",
    val selectedPostId: String = ""
)


class PostViewModel(
    private val accountService: AccountService
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    val currentUserId: String = accountService.currentUser?.uid ?: ""

    // Real-time stream of all posts across the app
    val posts: StateFlow<List<Post>> = accountService.getPosts()
        .onStart { _uiState.update { it.copy(isFetchingPosts = true) } }
        .onEach { _uiState.update { it.copy(isFetchingPosts = false) } }
        .catch { e ->
            _uiState.update { it.copy(
                isFetchingPosts = false,
                errorMessage = e.localizedMessage
            ) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _targetUserId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val userPosts: StateFlow<List<Post>> = _targetUserId
        .filterNotNull()
        .flatMapLatest { userId ->
            accountService.getUserPosts(userId)
                .onStart { _uiState.update { it.copy(isFetchingUserPosts = true) } }
                .onEach { _uiState.update { it.copy(isFetchingUserPosts = false) } }
                .catch { e ->
                    _uiState.update { it.copy(
                        isFetchingUserPosts = false,
                        errorMessage = e.localizedMessage
                    ) }
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _currentPostId = MutableStateFlow<String?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val postById: StateFlow<Post> = _currentPostId
        .filterNotNull()
        .flatMapLatest { postId ->
            accountService.getUserPostById(postId = postId)
                .onStart { _uiState.update { it.copy(fetchingUserPost = true) } }
                .onEach { _uiState.update { it.copy(fetchingUserPost = false) } }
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

    @OptIn(ExperimentalCoroutinesApi::class)
    val comments: StateFlow<List<Comment>> = _currentPostId
        .filterNotNull()
        .flatMapLatest { postId ->
            accountService.getComments(postId)
                .onStart { _uiState.update { it.copy(fetchingComment = true) } }
                .onEach { _uiState.update { it.copy(fetchingComment = false) } }
                .catch { e ->
                    _uiState.update { it.copy(
                        fetchingComment = false,
                        errorMessage = e.localizedMessage
                    ) }
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        fetchLoggedInUserProfile()
    }
    private fun fetchLoggedInUserProfile() {
        viewModelScope.launch {
            try {
                val profile = accountService.getUserProfile()
                _uiState.update { it.copy(currentUserProfilePic = profile.info.profileImageUri) }
            } catch (e: Exception) {

            }
        }
    }



    fun fetchUserPost(postId: String, userId: String) {
        if (postId == _currentPostId.value) return
        _currentPostId.value = postId
        viewModelScope.launch {
            fetchUserProfile(userId)
        }
    }


    fun fetchUserProfile(userId: String) {
        if (userId.isBlank()) return
        _targetUserId.value = userId
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingUserPosts = true) }
            try {
                val profile = accountService.getUserProfileById(userId)

                _uiState.update { it.copy(
                    userBasicInfo = profile.info,
                    userStats = profile.stats,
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
        viewModelScope.launch { accountService.toggleCommentLike(commentId) }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch { accountService.toggleLike(postId = postId) }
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


    fun getCategories() {
        _uiState.update { it.copy(newCategoriesLoading = true) }
        viewModelScope.launch {
            accountService.getCategories().collect { categories ->
                _uiState.update { it.copy(availableNewCategories = categories, newCategoriesLoading = false) }
            }
        }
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
                    _uiState.update { PostUiState() }
                    _selectedImageUri.value = null
                    onSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}