package global.app.globalintelligence.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import global.app.globalintelligence.data.repository.Repository
import global.app.globalintelligence.data.repository.RepositoryImpl
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AccountServiceImpl
import global.app.globalintelligence.service.ktorClient.NewsInterface
import global.app.globalintelligence.service.ktorClient.NewsService

interface AppContainer {

    val repository: Repository
    val networkService: NewsInterface
    val accountService: AccountService
}

class  DefaultAppContainer : AppContainer {

    private val auth: FirebaseAuth by lazy {
        Firebase.auth
    }
    private val firestore: FirebaseFirestore by lazy {
        Firebase.firestore
    }
    private val fireStorage: FirebaseStorage by lazy {
        Firebase.storage
    }


    override val accountService: AccountService by lazy {
        AccountServiceImpl(auth, firestore, fireStorage)
    }
    override val repository: Repository by lazy {
        RepositoryImpl(networkService)
    }
    override val networkService: NewsInterface by lazy {
        NewsService()
    }
}