package global.app.globalintelligence.ui.screens.stories

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import global.app.globalintelligence.data.repository.Repository
import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.ktorClient.ApiResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class StoriesUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val articles: List<NewsArticle> = emptyList(),
    val errorMessage: String? = null,
    val selectedArticle: NewsArticle? = null
)


class StoriesViewModel(
    private val repository: Repository,
) : ViewModel() {

    var uiState by mutableStateOf(StoriesUiState())
        private set


    fun selectArticle(article: NewsArticle) {
        uiState = uiState.copy(selectedArticle = article)
    }

    fun clearSelection() {
        uiState = uiState.copy(selectedArticle = null)
    }

    var paginationState = mutableStateOf(PaginationState<NewsArticle>())

    private var currentTabIndex = 0

    private val newsPaginator = DefaultPaginator(
        initialKey = null as String?,
        onLoadUpdated = { isLoading, isInitial ->
            paginationState.value = paginationState.value.copy(
                isLoading = isLoading,
                isInitialLoading = isInitial
            )
        },
        onRequest = { nextPage ->
            repository.getNews(currentTabIndex, nextPage)
        },
        getNextKey = { result ->
            result.lastOrNull()?.second
        },
        onError = { paginationState.value = paginationState.value.copy(error = it?.localizedMessage)},
        onSuccess = { newPairs, _ ->
            paginationState.value = paginationState.value.copy(
                items = paginationState.value.items + newPairs.map { it.first },
                endReached = newPairs.isEmpty() || newPairs.lastOrNull()?.second == null,
                error = null
            )
        }
    )

    fun loadNews(isRefresh: Boolean = false, index: Int) {

        if (currentTabIndex != index) {
            currentTabIndex = index
            paginationState.value = PaginationState()
            newsPaginator.reset()
        }
        viewModelScope.launch {
            newsPaginator.loadNextItems()

//            uiState = uiState.copy(isLoading = true, articles = emptyList())
//            uiState = if (isRefresh) {
//                uiState.copy(isRefreshing = true, errorMessage = null)
//            } else {
//                uiState.copy(isLoading = true, errorMessage = null)
//            }

//            var retryCount = 0
//            val maxRetries = 3
//            var success = false
//
//            while (retryCount < maxRetries && !success) {
//                when (val result = repository.getNews(index)) {
//                    is ApiResult.Success -> {
//                        if (result.data.isNotEmpty()) {
//                            uiState = uiState.copy(
//                                articles = result.data,
//                                isLoading = false,
//                                isRefreshing = false,
//                            )
//                            success = true
//                        } else {
//                            retryCount++
//                            if (retryCount < maxRetries) {
//                                delay(2000)
//                            } else {
//                                uiState = uiState.copy(
//                                    errorMessage = "No articles found after several attempts, try refreshing.",
//                                    isLoading = false,
//                                    isRefreshing = false
//                                )
//                            }
//                        }
//
//                    }
//
//                    is ApiResult.Error -> {
//                        retryCount++
//                        if (retryCount >= maxRetries) {
//                            uiState = uiState.copy(
//                                errorMessage = "Failed to load news. check internet connection",
//                                isLoading = false,
//                                isRefreshing = false
//                            )
//                        } else {
//                            delay(3000)
//                        }
//                    }
//                }
//            }
        }
    }

}