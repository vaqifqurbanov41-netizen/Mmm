package com.aistudio.testbaza.core.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean

const val TESTBAZA_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-1165627304413931/7616937307"
const val TESTBAZA_REWARDED_AD_UNIT_ID = "ca-app-pub-1165627304413931/6279804905"

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

class TestBazaAdController(
    private val appContext: Context,
) {
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var preferRewardedNext = true

    fun preloadAll() {
        preloadRewarded()
        preloadInterstitial()
    }

    private fun preloadInterstitial() {
        if (interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                appContext,
                TESTBAZA_INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                    }
                },
            )
        }.onFailure {
            isLoadingInterstitial = false
        }
    }

    private fun preloadRewarded() {
        if (rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                appContext,
                TESTBAZA_REWARDED_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoadingRewarded = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        isLoadingRewarded = false
                    }
                },
            )
        }.onFailure {
            isLoadingRewarded = false
        }
    }

    fun showNewTestImportAd(
        activity: Activity?,
        onContinue: () -> Unit,
    ) {
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            onContinue()
            return
        }

        val completed = AtomicBoolean(false)
        val finishOnce: () -> Unit = {
            if (completed.compareAndSet(false, true)) {
                onContinue()
            }
        }

        val showRewarded = (preferRewardedNext && rewardedAd != null) ||
            (!preferRewardedNext && interstitialAd == null && rewardedAd != null)

        if (showRewarded) {
            val ad = rewardedAd
            rewardedAd = null
            if (ad != null) {
                preferRewardedNext = false
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        preloadRewarded()
                        finishOnce()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        preloadRewarded()
                        finishOnce()
                    }
                }
                val launched = runCatching {
                    ad.show(activity) { _ ->
                        // Reward granted when user watches rewarded ad
                    }
                }.isSuccess
                if (!launched) {
                    preloadRewarded()
                    finishOnce()
                }
                return
            }
        }

        val inter = interstitialAd
        if (inter != null) {
            interstitialAd = null
            preferRewardedNext = true
            inter.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    preloadInterstitial()
                    finishOnce()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    preloadInterstitial()
                    finishOnce()
                }
            }
            val launched = runCatching { inter.show(activity) }.isSuccess
            if (!launched) {
                preloadInterstitial()
                finishOnce()
            }
            return
        }

        preloadAll()
        finishOnce()
    }
}
