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
import global.app.globalintelligence.notification.AppNotification
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import global.app.globalintelligence.service.generate.GenerateService
import global.app.globalintelligence.service.translation.AvailableLanguage
import global.app.globalintelligence.service.translation.TranslationResult
import global.app.globalintelligence.service.translation.TranslationService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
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


    var newCategoryState = mutableStateOf(PaginationState<NewCategory>())
        private set



    private val _postPageFlows = MutableStateFlow<List<Flow<List<Pair<Post, DocumentSnapshot>>>>>(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val posts: StateFlow<List<Post>> = _postPageFlows
        .flatMapLatest { flows ->
            if (flows.isEmpty()) flowOf(emptyList())
            else combine(flows) { pages ->
                pages.flatMap {  page -> page.map { it.first } }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var lastPostDocument: DocumentSnapshot? = null

    var postState = mutableStateOf(PaginationState<Post>())
        private set

    init {
        viewModelScope.launch {
            posts.collect { items ->
                postState.value = postState.value.copy(items = items)
            }
        }
        loadNextPost()
    }
    fun loadNextPost() {
        if (postState.value.endReached || postState.value.isLoading) return

        postState.value = postState.value.copy(isLoading = true)

        val isInitial = lastPostDocument == null
        postState.value = postState.value.copy(
            isLoading = true,
            isInitialLoading = isInitial
        )
        val newPageFlow = accountService.getPostsStream(10, lastPostDocument)
            .onEach { page ->
                if (page.isNotEmpty()) {
                    lastPostDocument = page.last().second
                }
                postState.value = postState.value.copy(
                    isLoading = false,
                    isInitialLoading = false,
                    endReached = page.isEmpty()
                )
            }

        _postPageFlows.update { it + newPageFlow }
    }





    private val _targetUserId = MutableStateFlow<String?>(null)

    private val _userPostPageFlow = MutableStateFlow<List<Flow<List<Pair<Post, DocumentSnapshot>>>>>(emptyList())


    @OptIn(ExperimentalCoroutinesApi::class)
    val userPost: StateFlow<List<Post>> = _userPostPageFlow
        .flatMapLatest { flows ->
            if (flows.isEmpty()) flowOf(emptyList())
            else combine(flows) { pages ->
                pages.flatMap {  page -> page.map { it.first } }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var lastUserPostDocument: DocumentSnapshot? = null

    var userPostState = mutableStateOf(PaginationState<Post>())

    init {
        viewModelScope.launch {
            userPost.collect { items ->
                userPostState.value = userPostState.value.copy(items = items)
            }
        }
        loadNextUserPosts()
    }

    fun loadNextUserPosts() {
        if (userPostState.value.endReached || userPostState.value.isLoading || _targetUserId.value.isNullOrBlank()) return

        userPostState.value = userPostState.value.copy(isLoading = true)

        val isInitial = lastUserPostDocument == null

        userPostState.value = userPostState.value.copy(
            isLoading = true,
            isInitialLoading = isInitial
        )

        val newPageFlow = accountService.getUserPostsStream(
            _targetUserId.value!!,
            10,
            lastUserPostDocument
        )
            .onEach { page ->
                if (page.isNotEmpty()) {
                    lastUserPostDocument = page.last().second
                }
                userPostState.value = userPostState.value.copy(
                    isLoading = false,
                    isInitialLoading = false,
                    endReached = page.isEmpty()
                )
            }

        _userPostPageFlow.update { it + newPageFlow }
    }

    private val _currentPostId = MutableStateFlow<String?>(null)

    private val _commentPageFlows = MutableStateFlow<List<Flow<List<Pair<Comment, DocumentSnapshot>>>>>(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val comments: StateFlow<List<Comment>> = _commentPageFlows
        .flatMapLatest { flows ->
            if (flows.isEmpty()) flowOf(emptyList())
            else combine(flows) { pages ->
                pages.flatMap {  page -> page.map { it.first } }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var lastCommentDocument: DocumentSnapshot? = null

    var commentState = mutableStateOf(PaginationState<Comment>())

    init {
        viewModelScope.launch {
            comments.collect { items ->
                commentState.value = commentState.value.copy(items = items)
            }
        }
        loadNextComment()
    }

    fun loadNextComment() {
        if (commentState.value.endReached || commentState.value.isLoading || _currentPostId.value.isNullOrBlank()) return

        commentState.value = commentState.value.copy(isLoading = true)

        val isInitial = lastCommentDocument == null

        commentState.value = commentState.value.copy(
            isLoading = true,
            isInitialLoading = isInitial
        )

        val newPageFlow = accountService.getCommentStream(
            _currentPostId.value!!,
            10,
            lastCommentDocument
        )
            .onEach { page ->
                if (page.isNotEmpty()) {
                    lastCommentDocument = page.last().second
                }
                commentState.value = commentState.value.copy(
                    isLoading = false,
                    isInitialLoading = false,
                    endReached = page.isEmpty()
                )
            }

        _commentPageFlows.update { it + newPageFlow }
    }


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





    fun loadNextCategories() {
        viewModelScope.launch { newCategoryPaginator.loadNextItems() }
    }

//    fun loadNextPosts() {
//        viewModelScope.launch { postPaginator.loadNextItems() }
//    }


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
       // commentPaginator.reset()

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

        //userPostPaginator.reset()
        //userReelsPaginator.reset()

        loadNextUserPosts()
        loadNextUserReels()

        getReelsCount()
        getPostsCount()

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


    private val _userReelPageFlows = MutableStateFlow<List<Flow<List<Pair<Reel, DocumentSnapshot>>>>>(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val userReels: StateFlow<List<Reel>> = _userReelPageFlows
        .flatMapLatest { flows ->
            if (flows.isEmpty()) flowOf(emptyList())
            else combine(flows) { pages ->
                pages.flatMap {  page -> page.map { it.first } }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var lastUserReelDocument: DocumentSnapshot? = null
    var userReelState = mutableStateOf(PaginationState<Reel>())

    init {
        viewModelScope.launch {
            userReels.collect { items ->
                userReelState.value = userReelState.value.copy(items = items)
            }
        }
        loadNextUserReels()
    }

    fun loadNextUserReels() {
        if (userReelState.value.endReached || userReelState.value.isLoading || _targetUserId.value.isNullOrBlank()) return

        userReelState.value = userReelState.value.copy(isLoading = true)

        val isInitial = lastUserReelDocument == null

        userReelState.value = userReelState.value.copy(
            isLoading = true,
            isInitialLoading = isInitial
        )

        val newPageFlow = accountService.getUserReelsStream(
            _targetUserId.value!!,
            10,
            lastUserReelDocument
        )
            .onEach { page ->
                if (page.isNotEmpty()) {
                    lastUserReelDocument = page.last().second
                }
                userReelState.value = userReelState.value.copy(
                    isLoading = false,
                    isInitialLoading = false,
                    endReached = page.isEmpty()
                )
            }

        _userReelPageFlows.update { it + newPageFlow }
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
        viewModelScope.launch {
            val result = accountService.toggleCommentLike(commentId)

            if (result is AuthResult.Error) {
                _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun toggleLike(postId: String) {
        viewModelScope.launch {
            val result = accountService.toggleLike(postId = postId)
            if (result is AuthResult.Error) {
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