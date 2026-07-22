package global.app.globalintelligence.service.adsmanager

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TEST_ID = "ca-app-pub-3940256099942544/5224354917"

data class AdsState(
    val rewardedAd: RewardedAd? = null,
    val isAdLoading: Boolean = false
)

class AdManager(
    private val context: Context
) {

    private var _uiState = MutableStateFlow(AdsState())
    val adsUiState = _uiState.asStateFlow()

    fun loadRewardedAd() {
        if (_uiState.value.rewardedAd != null || _uiState.value.isAdLoading) return

        _uiState.update { it.copy(isAdLoading = true) }
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(context, TEST_ID, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                _uiState.update { it.copy(rewardedAd = ad, isAdLoading = false) }

                ad.fullScreenContentCallback = object : FullScreenContentCallback() {

                    override fun onAdDismissedFullScreenContent() {
                        _uiState.update { it.copy(rewardedAd = null) }
                        loadRewardedAd()
                    }

                    override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                        _uiState.update { it.copy(rewardedAd = null) }
                    }
                }

            }

            override fun onAdFailedToLoad(p0: LoadAdError) {
                _uiState.update { it.copy(rewardedAd = null, isAdLoading = false) }
            }
        })
    }

    fun showRewardedAd(activity: Activity, onRewardEarned: (Int) -> Unit, onAdNoReady: () -> Unit) {
        _uiState.value.rewardedAd?.let { ad ->
            ad.show(activity) { rewardItem ->
                onRewardEarned(rewardItem.amount)
            }
        } ?: run {
            onAdNoReady()
            loadRewardedAd()
        }
    }
}