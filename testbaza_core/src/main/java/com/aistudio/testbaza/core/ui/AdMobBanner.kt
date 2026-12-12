package com.aistudio.testbaza.core.ui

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
import androidx.compose.runtime.getValue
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
import com.aistudio.testbaza.core.ui.theme.LocalVipColors
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

const val TESTBAZA_BANNER_AD_UNIT_ID = "ca-app-pub-1165627304413931/4308247685"

@Composable
fun AdMobBannerSection(
    adUnitId: String = TESTBAZA_BANNER_AD_UNIT_ID,
    modifier: Modifier = Modifier,
) {
    if (LocalInspectionMode.current) return

    val vip = LocalVipColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var adLoadFailed by remember(adUnitId) { mutableStateOf(false) }

    if (adLoadFailed) return

    Surface(
        color = vip.background,
        modifier = modifier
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
                val adView = remember(adUnitId, adWidthDp) {
                    runCatching {
                        AdView(context).apply {
                            this.adUnitId = adUnitId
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
