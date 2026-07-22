package global.app.globalintelligence.ui.screens.stories

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import global.app.globalintelligence.data.repository.Repository
import global.app.globalintelligence.model.Comment
import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.model.PreviousTranslation
import global.app.globalintelligence.pagination.DefaultPaginator
import global.app.globalintelligence.pagination.PaginationState
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AuthResult
import global.app.globalintelligence.service.ktorClient.ApiResult
import global.app.globalintelligence.service.translation.AvailableLanguage
import global.app.globalintelligence.service.translation.TranslationResult
import global.app.globalintelligence.service.translation.TranslationService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoriesUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val articles: List<NewsArticle> = emptyList(),
    val errorMessage: String? = null,
    val selectedArticle: NewsArticle? = null,


    val translationLoading: Boolean = false,
    val translatedResult: TranslationResult = TranslationResult(),
    val availableLanguages: List<AvailableLanguage> = emptyList(),
    val loadLanguages: Boolean = false,

    val currentTranslation: PreviousTranslation? = null,
    val previousTranslations: List<PreviousTranslation> = emptyList(),
    val clearingTranslations: Boolean = false
)


class StoriesViewModel(
    private val repository: Repository,
    private val translationService: TranslationService
) : ViewModel() {

    private val _uiState = MutableStateFlow(StoriesUiState())
    val uiState = _uiState.asStateFlow()


    fun selectArticle(article: NewsArticle) {
        _uiState.value = _uiState.value.copy(selectedArticle = article)
    }

    fun clearSelection() {
        _uiState.value = _uiState.value.copy(selectedArticle = null)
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

    private val SEPARATOR = "[SEP]"

    fun translateText(
        title: String,
        text: String,
        targetName: String,
        targetCode: String,
        sourceName: String?
    ) {
        _uiState.update { it.copy(translationLoading = true) }
        viewModelScope.launch {
            val combinedInput = "$title$SEPARATOR$text"
            translationService.translateTextStories(text = combinedInput,
                targetCode = targetCode,
                sourceName = sourceName ?: "Detect",
                targetName = targetName,
            )
                .onSuccess { translated ->
                    val parts = translated.split(SEPARATOR)
                    val finalTitle = parts.getOrNull(0)?.trim() ?: ""
                    val finalContent = parts.getOrNull(1)?.trim() ?: ""
                    val result = PreviousTranslation(
                        targetLangCode = targetCode.uppercase(),
                        targetLangName = targetName,
                        translatedTitle = finalTitle,
                        translatedText = finalContent,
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



}