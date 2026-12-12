package com.aistudio.testbaza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aistudio.testbaza.core.ui.TestBazaRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val adsDelegate = AdMobTestBazaAdsDelegate.getInstance(applicationContext).apply {
            initializeSdk()
        }
        setContent {
            TestBazaRoot(adsDelegate = adsDelegate)
        }
    }
}
