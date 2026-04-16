package global.app.globalintelligence.data.repository

import global.app.globalintelligence.model.NewsArticle
import global.app.globalintelligence.service.ktorClient.ApiResult
import global.app.globalintelligence.service.ktorClient.NewsInterface

interface Repository {
    suspend fun getNews(index: Int): ApiResult<List<NewsArticle>>
}

class RepositoryImpl(
    private val newsInterface: NewsInterface
) : Repository {

    override suspend fun getNews(index: Int): ApiResult<List<NewsArticle>> {
        return newsInterface.getNews(index)
    }
}


