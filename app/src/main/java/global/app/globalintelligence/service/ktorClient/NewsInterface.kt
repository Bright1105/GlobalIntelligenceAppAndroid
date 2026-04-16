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
) : ApiResult<T> =
    try {
        val response = request()
        if (response.status.value in 200..299) {
            ApiResult.Success(response.body())
        } else {
            ApiResult.Error(response.bodyAsText(), response.status.value)
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message)
    }


interface NewsInterface {
    suspend fun getNews(index: Int): ApiResult<List<NewsArticle>>
}

private const val apikey = "apikey=pub_015a6267eca54e61964447f0948e86f7"
class NewsService : NewsInterface {
    override suspend fun getNews(index: Int): ApiResult<List<NewsArticle>> {
        val result: ApiResult<NewsData> = safeApiCall {
            when (index) {
                0 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/latest?$apikey")
                }
                1 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/crypto?$apikey")
                }
                2 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=entertainment")
                }
                3 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=sports")

                }
                4 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/market?$apikey")
                }
                5 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=technology")
                }
                6 -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=science")
                }
                else -> {
                    KtorNetworkClient.http.get("https://newsdata.io/api/1/sources?$apikey&category=health")
                }
            }
        }
        return when (result) {
            is ApiResult.Success -> {
                val domainList = result.data.results.toDomainList()
                ApiResult.Success(domainList)
            }
            is ApiResult.Error -> ApiResult.Error(result.message, result.code)
        }
    }
}