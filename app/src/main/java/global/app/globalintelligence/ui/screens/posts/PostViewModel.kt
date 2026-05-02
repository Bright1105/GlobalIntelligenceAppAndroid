package global.app.globalintelligence.ui.screens.posts

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class PostUiState(
    val post: Post = Post(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val newCategoryLabel: String = "",
    val availableCategories: List<String> = emptyList()
)


class PostViewModel(
    private val accountService: AccountService
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostUiState())
    val uiState = _uiState.asStateFlow()

    // Real-time stream of all posts across the app
    val posts: StateFlow<List<Post>> = accountService.getPosts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


//    init {
//        viewModelScope.launch {
//            accountService.getCategories().collect { categories ->
//                _uiState.update { it.copy(availableCategories = categories) }
//            }
//        }
//    }


    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri = _selectedImageUri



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

    /**
     * Creates a new post using the current state.
     * @param onSuccess Callback triggered when the post is successfully uploaded.
     */
    fun createPost(onSuccess: () -> Unit) {
        val currentPost = _uiState.value.post
        val label = _uiState.value.newCategoryLabel

        if (currentPost.content.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter some text") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }


            when (val result = accountService.createPost(currentPost, _selectedImageUri.value)) {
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