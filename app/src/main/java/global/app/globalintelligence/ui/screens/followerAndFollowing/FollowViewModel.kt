package global.app.globalintelligence.ui.screens.followerAndFollowing

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import global.app.globalintelligence.model.FollowerItem
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class FollowState(
    val isFollower: Boolean = true,
    val search: String = ""
)

@OptIn(FlowPreview::class)
class FollowViewModel(
    private val accountService: AccountService
) : ViewModel() {

    private val _uiState = MutableStateFlow(FollowState())
    val uiState = _uiState.asStateFlow()

    var followState = mutableStateOf(PaginationState<FollowerItem>())
        private set

    val currentUserId: String? = accountService.currentUser?.uid

    var friendState = mutableStateOf(PaginationState<FollowerItem>())
        private set

    private val friendPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { loading, initial ->
            friendState.value = friendState.value.copy(isLoading = loading, isInitialLoading = initial)
        },
        onRequest = { lastDoc ->
            accountService.getFriends(pageSize = 20, lastDocument = lastDoc)
        },
        getNextKey = { it.lastOrNull()?.second },
        onError = { friendState.value = friendState.value.copy(error = it?.localizedMessage) },
        onSuccess = { newFriends, _ ->
            friendState.value = friendState.value.copy(
                items = friendState.value.items + newFriends.map { it.first },
                endReached = newFriends.isEmpty()
            )
        }
    )



    fun loadFriends(isRefresh: Boolean = false) {
        if (isRefresh) {
            friendPaginator.reset()

            friendState.value = PaginationState()
        }
        viewModelScope.launch { friendPaginator.loadNextItems() }
    }


    init {
        viewModelScope.launch {
            _uiState.map { it.search }
                .distinctUntilChanged()
                .debounce(600)
                .collect { query ->
                    getFollow()
                }
        }
    }

    private val followPaginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { isLoading, isInitial ->
            followState.value = followState.value.copy(isLoading = isLoading, isInitialLoading = isInitial)
        },
        onRequest = { lastDoc ->
            val query = _uiState.value.search
            val myId = currentUserId ?: return@DefaultPaginator Result.failure(Exception())

            if (query.isNotBlank()) {
                 accountService.searchFollowers(myId, _uiState.value.isFollower, query, 20, lastDoc)
            } else {
                if (_uiState.value.isFollower) {
                    accountService.getFollowers(userId = myId, pageSize = 20, lastDocument = lastDoc)
                } else {
                    accountService.getFollowing(userId = myId, pageSize = 20, lastDocument = lastDoc)
                }
            }

        },
        getNextKey = { results -> results.lastOrNull()?.second },
        onError = { followState.value = followState.value.copy(error = it?.localizedMessage)},
        onSuccess = { newPairs, _ ->
            followState.value = followState.value.copy(
                items = followState.value.items + newPairs.map { it.first },
                endReached = newPairs.isEmpty(),
                error = null
            )
        }
    )

    val filterFriends = derivedStateOf {
        val query = _uiState.value.search.trim().lowercase()
        val items = friendState.value.items

        if (query.isEmpty()) {
            items
        } else {
            items.filter { user ->
                user.username.lowercase().contains(query) ||
                        user.fullName.lowercase().contains(query)
            }.sortedWith(compareByDescending<FollowerItem> {
                it.username.lowercase().startsWith(query) || it.fullName.lowercase().startsWith(query)
            })
        }
    }

    val filteredItems = derivedStateOf {
        val query = _uiState.value.search.trim().lowercase()
        val items = followState.value.items

        if (query.isEmpty()) {
            items
        } else {
            items.filter { user ->
                user.username.lowercase().contains(query) ||
                        user.fullName.lowercase().contains(query)
            }.sortedWith(compareByDescending<FollowerItem> {
                it.username.lowercase().startsWith(query) || it.fullName.lowercase().startsWith(query)
            })
        }
    }

    fun setInitialType(isFollower: Boolean) {
        _uiState.update { it.copy(isFollower = isFollower) }

        getFollow()
    }

    fun onSearchChanged(text: String) {
        _uiState.update { it.copy(search = text) }
    }

    fun toggleFollow(targetId: String) {

        val currentItems = followState.value.items

        val updatedItems = currentItems.map { item ->
            if (item.userId == targetId) {
                item.copy(following = !item.following)
            } else item
        }

        followState.value = followState.value.copy(items = updatedItems)
        viewModelScope.launch {


            val result = accountService.toggleFollow(targetId)
            if (result is AuthResult.Error) {
                followState.value = followState.value.copy(items = currentItems)
            }
        }
    }


    private fun checkMutualStatus(userId: String) {
        viewModelScope.launch {
            val isMutual = accountService.checkMutualFollow(userId)
           // _uiState.update { it.copy(isMutualFollow = isMutual) }
        }
    }
    fun getFollow() {
        followState.value = PaginationState()
        followPaginator.reset()
        loadNextFollow()
    }

    fun loadNextFollow() {
        viewModelScope.launch { followPaginator.loadNextItems() }
    }


    fun loadNextFriend() {
        viewModelScope.launch { friendPaginator.loadNextItems() }
    }

}