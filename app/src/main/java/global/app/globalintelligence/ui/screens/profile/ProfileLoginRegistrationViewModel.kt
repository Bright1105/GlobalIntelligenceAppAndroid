package global.app.globalintelligence.ui.screens.profile

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import global.app.globalintelligence.RegistrationLogin
import global.app.globalintelligence.Stories
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.model.UserBasicInfo
import global.app.globalintelligence.model.UserContactInfo
import global.app.globalintelligence.model.UserPreferences
import global.app.globalintelligence.model.UserProfile
import global.app.globalintelligence.model.UserStats
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.sign


data class RegistrationUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val agreeTerms: Boolean = false,
    val isSignInMode: Boolean = true,
    val signLoading: Boolean = false,
    val signErrorMessage: String? = null,

    // Validation Errors
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,

    // update password
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmNewPassword: String = "",
    val isPasswordChanging: Boolean = false,
    val updatePasswordErrorMessage: String? = null,

    // delete account
    val isDeletingAccount: Boolean = false,
    val deletingAccountError: String? = null,

    // google sign in
    val googleSignLoading: Boolean = false,

    // userPost
    val isFetchingPosts: Boolean = false,
    val postErrorMessage: String? = null,

    /// liked post
    val isFetchingLikedPost: Boolean = false,
    val errorMessage: String? = null,

    // comments
    val fetchingComment: Boolean = false,
    val currentUserProfilePic: String? = null,
    val commentText: String = "",
    val isCommenting: Boolean = false,

    // replay
    val replyingToCommentId: String? = null,
    val replyingToUsername: String? = null,
    val userReply: String = ""
)


data class UserInformation(
    val info: UserBasicInfo = UserBasicInfo(),
    val contact: UserContactInfo = UserContactInfo(),
    val preference: UserPreferences = UserPreferences(),
    val stats: UserStats = UserStats(),
    val isProfileChanged: Boolean = false,
    val isProfileSaving: Boolean = false,
    val isLoading: Boolean = false,
    val isImageSaving: Boolean = false
)

