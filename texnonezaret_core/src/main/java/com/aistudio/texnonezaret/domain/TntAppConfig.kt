package com.aistudio.texnonezaret.domain

data class TntAppConfig(
    val brandBadge: String = "TNT",
    val headerTitle: String = "Texniki baxış axtarışı",
    val requireInterventionPassword: Boolean = true,
    val allowScreenshotToggleInSettings: Boolean = false,
    val defaultAllowScreenshots: Boolean = false,
    val enableUniversalMultiExcel: Boolean = false,
    val allowPhotoStampCustomization: Boolean = false,
    val useVipTheme: Boolean = false,
    val prefsName: String = "texnonezaret_prefs",
    val sheetFileName: String = "texnonezaret_data_v2.json",
    val multiSheetFileName: String = "texnonezaret_multisheets_v1.json",
    val vaultDirName: String = "tnt_vault_photos",
    val exportSubdirName: String = "TNT",
)
