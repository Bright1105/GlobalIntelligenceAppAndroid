package global.app.globalintelligence.ui.screens.notification

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import global.app.globalintelligence.model.Post
import global.app.globalintelligence.notification.AppNotification
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val accountService: AccountService
) : ViewModel() {

    private val _notificationPageFlows = MutableStateFlow<List<Flow<List<Pair<AppNotification, DocumentSnapshot>>>>>(emptyList())


    @OptIn(ExperimentalCoroutinesApi::class)
    val notifications: StateFlow<List<AppNotification>> = _notificationPageFlows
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

    private var lastNotificationDocument: DocumentSnapshot? = null

    var notificationState = mutableStateOf(PaginationState<AppNotification>())

    init {
        viewModelScope.launch {
            notifications.collect { items ->
                notificationState.value = notificationState.value.copy(items = items)
            }
        }
        loadNextNotifications()
    }

    val unreadCount: StateFlow<Int> = accountService.getUnreadNotificationCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun loadNextNotifications() {
        if (notificationState.value.endReached || notificationState.value.isLoading) return

        notificationState.value = notificationState.value.copy(isLoading = true)

        val isInitial = lastNotificationDocument == null

        notificationState.value = notificationState.value.copy(
            isLoading = true,
            isInitialLoading = isInitial
        )

        val newPageFlow = accountService.getNotificationsStream(10, lastNotificationDocument)
            .onEach { page ->
                if (page.isNotEmpty()) {
                    lastNotificationDocument = page.last().second
                }
                notificationState.value = notificationState.value.copy(
                    isLoading = false,
                    isInitialLoading = false,
                    endReached = page.isEmpty()
                )
            }

        _notificationPageFlows.update { it + newPageFlow }
    }


}