package global.app.globalintelligence

import android.app.Application
import global.app.globalintelligence.data.AppContainer
import global.app.globalintelligence.data.DefaultAppContainer

class GlobalIntelligenceApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}