class ProfileLoginRegistrationViewModel(
    private val accountService: AccountService
) : ViewModel() {


    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState = _uiState.asStateFlow()

    private val _userUiState = MutableStateFlow(UserInformation())
    val userUiState = _userUiState.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri = _selectedImageUri
    val currentUserId = accountService.currentUser?.uid ?: ""

    // Regex for Email Validation
    private val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$".toRegex()

    fun onImageSelected(uri: Uri?) {
        _selectedImageUri.value = uri
        _userUiState.update { it.copy(isProfileChanged = true) }
    }



    @OptIn(ExperimentalCoroutinesApi::class)
    val getLikedPosts: StateFlow<List<Post>> = accountService.getLikedPosts(currentUserId).map {
        posts -> posts.filter { it.userId != currentUserId }
    }.onStart { _uiState.update { it.copy(isFetchingLikedPost = true) } }
        .onEach { _uiState.update { it.copy(isFetchingLikedPost = false) } }
        .catch { e ->
            _uiState.update { it.copy(
                isFetchingLikedPost = false,
                errorMessage = e.localizedMessage
            ) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    @OptIn(ExperimentalCoroutinesApi::class)
    val userPosts: StateFlow<List<Post>> =  accountService.getUserPosts(currentUserId)
        .onStart { _uiState.update { it.copy(isFetchingPosts = true) } }
        .onEach { _uiState.update { it.copy(isFetchingPosts = false) } }
        .catch { e ->
            _uiState.update { it.copy(
                isFetchingPosts = false,
                postErrorMessage = e.localizedMessage
            ) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var _currentPostId = MutableStateFlow<String?>(null)

    fun setPostId(id: String) {
        if (id == _currentPostId.value) return

        if (id.isNotBlank()) {
            _currentPostId.value = id
        }
    }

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

    fun toggleLike(postId: String) {
        viewModelScope.launch { accountService.toggleLike(postId = postId) }
    }


    fun onCommentTextChanged(text: String) {
        _uiState.update { it.copy(commentText = text) }
    }

    fun onCancelReply() {
        _uiState.update { it.copy(replyingToCommentId = null, replyingToUsername = null) }
    }

    fun toggleCommentLike(commentId: String) {
        viewModelScope.launch { accountService.toggleCommentLike(commentId) }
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

    fun onReplyClicked(commentId: String, userName: String) {
        if (_uiState.value.replyingToCommentId == commentId) {
            onCancelReply()
        }
        _uiState.update { it.copy(replyingToCommentId = commentId, replyingToUsername = userName) }
    }

    fun onUserReplyChanged(text: String) {
        _uiState.update { it.copy(userReply = text) }
    }
    fun sendComment(postId: String) {
        val text = uiState.value.commentText
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCommenting = true) }
            when (val result = accountService.addComment(postId, text, "")) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(commentText = "", isCommenting = false) }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message, isCommenting = false) }
                }
            }
        }
    }

    fun getUserProfile(forceRefresh: Boolean = false) {

        if (!forceRefresh && _userUiState.value.info.fullName.isNotEmpty()) {
            return
        }

        _userUiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            try {
                val profile = accountService.getUserProfile()
                _userUiState.update { it.copy(
                    info = profile.info,
                    contact = profile.contact,
                    preference = profile.preferences,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                _userUiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onCurrentPasswordChanged(current: String) {
        _uiState.update { it.copy(currentPassword = current, updatePasswordErrorMessage = null) }
    }

    fun onNewPasswordChanged(new: String) {
        _uiState.update { it.copy(newPassword = new, updatePasswordErrorMessage = null) }
    }

    fun onConfirmNewPasswordChanged(confirm: String) {
        _uiState.update { it.copy(confirmNewPassword = confirm, updatePasswordErrorMessage = null) }
    }

    fun updatePassword(onPasswordChanged: () -> Unit) {
        val state = _uiState.value
        val currentPassword = state.currentPassword
        val newPassword = state.newPassword
        val confirmNewPassword = state.confirmNewPassword

        val validationError = when {
            currentPassword.isBlank() || newPassword.isBlank() -> "Fields cannot be empty"
            newPassword.length < 6 -> "New password must be at least 6 characters"
            newPassword != confirmNewPassword -> "New passwords do not match"
            currentPassword == newPassword -> "New password must be different from the current one"
            else -> null
        }

        if (validationError != null) {
            _uiState.update { it.copy(updatePasswordErrorMessage = validationError) }
            return
        }

        _uiState.update { it.copy(isPasswordChanging = true, updatePasswordErrorMessage = null) }

        viewModelScope.launch {
            val result = accountService.changePassword(
                currentPassword = currentPassword,
                newPassword = newPassword
            )

            when (result) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(
                        isPasswordChanging = false,
                        currentPassword = "",
                        newPassword = "",
                        confirmNewPassword = ""
                        ) }

                    onPasswordChanged()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isPasswordChanging = false, updatePasswordErrorMessage = result.message) }
                }
            }
        }
    }

    fun deleteAccount(onDeleteSuccess: () -> Unit) {
        _uiState.update { it.copy(isDeletingAccount = true, deletingAccountError = null) }
        viewModelScope.launch {
            val result = accountService.deleteAccount()
            when (result) {
                is AuthResult.Success -> {
                    _userUiState.update { UserInformation() }
                    _uiState.update { RegistrationUiState() }
                    _selectedImageUri.value = null

                    onDeleteSuccess()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(isDeletingAccount = false, deletingAccountError = result.message) }
                }
            }
        }
    }

    fun logOut(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            when (val result = accountService.signOut()) {
                is AuthResult.Success -> {
                    _userUiState.update { UserInformation() }
                    _uiState.update { RegistrationUiState() }

                    onLogoutComplete()
                }
                is AuthResult.Error -> {

                }
            }
        }
    }

    fun onProfileDetailsSaved(onSuccess: () -> Unit) {

        val currentState = _userUiState.value
        val profileToSave = UserProfile(
            info = currentState.info,
            contact = currentState.contact,
            preferences = currentState.preference
        )

        _userUiState.update { it.copy(isProfileSaving = true) }

        viewModelScope.launch {
            val result = accountService.createUserProfile(userProfile = profileToSave, selectedImageUri.value)
            when (result) {
                is AuthResult.Success -> {
                    _userUiState.update {
                        it.copy(isProfileSaving = false, isProfileChanged = false)
                    }
                    onSuccess()
                }

                is AuthResult.Error -> {
                    _userUiState.update { it.copy(isProfileSaving = false) }
                }
            }
        }
    }

    // Logic to toggle between Sign In and Sign Up
    fun onToggleMode() {
        _uiState.update { it.copy(
            isSignInMode = !it.isSignInMode,
            fullName = "",
            email = "",
            password = "",
            confirmPassword = "",
            agreeTerms = false,
            emailError = null,
            passwordError = null,
            confirmPasswordError = null,
            signLoading = false
        ) }
    }

    fun onBasicFullNameChanged(name: String) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            info = it.info.copy(
                fullName = name
            )
        ) }
    }

    fun onUsernameChanged(username: String) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            info = it.info.copy(
                username = username
            )
        ) }
    }

    fun onBioChanged(bio: String) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            info = it.info.copy(
                bio = bio
            )
        ) }
    }

    fun onLocationChanged(location: String) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            contact = it.contact.copy(
                location = location
            )
        ) }
    }

    fun onWebsiteChanged(website: String) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            contact = it.contact.copy(
                website = website
            )
        ) }
    }

    fun onPrivateAccountChanged(privateAccount: Boolean) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            preference = it.preference.copy(
                isPrivateAccount = privateAccount
            )
        ) }
    }

    fun onShowActivityChanged(showActivity: Boolean) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            preference = it.preference.copy(
                showActivityStatus = showActivity
            )
        ) }
    }

    fun onPushNotificationChanged(pushNotification: Boolean) {
        onChangedMadeInProfile()
        _userUiState.update { it.copy(
            preference = it.preference.copy(
                allowNotification = pushNotification
            )
        ) }
    }

    fun onChangedMadeInProfile() {
       _userUiState.update { it.copy(isProfileChanged = true) }
    }

    fun onFullNameChanged(name: String) {
        _uiState.update { it.copy(
            fullName = name,
        ) }
    }

    fun onEmailAddressChanged(email: String) {
        val error = when {
            !email.matches(emailRegex) -> "Invalid email format"
            else -> null
        }
        _uiState.update { it.copy(email = email, emailError = error) }
    }

    fun onPasswordChanged(pass: String) {
        val error = when {
            pass.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        _uiState.update { it.copy(password = pass, passwordError = error) }
        validateConfirmPassword(_uiState.value.confirmPassword)
    }

    fun onConfirmPasswordChanged(pass: String) {
        _uiState.update { it.copy(confirmPassword = pass) }
        validateConfirmPassword(pass)
    }

    private fun validateConfirmPassword(confirmPassword: String) {
        val error = if (confirmPassword != _uiState.value.password) {
            "Passwords do not match"
        } else null
        _uiState.update { it.copy(confirmPasswordError = error) }
    }

    fun onAgreeTermsChanged(agree: Boolean) {
        _uiState.update { it.copy(agreeTerms = agree) }
    }

    // Check if the button should be enabled
    fun isFormValid(): Boolean {
        val state = _uiState.value
        return if (state.isSignInMode) {
            state.email.isNotBlank() && state.password.isNotBlank() && state.emailError == null && state.passwordError == null
        } else {
            state.fullName.isNotBlank() && state.email.isNotBlank() &&
                    state.password.isNotBlank() && state.confirmPassword.isNotBlank() &&
                    state.agreeTerms && state.emailError == null &&
                    state.passwordError == null && state.confirmPasswordError == null
        }
    }

    fun onGoogleSignInResult(idToken: String, navigateToHome: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(googleSignLoading = true) }
            val result = accountService.signInWithGoogle(idToken)
            _uiState.update { it.copy(googleSignLoading = false) }

            when (result) {
                is AuthResult.Success -> navigateToHome()
                is AuthResult.Error -> _uiState.update { it.copy(signErrorMessage = result.message) }
            }
        }
    }

    fun onAuthenticate(navigateToHome: () -> Unit) {
        val state = _uiState.value
        if (!isFormValid()) return
        viewModelScope.launch {
            _uiState.update { it.copy(signLoading = true, signErrorMessage = null) }

            val result = if (state.isSignInMode) {
                accountService.signIn(state.email, state.password)
            } else {
                accountService.signUp(state.email, state.password)
            }
            _uiState.update { it.copy(signLoading = false) }
            when (result) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(password = "", confirmPassword = "") }
                    navigateToHome()
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(signErrorMessage = result.message) }
                }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(signErrorMessage = null) }
    }
}
