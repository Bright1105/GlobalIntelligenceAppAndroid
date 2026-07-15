package global.app.globalintelligence.service.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class NewsData(
    val status: String,
    val totalResults: Int,
    val results: List<NewsDataItem>,
    val nextPage: String? = null
)

@Serializable
data class NewsDataItem(
    @SerialName("article_id")
    val articleId: String,
    @SerialName("title")
    val title: String,
    @SerialName("link")
    val link: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("content")
    val content: String? = null,
    @SerialName("pubDate")
    val pubDate: String? = null,
    @SerialName("image_url")
    val imageUrl: String? = null,
    @SerialName("video_url")
    val videoUrl: String? = null, // Changed from Any to String?
    @SerialName("source_id")
    val sourceId: String? = null,
    @SerialName("source_name")
    val sourceName: String? = null,
    @SerialName("source_icon")
    val sourceIcon: String? = null,
    @SerialName("source_url")
    val sourceUrl: String? = null,
    @SerialName("creator")
    val creator: List<String>? = emptyList(),
    @SerialName("keywords")
    val keywords: List<String>? = emptyList(),
    @SerialName("category")
    val category: List<String>? = emptyList(),
    @SerialName("country")
    val country: List<String>? = emptyList(),
    @SerialName("language")
    val language: String? = null,
    @SerialName("ai_org")
    val aiOrg: String? = null,
    @SerialName("ai_region")
    val aiRegion: String? = null,
    @SerialName("ai_summary")
    val aiSummary: String? = null,
    @SerialName("ai_tag")
    val aiTag: String? = null,
    @SerialName("sentiment")
    val sentiment: String? = null,
    @SerialName("sentiment_stats")
    val sentimentStats: String? = null,
    @SerialName("duplicate")
    val duplicate: Boolean = false,
    @SerialName("fetched_at")
    val fetchedAt: String? = null,
    @SerialName("pubDateTZ")
    val pubDateTZ: String? = null,
    @SerialName("source_priority")
    val sourcePriority: Int = 0,
    @SerialName("datatype")
    val datatype: String? = null
)