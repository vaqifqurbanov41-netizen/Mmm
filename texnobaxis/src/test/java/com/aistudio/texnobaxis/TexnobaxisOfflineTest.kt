package com.aistudio.texnobaxis

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import com.aistudio.texnonezaret.data.PhotoStampConfig
import com.aistudio.texnonezaret.data.TexnonezaretStorage
import com.aistudio.texnonezaret.data.ThemeMode
import com.aistudio.texnonezaret.data.TntPhotoProcessor
import com.aistudio.texnonezaret.data.TntPhotoWatermarkFormatter
import com.aistudio.texnonezaret.domain.ExcelFileDocument
import com.aistudio.texnonezaret.domain.TexnonezaretEngine
import com.aistudio.texnonezaret.domain.UniversalExcelEngine
import com.aistudio.texnonezaret.ui.PinFlowMode
import com.aistudio.texnonezaret.ui.TexnonezaretViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.TIRAMISU])
class TexnobaxisOfflineTest {

    @Test
    fun configEnablesVipXazineFeaturesAndDisablesInterventionPassword() {
        assertFalse(XazineAppConfig.requireInterventionPassword)
        assertTrue(XazineAppConfig.allowScreenshotToggleInSettings)
        assertFalse(XazineAppConfig.defaultAllowScreenshots)
        assertTrue(XazineAppConfig.enableUniversalMultiExcel)
        assertTrue(XazineAppConfig.allowPhotoStampCustomization)
        assertTrue(XazineAppConfig.useVipTheme)
        assertEquals("XƏZİNƏ", XazineAppConfig.brandBadge)
        assertEquals("xazine_prefs", XazineAppConfig.prefsName)
        assertEquals("Xazine", XazineAppConfig.exportSubdirName)
    }

    @Test
    fun manifestIsStrictlyOfflineWithNoNetworkPermissions() {
        val app = RuntimeEnvironment.getApplication()
        @Suppress("DEPRECATION")
        val pkgInfo = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS)
        val permissions = pkgInfo.requestedPermissions?.toSet().orEmpty()

