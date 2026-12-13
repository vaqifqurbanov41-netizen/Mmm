package com.aistudio.testbaza

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.testbaza.core.ui.TestBazaAdsDelegate
import com.aistudio.testbaza.core.ui.TestBazaAdsStatus
import com.aistudio.testbaza.core.ui.findActivity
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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdMobTestBazaAdsDelegate(
    private val appContext: Context,
) : TestBazaAdsDelegate {

    companion object {
        private const val TAG = "TestBazaAds"
        const val BANNER_AD_UNIT_ID = "ca-app-pub-1165627304413931/4308247685"
        const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-1165627304413931/7616937307"
        const val REWARDED_AD_UNIT_ID = "ca-app-pub-1165627304413931/6279804905"
        private const val BASE_RETRY_DELAY_MS = 12_000L
        private const val MAX_RETRY_DELAY_MS = 60_000L

        @Volatile
        private var instance: AdMobTestBazaAdsDelegate? = null

        fun getInstance(context: Context): AdMobTestBazaAdsDelegate {
            return instance ?: synchronized(this) {
                instance ?: AdMobTestBazaAdsDelegate(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val sdkInitialized = MutableStateFlow(false)
    private val bannerRefreshNonce = MutableStateFlow(0)
    private val _adsStatus = MutableStateFlow(
        TestBazaAdsStatus(
            isSupported = true,
            sdkReady = false,
            sdkStatusLabel = "Başladılır...",
            bannerStatusLabel = "SDK gözlənilir...",
            interstitialStatusLabel = "SDK gözlənilir...",
            rewardedStatusLabel = "SDK gözlənilir...",
        )
    )
    override val adsStatus: StateFlow<TestBazaAdsStatus> = _adsStatus.asStateFlow()

    private var initInProgress = false
    private var networkCallbackRegistered = false
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingRewarded = false
    private var interstitialRetryCount = 0
    private var rewardedRetryCount = 0
    private var preferRewardedNext = true

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun ensureNetworkAutoReload() {
        if (networkCallbackRegistered) return
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        val registered = runCatching {
            cm.registerNetworkCallback(
                request,
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        runOnMain {
                            refreshAds()
                        }
                    }
                },
            )
        }.isSuccess
        if (registered) {
            networkCallbackRegistered = true
        }
    }

    fun initializeSdk() {
        runOnMain {
            ensureNetworkAutoReload()
            if (sdkInitialized.value) {
                preloadAll()
                return@runOnMain
            }
            if (initInProgress) return@runOnMain
            initInProgress = true
            _adsStatus.update {
                it.copy(
                    sdkStatusLabel = "AdMob SDK başladılır...",
                    hasActiveError = false,
                )
            }
            runCatching {
                MobileAds.initialize(appContext) { initStatus ->
                    runOnMain {
                        initInProgress = false
                        sdkInitialized.value = true
                        val gmaAdapter = initStatus.adapterStatusMap["com.google.android.gms.ads.MobileAds"]
                        val sdkMsg = if (gmaAdapter != null) {
                            "Hazırdır (${gmaAdapter.initializationState.name})"
                        } else {
                            "Hazırdır"
                        }
                        _adsStatus.update {
                            it.copy(
                                sdkReady = true,
                                sdkStatusLabel = sdkMsg,
                                hasActiveError = false,
                            )
                        }
                        preloadAll()
                    }
                }
            }.onFailure { err ->
                initInProgress = false
                Log.w(TAG, "MobileAds.initialize failed: ${err.message}", err)
                _adsStatus.update {
                    it.copy(
                        sdkReady = false,
                        sdkStatusLabel = "SDK Xətası: ${err.message ?: "Naməlum"}",
                        hasActiveError = true,
                    )
                }
            }
        }
    }

    override fun preloadAll() {
        runOnMain {
            if (!sdkInitialized.value) {
                initializeSdk()
                return@runOnMain
            }
            preloadRewarded()
            preloadInterstitial()
        }
    }

    override fun refreshAds() {
        runOnMain {
            interstitialRetryCount = 0
            rewardedRetryCount = 0
            if (!sdkInitialized.value) {
                initInProgress = false
                initializeSdk()
            } else {
                preloadRewarded()
                preloadInterstitial()
            }
            bannerRefreshNonce.update { it + 1 }
        }
    }

    private fun retryDelayForAttempt(attempt: Int): Long {
        val factor = attempt.coerceIn(1, 5)
        return (BASE_RETRY_DELAY_MS * factor).coerceAtMost(MAX_RETRY_DELAY_MS)
    }

    private fun formatLoadAdError(error: LoadAdError): String {
        val reason = when (error.code) {
            AdRequest.ERROR_CODE_INTERNAL_ERROR -> "Daxili xəta"
            AdRequest.ERROR_CODE_INVALID_REQUEST -> "Yanlış sorğu / ID xətası"
            AdRequest.ERROR_CODE_NETWORK_ERROR -> "Şəbəkə / DNS xətası (AdBlock və ya VPN-i yoxlayın)"
            AdRequest.ERROR_CODE_NO_FILL -> "Reklam tapılmadı (No fill — yeni AdMob ID / Play Store)"
            AdRequest.ERROR_CODE_APP_ID_MISSING -> "App ID çatışmır"
            else -> error.message
        }
        return "Xəta ${error.code}: $reason"
    }

    private fun preloadInterstitial() {
        if (!sdkInitialized.value || interstitialAd != null || isLoadingInterstitial) return
        isLoadingInterstitial = true
        _adsStatus.update { it.copy(interstitialStatusLabel = "Yüklənir...") }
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
                        _adsStatus.update {
                            it.copy(interstitialStatusLabel = "Hazırdır (Yükləndi)")
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Interstitial failed (${error.code}): ${error.message}")
                        interstitialAd = null
                        isLoadingInterstitial = false
                        interstitialRetryCount++
                        _adsStatus.update {
                            it.copy(
                                interstitialStatusLabel = formatLoadAdError(error),
                                hasActiveError = true,
                            )
                        }
                        val delayMs = retryDelayForAttempt(interstitialRetryCount)
                        scope.launch {
                            delay(delayMs)
                            preloadInterstitial()
                        }
                    }
                },
            )
        }.onFailure { err ->
            isLoadingInterstitial = false
            _adsStatus.update {
                it.copy(
                    interstitialStatusLabel = "Yükləmə xətası: ${err.message ?: "Naməlum"}",
                    hasActiveError = true,
                )
            }
        }
    }

    private fun preloadRewarded() {
        if (!sdkInitialized.value || rewardedAd != null || isLoadingRewarded) return
        isLoadingRewarded = true
        _adsStatus.update { it.copy(rewardedStatusLabel = "Yüklənir...") }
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
                        _adsStatus.update {
                            it.copy(rewardedStatusLabel = "Hazırdır (Yükləndi)")
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w(TAG, "Rewarded failed (${error.code}): ${error.message}")
                        rewardedAd = null
                        isLoadingRewarded = false
                        rewardedRetryCount++
                        _adsStatus.update {
                            it.copy(
                                rewardedStatusLabel = formatLoadAdError(error),
                                hasActiveError = true,
                            )
                        }
                        val delayMs = retryDelayForAttempt(rewardedRetryCount)
                        scope.launch {
                            delay(delayMs)
                            preloadRewarded()
                        }
                    }
                },
            )
        }.onFailure { err ->
            isLoadingRewarded = false
            _adsStatus.update {
                it.copy(
                    rewardedStatusLabel = "Yükləmə xətası: ${err.message ?: "Naməlum"}",
                    hasActiveError = true,
                )
            }
        }
    }

    override fun showNewTestImportAd(
        activity: Activity?,
        onContinue: () -> Unit,
    ) {
        runOnMain {
            if (activity == null || activity.isFinishing || activity.isDestroyed) {
                onContinue()
                return@runOnMain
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
                            _adsStatus.update {
                                it.copy(rewardedStatusLabel = "Göstərmə xətası: ${adError.message}")
                            }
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
                    return@runOnMain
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
                        _adsStatus.update {
                            it.copy(interstitialStatusLabel = "Göstərmə xətası: ${adError.message}")
                        }
                        preloadInterstitial()
                        finishOnce()
                    }
                }
                val launched = runCatching { inter.show(activity) }.isSuccess
                if (!launched) {
                    preloadInterstitial()
                    finishOnce()
                }
                return@runOnMain
            }

            interstitialRetryCount = 0
            rewardedRetryCount = 0
            preloadAll()
            finishOnce()
        }
    }

    @Composable
    override fun BannerSlot() {
        if (LocalInspectionMode.current) return

        val isReady by sdkInitialized.collectAsStateWithLifecycle()
        val refreshNonce by bannerRefreshNonce.collectAsStateWithLifecycle()
        val lifecycleOwner = LocalLifecycleOwner.current
        var adLoadFailed by remember { mutableStateOf(false) }
        var retryCount by remember { mutableIntStateOf(0) }

        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    if (adLoadFailed) {
                        adLoadFailed = false
                        retryCount++
                    }
                    preloadAll()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        LaunchedEffect(refreshNonce) {
            if (refreshNonce > 0) {
                adLoadFailed = false
                retryCount++
            }
        }

        LaunchedEffect(adLoadFailed, retryCount) {
            if (adLoadFailed) {
                delay(retryDelayForAttempt(retryCount + 1))
                retryCount++
                adLoadFailed = false
            }
        }

        if (!isReady || adLoadFailed) return

        val vip = LocalVipColors.current
        val context = LocalContext.current
        val density = LocalDensity.current
        val hostContext = remember(context) { context.findActivity() ?: context }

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
                    val rawWidthDp = maxWidth.value.toInt()
                    if (rawWidthDp < 240) return@BoxWithConstraints

                    val adWidthDp = rawWidthDp.coerceIn(320, 728)
                    val adaptiveSize = remember(hostContext, adWidthDp) {
                        AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                            hostContext,
                            adWidthDp,
                        )
                    }
                    val adHeightDp = remember(adaptiveSize, hostContext, density) {
                        val px = adaptiveSize.getHeightInPixels(hostContext)
                        if (px > 0) {
                            with(density) { px.toDp() }.coerceAtLeast(50.dp)
                        } else {
                            50.dp
                        }
                    }

                    val adView = remember(hostContext, adWidthDp, retryCount, refreshNonce) {
                        _adsStatus.update { it.copy(bannerStatusLabel = "Yüklənir...") }
                        runCatching {
                            AdView(hostContext).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.WRAP_CONTENT,
                                )
                                adUnitId = BANNER_AD_UNIT_ID
                                setAdSize(adaptiveSize)
                                adListener = object : AdListener() {
                                    override fun onAdLoaded() {
                                        adLoadFailed = false
                                        requestLayout()
                                        invalidate()
                                        _adsStatus.update {
                                            it.copy(
                                                bannerStatusLabel = "Göstərilir (Yükləndi)",
                                                hasActiveError = false,
                                            )
                                        }
                                    }

                                    override fun onAdFailedToLoad(error: LoadAdError) {
                                        Log.w(TAG, "Banner failed (${error.code}): ${error.message}")
                                        _adsStatus.update {
                                            it.copy(
                                                bannerStatusLabel = formatLoadAdError(error),
                                                hasActiveError = true,
                                            )
                                        }
                                        adLoadFailed = true
                                    }
                                }
                                loadAd(AdRequest.Builder().build())
                            }
                        }.getOrNull()
                    }

                    if (adView == null) {
                        _adsStatus.update {
                            it.copy(
                                bannerStatusLabel = "AdView yaradıla bilmədi",
                                hasActiveError = true,
                            )
                        }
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
                            .fillMaxWidth()
                            .height(adHeightDp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AndroidView(
                            factory = { adView },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(adHeightDp),
                        )
                    }
                }
            }
        }
    }
}
