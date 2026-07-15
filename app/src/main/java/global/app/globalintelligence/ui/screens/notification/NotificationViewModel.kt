package global.app.globalintelligence.ui.screens.notification

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import global.app.globalintelligence.notification.AppNotification
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val accountService: AccountService
) : ViewModel() {

    var state = mutableStateOf(PaginationState<AppNotification>())
        private set

    private val paginator = DefaultPaginator(
        initialKey = null as DocumentSnapshot?,
        onLoadUpdated = { loading, initial ->
            state.value = state.value.copy(isLoading = loading, isInitialLoading = initial)
        },
        onRequest = { lastDoc -> accountService.getNotificationsPaginated(20, lastDoc)},
        getNextKey = { it.lastOrNull()?.second },
        onError = { state.value = state.value.copy(error = it?.localizedMessage) },
        onSuccess = { items, _ ->
            state.value = state.value.copy(
                items = state.value.items + items.map { it.first },
                endReached = items.isEmpty()
            )
        }
    )

    val unreadCount: StateFlow<Int> = accountService.getUnreadNotificationCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun loadNextNotifications() {
        viewModelScope.launch {  paginator.loadNextItems() }
    }

    init {
        loadNextNotifications()
    }
}