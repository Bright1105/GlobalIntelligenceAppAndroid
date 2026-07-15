package global.app.globalintelligence.service.ktorClient

import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.model.toDomainList
import global.app.globalintelligence.service.dto.NewsData
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.selects.select

sealed class ApiResult<out T> {
    data class Success<T>(val data: T): ApiResult<T>()
    data class Error(val message: String?, val code: Int? = null) : ApiResult<Nothing>()
}

suspend inline fun <reified  T> safeApiCall(
    crossinline request: suspend () -> HttpResponse
) : Result<T> =
    try {
        val response = request()
        if (response.status.value in 200..299) {
            Result.success(response.body())
        } else {
            Result.failure(Exception(response.bodyAsText()))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }


interface NewsInterface {
    suspend fun getNews(index: Int, page: String? = null): Result<List<Pair<NewsArticle, String?>>>
}

private const val apikey = "apikey=pub_015a6267eca54e61964447f0948e86f7"
class NewsService : NewsInterface {
    override suspend fun getNews(index: Int, page: String?): Result<List<Pair<NewsArticle, String?>>> {
        val result: Result<NewsData> = safeApiCall {
            val pageParam = if (page != null) "&page=$page" else ""
            when (index) {
                0 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/latest?$apikey$pageParam")
                }
                1 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/crypto?$apikey$pageParam")
                }
                2 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=entertainment$pageParam")
                }
                3 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=sports$pageParam")

                }
                4 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/market?$apikey$pageParam")
                }
                5 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=technology$pageParam")
                }
                6 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=science$pageParam")
                }
                else -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=health$pageParam")
                }
            }
        }

        return result.map { newsData ->
            val nextPageToken = newsData.nextPage
            newsData.results.toDomainList().map { it to nextPageToken }
        }
    }
}