package com.aistudio.testbaza.core.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

interface TestBazaAdsDelegate {
    fun preloadAll()

    fun showNewTestImportAd(
        activity: Activity?,
        onContinue: () -> Unit,
    )

    @Composable
    fun BannerSlot()
}

object NoOpTestBazaAdsDelegate : TestBazaAdsDelegate {
    override fun preloadAll() = Unit

    override fun showNewTestImportAd(
        activity: Activity?,
        onContinue: () -> Unit,
    ) {
        onContinue()
    }

    @Composable
    override fun BannerSlot() = Unit
}