        assertFalse(Manifest.permission.INTERNET in permissions)
        assertFalse(Manifest.permission.ACCESS_NETWORK_STATE in permissions)
        assertTrue(Manifest.permission.CAMERA in permissions)
        assertTrue(Manifest.permission.ACCESS_FINE_LOCATION in permissions)
        assertTrue(Manifest.permission.ACCESS_COARSE_LOCATION in permissions)
    }

    @Test
    fun storagePersistsScreenshotAndPhotoStampSettingsIndependently() {
        val app = RuntimeEnvironment.getApplication()
        val storage = TexnonezaretStorage(
            context = app,
            prefsName = XazineAppConfig.prefsName,
            sheetFileName = XazineAppConfig.sheetFileName,
            multiSheetFileName = XazineAppConfig.multiSheetFileName,
        )
        assertFalse(storage.isAllowScreenshotsEnabled(XazineAppConfig.defaultAllowScreenshots))
        storage.setAllowScreenshotsEnabled(true)
        assertTrue(storage.isAllowScreenshotsEnabled(XazineAppConfig.defaultAllowScreenshots))
        storage.setAllowScreenshotsEnabled(false)
        assertFalse(storage.isAllowScreenshotsEnabled(XazineAppConfig.defaultAllowScreenshots))

        val customStamp = PhotoStampConfig(
            showDate = false,
            showTime = true,
            showCoordinates = false,
            showCustomNote = true,
            showBadge = false,
            defaultCustomNote = "Obyekt-7",
        )
        storage.setPhotoStampConfig(customStamp)
        val restored = storage.getPhotoStampConfig()
        assertFalse(restored.showDate)
        assertTrue(restored.showTime)
        assertFalse(restored.showCoordinates)
        assertTrue(restored.showCustomNote)
        assertFalse(restored.showBadge)
        assertEquals("Obyekt-7", restored.defaultCustomNote)
    }

    @Test
    fun multiFileSearchReturnsSelectedHeadersAndHeaderlessColumnRowCoordinates() {
        val headeredFile = ExcelFileDocument(
            id = "doc_1",
            fileName = "musteriler.xlsx",
            raw = listOf(
                listOf("Ad Soyad", "Telefon", "Şəhər"),
                listOf("Vaqif Qurbanov", "+994501112233", "Bakı"),
                listOf("Rəşad Əliyev", "+994559998877", "Gəncə"),
            ),
            hasHeaderRow = true,
            headerRowIndex = 0,
            selectedColumns = setOf(0, 2),
        )

        val headerlessRaw = listOf(
            listOf("KOD-441", "Anbar A", "1250 AZN"),
            listOf("KOD-882", "Anbar B", "3400 AZN"),
        )
        val detected = UniversalExcelEngine.detectHeaderRow(headerlessRaw)
        assertFalse(detected.first)

        val headerlessFile = ExcelFileDocument(
            id = "doc_2",
            fileName = "anbar.csv",
            raw = headerlessRaw,
            hasHeaderRow = false,
            headerRowIndex = 0,
            selectedColumns = emptySet(),
        )

        val headerOutcome = UniversalExcelEngine.searchAcrossFiles(
            files = listOf(headeredFile, headerlessFile),
            query = "Bakı",
        )
        assertEquals(1, headerOutcome.totalHitsCount)
        val hit1 = headerOutcome.hits.first()
        assertEquals("musteriler.xlsx", hit1.fileName)
        assertEquals(2, hit1.rowNumber1Based)
        assertEquals("Şəhər", hit1.matchedCells.first().headerTitle)
        assertEquals(3, hit1.matchedCells.first().columnNumber1Based)
        assertEquals("C", hit1.matchedCells.first().columnLetter)

        // Selected columns filter excludes Telefon (col 1) on doc_1
        val filteredOutOutcome = UniversalExcelEngine.searchAcrossFiles(
            files = listOf(headeredFile),
            query = "501112233",
        )
        assertEquals(0, filteredOutOutcome.totalHitsCount)

        // Headerless file search returns exact column number, column letter, and row number
        val headerlessOutcome = UniversalExcelEngine.searchAcrossFiles(
            files = listOf(headeredFile, headerlessFile),
            query = "Anbar B",
        )
        assertEquals(1, headerlessOutcome.totalHitsCount)
        val hit2 = headerlessOutcome.hits.first()
        assertEquals("anbar.csv", hit2.fileName)
        assertEquals(2, hit2.rowNumber1Based)
        assertNull(hit2.matchedCells.first().headerTitle)
        assertEquals(2, hit2.matchedCells.first().columnNumber1Based)
        assertEquals("B", hit2.matchedCells.first().columnLetter)
        assertTrue(hit2.matchedCells.first().locationLabel().contains("2-ci sütun (B)"))
    }

    @Test
    fun photoStampConfigControlsWatermarkSegmentsAndFooterHeight() {
        val segmentsTimeOnly = TntPhotoWatermarkFormatter.buildPreviewSegments(
            stampConfig = PhotoStampConfig(
                showDate = false,
                showTime = true,
                showCoordinates = false,
                showCustomNote = false,
                showBadge = false,
            ),
            badgeText = XazineAppConfig.brandBadge,
            timestampText = "09/12/2026 14:35:08",
            coordinatesStripText = "40.40926, 49.86709",
            customNote = "Qeyd",
        )
        assertEquals(listOf("14:35:08"), segmentsTimeOnly)

        val app = RuntimeEnvironment.getApplication()
        val tmpInput = File(app.cacheDir, "test_input_${System.currentTimeMillis()}.jpg")
        val srcBmp = Bitmap.createBitmap(200, 120, Bitmap.Config.ARGB_8888)
        FileOutputStream(tmpInput).use { out ->
            srcBmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }
        srcBmp.recycle()

        try {
            val noStampBytes = TntPhotoProcessor.processAndStampPhoto(
                sourceFile = tmpInput,
                timestampText = "09/12/2026 14:35:08",
                coordinatesStripText = "40.40926, 49.86709",
                plateTag = "Qeyd",
                badgeText = XazineAppConfig.brandBadge,
                stampConfig = PhotoStampConfig(
                    showDate = false,
                    showTime = false,
                    showCoordinates = false,
                    showCustomNote = false,
                    showBadge = false,
                ),
            )
            val decodedNoStamp = BitmapFactory.decodeByteArray(noStampBytes, 0, noStampBytes.size)
            assertEquals(200, decodedNoStamp.width)
            assertEquals(120, decodedNoStamp.height)

            val stampedBytes = TntPhotoProcessor.processAndStampPhoto(
                sourceFile = tmpInput,
                timestampText = "09/12/2026 14:35:08",
                coordinatesStripText = "40.40926, 49.86709",
                plateTag = "Qeyd",
                badgeText = XazineAppConfig.brandBadge,
                stampConfig = PhotoStampConfig(showTime = true, showBadge = true),
            )
            val decodedStamped = BitmapFactory.decodeByteArray(stampedBytes, 0, stampedBytes.size)
            assertEquals(200, decodedStamped.width)
            assertTrue(decodedStamped.height > 120)
        } finally {
            tmpInput.delete()
        }
    }

    @Test
    fun viewModelPersistsMultiExcelBackupAndSettingsWithoutInterventionPassword() {
        val app: Application = RuntimeEnvironment.getApplication()
        val storage = TexnonezaretStorage(
            context = app,
            prefsName = XazineAppConfig.prefsName,
            sheetFileName = XazineAppConfig.sheetFileName,
            multiSheetFileName = XazineAppConfig.multiSheetFileName,
        )
        val docs = listOf(
            ExcelFileDocument(
                id = "f1",
                fileName = "sened1.xlsx",
                raw = listOf(
                    listOf("Kod", "Ad"),
                    listOf("A100", "Sənəd Bir"),
                ),
                hasHeaderRow = true,
                headerRowIndex = 0,
            ),
            ExcelFileDocument(
                id = "f2",
                fileName = "sened2.csv",
                raw = listOf(
                    listOf("991", "Əlavə sətir"),
                ),
                hasHeaderRow = false,
                headerRowIndex = 0,
            ),
        )
        storage.saveMultiSheetDocuments(docs)
        storage.savePinHash(TexnonezaretEngine.hashPinStrong("1234"))

        val vm = TexnonezaretViewModel(app, XazineAppConfig)
        val deadline = System.currentTimeMillis() + 2_000L
        while (vm.searchState.value.excelFiles.size < 2 && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(25L)
        }
        assertTrue(vm.securityState.value.isInterventionUnlocked)
        assertEquals(2, vm.searchState.value.excelFiles.size)

        vm.updateUniversalQuery("991")
        assertEquals(1, vm.searchState.value.universalOutcome.totalHitsCount)
        assertEquals("sened2.csv", vm.searchState.value.universalOutcome.hits.first().fileName)

        vm.toggleAllowScreenshots(true)
        assertTrue(vm.securityState.value.allowScreenshots)

        vm.updatePhotoStampConfig(PhotoStampConfig(showDate = false, showTime = true, showCoordinates = false, showCustomNote = false, showBadge = true))
        assertFalse(vm.vaultState.value.stampConfig.showDate)
        assertTrue(vm.vaultState.value.stampConfig.showTime)

        val backupJson = vm.buildBackupJson()
        assertNotNull(backupJson)
        val parsedBackup = storage.deserializeMultiSheetDocuments(backupJson!!)
        assertNotNull(parsedBackup)
        assertEquals(2, parsedBackup!!.size)

        vm.selectThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, vm.searchState.value.themeMode)

        assertTrue(vm.resetPinWithoutInterventionPassword())
        assertTrue(vm.pinState.value.isLocked)
        assertEquals(PinFlowMode.SETUP, vm.pinState.value.mode)
        assertTrue(vm.searchState.value.excelFiles.isEmpty())
        assertNull(storage.getSavedPinHash())
    }
}
