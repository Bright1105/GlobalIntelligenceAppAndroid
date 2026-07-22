package global.app.globalintelligence.ui.screens.ads

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import global.app.globalintelligence.service.adsmanager.AdManager
import global.app.globalintelligence.service.firebase.AccountService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RewardUiState(
    val totalCredits: Int = 1250,
    val earnedToday: Int  = 126
)

class RewardViewModel(
    private val adManager: AdManager,
    private val accountService: AccountService
) : ViewModel() {

    val adsState = adManager.adsUiState

    init {
        adManager.loadRewardedAd()
    }

    private val _creditsState = MutableStateFlow(RewardUiState())
    val creditsState = _creditsState.asStateFlow()

    fun onRewardEarned(amount: Int) {
        _creditsState.update { it.copy(
            totalCredits = it.totalCredits + amount,
            earnedToday = it.earnedToday + amount
        ) }

        // TODO: Presist rewards to firestore using accountService
    }

    fun showAd(activity: Activity, onAdNotReady: () -> Unit) {
        adManager.showRewardedAd(
            activity = activity,
            onRewardEarned = { amount -> onRewardEarned(amount) },
            onAdNoReady = onAdNotReady
        )
    }

}