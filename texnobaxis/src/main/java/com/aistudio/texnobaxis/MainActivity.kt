package com.aistudio.texnobaxis

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aistudio.texnonezaret.domain.TntAppConfig
import com.aistudio.texnonezaret.ui.TexnonezaretRoot

val XazineAppConfig = TntAppConfig(
    brandBadge = "XƏZİNƏ",
    headerTitle = "VIP Məlumat və Foto Seyfi",
    requireInterventionPassword = false,
    allowScreenshotToggleInSettings = true,
    defaultAllowScreenshots = false,
    enableUniversalMultiExcel = true,
    allowPhotoStampCustomization = true,
    useVipTheme = true,
    prefsName = "xazine_prefs",
    sheetFileName = "xazine_data_v1.json",
    multiSheetFileName = "xazine_multisheets_v1.json",
    vaultDirName = "xazine_vault_photos",
    exportSubdirName = "Xazine",
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        window.decorView.filterTouchesWhenObscured = true
        setContent {
            TexnonezaretRoot(config = XazineAppConfig)
        }
        findViewById<View>(android.R.id.content)?.filterTouchesWhenObscured = true
    }
}
