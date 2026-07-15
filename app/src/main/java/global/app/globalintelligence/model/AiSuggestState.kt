package global.app.globalintelligence.model

import kotlinx.serialization.Serializable

data class AiSuggestState(
    val isOpen: Boolean = false,
    val targetLength: Int = 100,
    val query: String = "",
    val suggestions: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@Serializable
data class SuggestionResponse(
    val suggestions: List<String>
)