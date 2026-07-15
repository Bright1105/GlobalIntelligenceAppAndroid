package global.app.globalintelligence.model

import global.app.globalintelligence.service.dto.NewsDataItem


data class NewsArticle(
    val id: String,
    val title: String,
    val link: String,
    val description: String,
    val content: String,
    val publishedAt: String,
    val imageUrl: String?,
    val author: String,
    val sourceName: String,
    val sourceIconUrl: String?,
    val category: String,
    val aiSummary: String?,
    val sentiment: String
)

fun NewsDataItem.toDomain(): NewsArticle {
    return NewsArticle(
        id = articleId,
        title = title,
        link = link,
        // Fallback to empty string or title if description is null
        description = description ?: "",
        content = content ?: "No content available",
        publishedAt = pubDate ?: "Recently",
        imageUrl = imageUrl,
        // Convert List<String> of creators to a single comma-separated string
        author = creator?.joinToString(", ") ?: sourceName ?: "Unknown Author",
        sourceName = sourceName ?: "General News",
        sourceIconUrl = sourceIcon,
        // Pick the first category if available
        category = category?.firstOrNull() ?: "General",
        aiSummary = aiSummary,
        sentiment = sentiment ?: "Neutral"
    )
}

fun List<NewsDataItem>.toDomainList(): List<NewsArticle> {
    return this.map { it.toDomain() }
}