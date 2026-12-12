package com.aistudio.testbaza.core.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TestBazaAdsStatus(
    val isSupported: Boolean = false,
    val sdkReady: Boolean = false,
    val sdkStatusLabel: String = "Deaktivdir",
    val bannerStatusLabel: String = "Deaktivdir",
    val interstitialStatusLabel: String = "Deaktivdir",
    val rewardedStatusLabel: String = "Deaktivdir",
    val hasActiveError: Boolean = false,
)

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

interface TestBazaAdsDelegate {
    val adsStatus: StateFlow<TestBazaAdsStatus>

    fun preloadAll()

    fun refreshAds()

    fun showNewTestImportAd(
        activity: Activity?,
        onContinue: () -> Unit,
    )

    @Composable
    fun BannerSlot()
}

object NoOpTestBazaAdsDelegate : TestBazaAdsDelegate {
    private val _adsStatus = MutableStateFlow(TestBazaAdsStatus(isSupported = false))
    override val adsStatus: StateFlow<TestBazaAdsStatus> = _adsStatus.asStateFlow()

    override fun preloadAll() = Unit

    override fun refreshAds() = Unit

    override fun showNewTestImportAd(
        activity: Activity?,
        onContinue: () -> Unit,
    ) {
        onContinue()
    }

    @Composable
    override fun BannerSlot() = Unit
}
