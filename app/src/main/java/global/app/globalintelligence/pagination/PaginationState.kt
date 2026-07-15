package global.app.globalintelligence.pagination

data class PaginationState<T>(
    val items: List<T> = emptyList(),
  //  val page: Int = 0,
    val isLoading: Boolean = false,
    val isInitialLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null
)


interface Paginator<Key, Item> {
    suspend fun loadNextItems()
    fun reset()
}


class DefaultPaginator<Key, Item>(
    private val initialKey: Key,
    private val onLoadUpdated: (Boolean, Boolean) -> Unit,
    private val onRequest: suspend (nextKey: Key) -> Result<List<Item>>,
    private val getNextKey: suspend (List<Item>) -> Key,
    private val onError: suspend (Throwable?) -> Unit,
    private val onSuccess: suspend (items: List<Item>, newKey: Key) -> Unit
): Paginator<Key, Item> {

    private var currentKey = initialKey
    var isMakingRequest = false

    override suspend fun loadNextItems() {
        if (isMakingRequest) return

        isMakingRequest = true
        val isInitial = currentKey == initialKey
        onLoadUpdated(true, isInitial)
        val result = onRequest(currentKey)
        isMakingRequest = false

        val items = result.getOrElse {
            onError(it)
            onLoadUpdated(false, false)
            return
        }

        currentKey = getNextKey(items)
        onSuccess(items, currentKey)
        onLoadUpdated(false, false)
    }

    override fun reset() {
        currentKey = initialKey
    }
}