package global.app.globalintelligence

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.initialize
import global.app.globalintelligence.data.AppContainer
import global.app.globalintelligence.data.DefaultAppContainer

class GlobalIntelligenceApplication : Application() {
    lateinit var container: AppContainer

    init {
        System.setProperty("firebase.appcheck.debug.token", "77245C85-D043-4D7F-89B4-DAA71BC1AD28")

    }
    override fun onCreate() {

        super.onCreate()
        println("DEBUG_CHECK: BuildConfig.DEBUG is ${BuildConfig.DEBUG}")
        Firebase.initialize(this)

        MobileAds.initialize(this) {}

        val factory = if (BuildConfig.DEBUG) {
            DebugAppCheckProviderFactory.getInstance()
        } else {
            PlayIntegrityAppCheckProviderFactory.getInstance()
        }


        Firebase.appCheck.installAppCheckProviderFactory(
            factory
        )
        container = DefaultAppContainer()
    }
}