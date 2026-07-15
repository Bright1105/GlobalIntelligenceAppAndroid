package global.app.globalintelligence.data.repository

import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.service.ktorClient.ApiResult
import global.app.globalintelligence.service.ktorClient.NewsInterface

interface Repository {
    suspend fun getNews(index: Int, page: String? = null): Result<List<Pair<NewsArticle, String?>>>
}

class RepositoryImpl(
    private val newsInterface: NewsInterface
) : Repository {

    override suspend fun getNews(index: Int, page: String?): Result<List<Pair<NewsArticle, String?>>> {
        return newsInterface.getNews(index, page)
    }
}


