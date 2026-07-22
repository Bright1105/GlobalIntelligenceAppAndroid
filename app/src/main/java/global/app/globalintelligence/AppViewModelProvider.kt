package global.app.globalintelligence

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import global.app.globalintelligence.ui.screens.ads.RewardViewModel
import global.app.globalintelligence.ui.screens.followerAndFollowing.FollowViewModel
import global.app.globalintelligence.ui.screens.notification.NotificationViewModel
import global.app.globalintelligence.ui.screens.posts.PostViewModel
import global.app.globalintelligence.ui.screens.profile.ProfileLoginRegistrationViewModel
import global.app.globalintelligence.ui.screens.reels.ReelsViewModel
import global.app.globalintelligence.ui.screens.stories.StoriesViewModel


/**
 * Provides [ViewModelProvider.Factory] to create ViewModel for the entire app
 */
object AppViewModelProvider  {

    val Factory = viewModelFactory {

        initializer {
            ProfileLoginRegistrationViewModel(accountService = globalApp().container.accountService)
        }
        initializer {
            StoriesViewModel(repository = globalApp().container.repository, translationService = globalApp().container.translationService)
        }
        initializer {
            PostViewModel(accountService = globalApp().container.accountService,
                translationService = globalApp().container.translationService,
                generateService = globalApp().container.generateService
            )
        }

        initializer {
            ReelsViewModel(
                accountService = globalApp().container.accountService,
                application = globalApp()
            )
        }

        initializer { RewardViewModel(
            adManager = globalApp().container.adManager,
            accountService = globalApp().container.accountService
        ) }

        initializer { FollowViewModel(accountService = globalApp().container.accountService) }
        initializer { NotificationViewModel(accountService = globalApp().container.accountService) }
    }

}


/**
 * Extension function to query for [Application] object and return an instance of [Application]
 * Note: You usually need to cast this to your specific Application class (e.g., GlobalIntelligenceApplication)
 * to access your custom 'container'.
 */
fun CreationExtras.globalApp(): GlobalIntelligenceApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GlobalIntelligenceApplication)