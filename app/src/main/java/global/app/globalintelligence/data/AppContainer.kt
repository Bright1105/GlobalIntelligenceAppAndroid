package global.app.globalintelligence.data

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.ai.FirebaseAI
import com.google.firebase.ai.ai
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.functions
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import global.app.globalintelligence.data.repository.Repository
import global.app.globalintelligence.data.repository.RepositoryImpl
import global.app.globalintelligence.service.adsmanager.AdManager
import global.app.globalintelligence.service.firebase.AccountService
import global.app.globalintelligence.service.firebase.AccountServiceImpl
import global.app.globalintelligence.service.generate.GenerateService
import global.app.globalintelligence.service.generate.GenerateServiceImpl
import global.app.globalintelligence.service.ktorClient.NewsInterface
import global.app.globalintelligence.service.ktorClient.NewsService
import global.app.globalintelligence.service.translation.TranslationImpl
import global.app.globalintelligence.service.translation.TranslationService

interface AppContainer {

    val repository: Repository
    val networkService: NewsInterface
    val accountService: AccountService
    val translationService: TranslationService

    val generateService: GenerateService

    val adManager: AdManager
}

class  DefaultAppContainer(context: Context) : AppContainer {

    override val adManager: AdManager by lazy {
        AdManager(context)
    }
    private val auth: FirebaseAuth by lazy {
        Firebase.auth
    }
    private val firestore: FirebaseFirestore by lazy {
        Firebase.firestore
    }
    private val fireStorage: FirebaseStorage by lazy {
        Firebase.storage
    }

    private val firebaseFunction: FirebaseFunctions by lazy {
        Firebase.functions
    }


    override val generateService: GenerateService by lazy {
        GenerateServiceImpl()
    }
    override val translationService: TranslationService by lazy {
        TranslationImpl(firebaseFunction, auth, firestore)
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