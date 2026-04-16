package global.app.globalintelligence.data

import global.app.globalintelligence.data.repository.Repository
import global.app.globalintelligence.data.repository.RepositoryImpl
import global.app.globalintelligence.service.ktorClient.NewsInterface
import global.app.globalintelligence.service.ktorClient.NewsService

interface AppContainer {

    val repository: Repository
    val networkService: NewsInterface
}

class  DefaultAppContainer : AppContainer {


    override val repository: Repository by lazy {
        RepositoryImpl(networkService)
    }
    override val networkService: NewsInterface by lazy {
        NewsService()
    }
}