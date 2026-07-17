package global.app.globalintelligence.service.adsmanager

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

private const val TEST_ID = "ca-app-pub-3940256099942544/5224354917"

data class AdsState(
    val rewardedAd: RewardedAd? = null
)

object AdManager {


    private var rewardedAd: RewardedAd? = null
    private var isAdLoading = false

    fun isAdLoaded(): Boolean = rewardedAd != null

    fun loadRewardedAd(context: Context) {
        if (rewardedAd != null || isAdLoading) return

        isAdLoading = true
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(context, TEST_ID, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                rewardedAd = ad
                isAdLoading = false

                rewardedAd?.fullScreenContentCallback = object : FullScreenContentCallback() {

                    override fun onAdDismissedFullScreenContent() {
                        rewardedAd = null
                        loadRewardedAd(context)
                    }

                    override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                        rewardedAd = null
                    }
                }

            }

            override fun onAdFailedToLoad(p0: LoadAdError) {
                rewardedAd = null
                isAdLoading = false
            }
        })
    }

    fun showRewardedAd(activity: Activity, onRewardEarned: (Int) -> Unit, onAdNoReady: () -> Unit) {
        rewardedAd?.let { ad ->
            ad.show(activity) { rewardItem ->
                onRewardEarned(rewardItem.amount)
            }
        } ?: run {
            onAdNoReady()
            loadRewardedAd(activity)
        }
    }
}