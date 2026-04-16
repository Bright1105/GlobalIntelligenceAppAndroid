package global.app.globalintelligence

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import global.app.globalintelligence.ui.screens.profile.ProfileLoginRegistrationViewModel
import global.app.globalintelligence.ui.screens.stories.StoriesViewModel


/**
 * Provides [ViewModelProvider.Factory] to create ViewModel for the entire app
 */
object AppViewModelProvider  {

    val Factory = viewModelFactory {

        initializer {
            ProfileLoginRegistrationViewModel()
        }
        initializer {
            StoriesViewModel(repository = globalApp().container.repository)
        }

    }

}


/**
 * Extension function to query for [Application] object and return an instance of [Application]
 * Note: You usually need to cast this to your specific Application class (e.g., GlobalIntelligenceApplication)
 * to access your custom 'container'.
 */
fun CreationExtras.globalApp(): GlobalIntelligenceApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GlobalIntelligenceApplication)