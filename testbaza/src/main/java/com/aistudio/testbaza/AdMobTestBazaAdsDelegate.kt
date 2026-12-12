package com.aistudio.testbaza

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.testbaza.core.ui.TestBazaAdsDelegate
import com.aistudio.testbaza.core.ui.theme.LocalVipColors
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AdMobTestBazaAdsDelegate(
    private val appContext: Context,
) : TestBazaAdsDelegate {

    companion object {
        private const val TAG = "TestBazaAds"
        const val BANNER_AD_UNIT_ID = "ca-app-pub-1165627304413931/4308247685"
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-1165627304413931/7616937307"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-1165627304413931/6279804905"
        private const val RETRY_DELAY_MS = 15_000L
        private const val MAX_RETRY_ATTEMPTS = 4
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sdkInitialized = MutableStateFlow(false)
    private var initRequested = false

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var interstitialRetryCount = 0
    private var rewardedRetryCount = 0
    private var preferRewardedNext = true

    fun initializeSdk() {
        if (initRequested) return
        initRequested = true
        scope.launch(Dispatchers.IO) {
            runCatching {
                MobileAds.initialize(appContext) {
                    scope.launch {
                        sdkInitialized.value = true
                        preloadAll()
                    }
                }
            }.onFailure { err ->
                Log.w(TAG, "MobileAds.initialize failed: ${err.message}")
            }
        }
    }

    override fun preloadAll() {
        if (!initRequested) {
            initializeSdk()
            return
        }
        if (!sdkInitialized.value) return
        preloadRewarded()
        preloadInterstitial()
    }

    private fun preloadInterstitial() {
        if (!sdkInitialized.value || interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        runCatching {
            InterstitialAd.load(
                appContext,
                INTERSTITIAL_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                        interstitialRetryCount = 0
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial failed (${error.code}): ${error.message}")
                        interstitialAd = null
                        isLoadingInterstitial = false
                        if (interstitialRetryCount < MAX_RETRY_ATTEMPTS) {
                            interstitialRetryCount++
                            scope.launch {
                                delay(RETRY_DELAY_MS)
                                preloadInterstitial()
                            }
                        }
                    }
                },
            )
        }.onFailure {
            isLoadingInterstitial = false
        }
    }

    private fun preloadRewarded() {
        if (!sdkInitialized.value || rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        runCatching {
            RewardedAd.load(
                appContext,
                REWARDED_AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                        isLoadingRewarded = false
                        rewardedRetryCount = 0
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Rewarded failed (${error.code}): ${error.message}")
                        rewardedAd = null
                        isLoadingRewarded = false
                        if (rewardedRetryCount < MAX_RETRY_ATTEMPTS) {
                            rewardedRetryCount++
                            scope.launch {
                                delay(RETRY_DELAY_MS)
                                preloadRewarded()
                            }
                        }
                    }
                },
            )
        }.onFailure {
            isLoadingRewarded = false
        }
    }

    override fun showNewTestImportAd(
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
                        rewardedRetryCount = 0
                        preloadRewarded()
                        finishOnce()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        preloadRewarded()
                        finishOnce()
                    }
                }
                val launched = runCatching {
                    ad.show(activity) { _ -> }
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
                    interstitialRetryCount = 0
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

        interstitialRetryCount = 0
        rewardedRetryCount = 0
        preloadAll()
        finishOnce()
    }

    @Composable
    override fun BannerSlot() {
        if (LocalInspectionMode.current) return

        val isReady by sdkInitialized.collectAsStateWithLifecycle()
        if (!isReady) return

        val vip = LocalVipColors.current
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        var adLoadFailed by remember { mutableStateOf(false) }
        var retryCount by remember { mutableIntStateOf(0) }

        LaunchedEffect(adLoadFailed, retryCount) {
            if (adLoadFailed && retryCount < MAX_RETRY_ATTEMPTS) {
                delay(RETRY_DELAY_MS)
                retryCount++
                adLoadFailed = false
            }
        }

        if (adLoadFailed) return

        Surface(
            color = vip.background,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admob_banner_container"),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = vip.border.copy(alpha = 0.7f))
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val adWidthDp = maxWidth.value.toInt().coerceIn(320, 728)
                    val adView = remember(adWidthDp, retryCount) {
                        runCatching {
                            AdView(context).apply {
                                adUnitId = BANNER_AD_UNIT_ID
                                val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                                    context,
                                    adWidthDp,
                                )
                                setAdSize(adaptiveSize)
                                adListener = object : AdListener() {
                                    override fun onAdLoaded() {
                                        adLoadFailed = false
                                    }

                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        Log.w(TAG, "Banner failed (${error.code}): ${error.message}")
                                        adLoadFailed = true
                                    }
                                }
                                loadAd(AdRequest.Builder().build())
                            }
                        }.getOrNull()
                    }

                    if (adView == null) {
                        adLoadFailed = true
                        return@BoxWithConstraints
                    }

                    DisposableEffect(adView, lifecycleOwner) {
                        val observer = LifecycleEventObserver { _, event ->
                            when (event) {
                                Lifecycle.Event.ON_RESUME -> runCatching { adView.resume() }
                                Lifecycle.Event.ON_PAUSE -> runCatching { adView.pause() }
                                else -> Unit
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            lifecycleOwner.lifecycle.removeObserver(observer)
                            runCatching { adView.destroy() }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        AndroidView(
                            factory = { adView },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
