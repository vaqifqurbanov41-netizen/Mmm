package com.aistudio.texnonezaret.data

import android.content.Context
import com.aistudio.texnonezaret.domain.ColumnMapping
import com.aistudio.texnonezaret.domain.ExcelFileDocument
import com.aistudio.texnonezaret.security.SecurityGuard
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class PersistedSheetData(
    val raw: List<List<String>>,
    val hdr: Int,
    val map: ColumnMapping,
    val sourceFileName: String = "",
)

class TexnonezaretStorage(
    context: Context,
    prefsName: String = "texnonezaret_prefs",
    private val sheetFileName: String = "texnonezaret_data_v2.json",
    private val multiSheetFileName: String = "texnonezaret_multisheets_v1.json",
) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    private val sheetFile: File
        get() = File(appContext.filesDir, sheetFileName)
    private val multiSheetFile: File
        get() = File(appContext.filesDir, multiSheetFileName)

    companion object {
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_FAILS = "pin_fails"
        private const val KEY_LOCK_UNTIL = "lock_until"
        private const val KEY_MASTER_FAILS = "master_fails"
        private const val KEY_MASTER_LOCK_UNTIL = "master_lock_until"
        private const val KEY_SEALED_SIGNER = "sealed_signer_sha256"
        private const val KEY_PREFS_HMAC = "security_prefs_hmac_v1"
        private const val KEY_PREFS_HMAC_V2 = "security_prefs_hmac_v2"
        private const val KEY_IMMEDIATE_BG_LOCK = "immediate_bg_lock"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ALLOW_SCREENSHOTS = "allow_screenshots"
        private const val KEY_STAMP_SHOW_DATE = "stamp_show_date"
        private const val KEY_STAMP_SHOW_TIME = "stamp_show_time"
        private const val KEY_STAMP_SHOW_COORDS = "stamp_show_coords"
        private const val KEY_STAMP_SHOW_NOTE = "stamp_show_note"
        private const val KEY_STAMP_SHOW_BADGE = "stamp_show_badge"
        private const val KEY_STAMP_DEFAULT_NOTE = "stamp_default_note"
    }

    fun getSavedPinHash(): String? = prefs.getString(KEY_PIN_HASH, null)?.takeIf { it.isNotBlank() }

    fun savePinHash(hash: String) {
        prefs.edit().putString(KEY_PIN_HASH, hash).apply()
        updateSecurityHmac()
    }

    fun clearPinAndSecurity() {
        prefs.edit()
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_FAILS)
            .remove(KEY_LOCK_UNTIL)
            .remove(KEY_MASTER_FAILS)
            .remove(KEY_MASTER_LOCK_UNTIL)
            .apply()
        updateSecurityHmac()
    }

    fun getFailCount(): Int = prefs.getInt(KEY_PIN_FAILS, 0)

    fun setFailCount(count: Int) {
        prefs.edit().putInt(KEY_PIN_FAILS, count).apply()
        updateSecurityHmac()
    }

    fun getLockUntilMillis(): Long = prefs.getLong(KEY_LOCK_UNTIL, 0L)

    fun setLockUntilMillis(timestampMs: Long) {
        prefs.edit().putLong(KEY_LOCK_UNTIL, timestampMs).apply()
        updateSecurityHmac()
    }

    fun getMasterFailCount(): Int = prefs.getInt(KEY_MASTER_FAILS, 0)

    fun setMasterFailCount(count: Int) {
        prefs.edit().putInt(KEY_MASTER_FAILS, count).apply()
        updateSecurityHmac()
    }

    fun getMasterLockUntilMillis(): Long = prefs.getLong(KEY_MASTER_LOCK_UNTIL, 0L)

    fun setMasterLockUntilMillis(timestampMs: Long) {
        prefs.edit().putLong(KEY_MASTER_LOCK_UNTIL, timestampMs).apply()
        updateSecurityHmac()
    }

    fun getSealedSignerSha256(): String? =
        prefs.getString(KEY_SEALED_SIGNER, null)?.takeIf { it.isNotBlank() }

    fun saveSealedSignerSha256(sha256: String) {
        prefs.edit().putString(KEY_SEALED_SIGNER, sha256).apply()
        updateSecurityHmac()
    }

    fun isImmediateBgLockEnabled(): Boolean = prefs.getBoolean(KEY_IMMEDIATE_BG_LOCK, false)

    fun setImmediateBgLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IMMEDIATE_BG_LOCK, enabled).apply()
        updateSecurityHmac()
    }

    fun verifySecurityPrefsIntegrity(): Boolean {
        val storedHmacV2 = prefs.getString(KEY_PREFS_HMAC_V2, null)
        val storedHmacV1 = prefs.getString(KEY_PREFS_HMAC, null)
        val hasSecurityFields = getSavedPinHash() != null ||
            getFailCount() > 0 ||
            getLockUntilMillis() > 0L ||
            getMasterFailCount() > 0 ||
            getMasterLockUntilMillis() > 0L ||
            getSealedSignerSha256() != null ||
            prefs.contains(KEY_IMMEDIATE_BG_LOCK)

        if (!hasSecurityFields && storedHmacV2 == null && storedHmacV1 == null) {
            return true
        }
        if (!storedHmacV2.isNullOrBlank()) {
            return SecurityGuard.verifyIntegrityHmac(buildSecurityCanonicalStringV2(), storedHmacV2)
        }
        if (!storedHmacV1.isNullOrBlank()) {
            val v1Valid = SecurityGuard.verifyIntegrityHmac(buildSecurityCanonicalStringV1(), storedHmacV1)
            if (v1Valid) {
                updateSecurityHmac()
            }
            return v1Valid
        }
        if (hasSecurityFields) {
            updateSecurityHmac()
            return true
        }
        return false
    }

    fun refreshSecurityIntegritySeal() {
        updateSecurityHmac()
    }

    private fun buildSecurityCanonicalStringV1(): String {
        return listOf(
            getSavedPinHash().orEmpty(),
            getFailCount().toString(),
            getLockUntilMillis().toString(),
            getMasterFailCount().toString(),
            getMasterLockUntilMillis().toString(),
            getSealedSignerSha256().orEmpty(),
        ).joinToString("|")
    }

    private fun buildSecurityCanonicalStringV2(): String {
        return buildSecurityCanonicalStringV1() + "|" + if (isImmediateBgLockEnabled()) "1" else "0"
    }

    private fun updateSecurityHmac() {
        val hmacV2 = SecurityGuard.computeIntegrityHmac(buildSecurityCanonicalStringV2())
        prefs.edit()
            .putString(KEY_PREFS_HMAC_V2, hmacV2)
            .remove(KEY_PREFS_HMAC)
            .apply()
    }

    fun getThemeMode(): ThemeMode {
        val raw = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        return runCatching { ThemeMode.valueOf(raw ?: ThemeMode.SYSTEM.name) }.getOrDefault(ThemeMode.SYSTEM)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun isAllowScreenshotsEnabled(defaultValue: Boolean = false): Boolean =
        prefs.getBoolean(KEY_ALLOW_SCREENSHOTS, defaultValue)

    fun setAllowScreenshotsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ALLOW_SCREENSHOTS, enabled).apply()
    }

    fun getPhotoStampConfig(): PhotoStampConfig = PhotoStampConfig(
        showDate = prefs.getBoolean(KEY_STAMP_SHOW_DATE, true),
        showTime = prefs.getBoolean(KEY_STAMP_SHOW_TIME, true),
        showCoordinates = prefs.getBoolean(KEY_STAMP_SHOW_COORDS, true),
        showCustomNote = prefs.getBoolean(KEY_STAMP_SHOW_NOTE, true),
        showBadge = prefs.getBoolean(KEY_STAMP_SHOW_BADGE, true),
        defaultCustomNote = prefs.getString(KEY_STAMP_DEFAULT_NOTE, "").orEmpty(),
    )

    fun setPhotoStampConfig(config: PhotoStampConfig) {
        prefs.edit()
            .putBoolean(KEY_STAMP_SHOW_DATE, config.showDate)
            .putBoolean(KEY_STAMP_SHOW_TIME, config.showTime)
            .putBoolean(KEY_STAMP_SHOW_COORDS, config.showCoordinates)
            .putBoolean(KEY_STAMP_SHOW_NOTE, config.showCustomNote)
            .putBoolean(KEY_STAMP_SHOW_BADGE, config.showBadge)
            .putString(KEY_STAMP_DEFAULT_NOTE, config.defaultCustomNote.trim().take(48))
            .apply()
    }

    fun saveSheetData(data: PersistedSheetData) {
        runCatching {
            val json = serializeSheetData(data)
            val encrypted = SecurityGuard.encryptText(json)
            sheetFile.writeText(encrypted, Charsets.UTF_8)
        }
    }

    fun loadSheetData(): PersistedSheetData? {
        if (!sheetFile.exists()) return null
        return runCatching {
            val content = sheetFile.readText(Charsets.UTF_8)
            val json = if (content.startsWith("TNTENC1:")) {
                SecurityGuard.decryptText(content) ?: return@runCatching null
            } else {
                // Seamless upgrade of legacy unencrypted file -> re-encrypt in place
                val parsedLegacy = deserializeSheetData(content)
                if (parsedLegacy != null) {
                    saveSheetData(parsedLegacy)
                }
                content
            }
            deserializeSheetData(json)
        }.getOrNull()
    }

    fun isSheetFileTampered(): Boolean {
        if (!sheetFile.exists()) return false
        val content = runCatching { sheetFile.readText(Charsets.UTF_8) }.getOrNull() ?: return true
        if (!content.startsWith("TNTENC1:")) return false
        return SecurityGuard.decryptText(content) == null
    }

    fun clearSheetData() {
        runCatching {
            if (sheetFile.exists()) sheetFile.delete()
        }
    }

    fun serializeSheetData(data: PersistedSheetData): String {
        val root = JSONObject()
        root.put("hdr", data.hdr)
        root.put("fileName", data.sourceFileName)
        root.put(
            "map",
            JSONObject().apply {
                put("dqn", data.map.dqn)
                put("dqs", data.map.dqs)
                put("date", data.map.date)
                put("name", data.map.name)
                put("phone", data.map.phone)
            }
        )
        val rawArr = JSONArray()
        for (row in data.raw) {
            val rowArr = JSONArray()
            for (cell in row) rowArr.put(cell)
            rawArr.put(rowArr)
        }
        root.put("raw", rawArr)
        return root.toString()
    }

    fun serializeBackupEnvelope(data: PersistedSheetData): String {
        val payloadJson = serializeSheetData(data)
        val digest = SecurityGuard.sha256Hex(payloadJson)
        return JSONObject().apply {
            put("format", "tnt_backup_v1")
            put("sha256", digest)
            put("payload", payloadJson)
        }.toString()
    }

    fun deserializeSheetData(jsonText: String): PersistedSheetData? {
        if (jsonText.isBlank()) return null
        val root = JSONObject(jsonText)
        if (root.optString("format") == "tnt_backup_v1") {
            val payload = root.optString("payload", "")
            val expectedSha = root.optString("sha256", "")
            if (payload.isBlank() || expectedSha.isBlank()) return null
            if (!SecurityGuard.sha256Hex(payload).equals(expectedSha, ignoreCase = true)) {
                return null
            }
            return deserializeSheetData(payload)
        }

        val hdr = root.optInt("hdr", 0)
        val fileName = root.optString("fileName", "")
        val mapObj = root.optJSONObject("map")
        val map = if (mapObj != null) {
            ColumnMapping(
                dqn = mapObj.optInt("dqn", -1),
                dqs = mapObj.optInt("dqs", -1),
                date = mapObj.optInt("date", -1),
                name = mapObj.optInt("name", -1),
                phone = mapObj.optInt("phone", -1),
            )
        } else {
            ColumnMapping()
        }
        val rawArr = root.optJSONArray("raw") ?: return null
        val raw = ArrayList<List<String>>(rawArr.length())
        for (i in 0 until rawArr.length()) {
            val rowArr = rawArr.optJSONArray(i) ?: continue
            val row = ArrayList<String>(rowArr.length())
            for (j in 0 until rowArr.length()) {
                row.add(rowArr.optString(j, ""))
            }
            raw.add(row)
        }
        if (raw.isEmpty()) return null
        return PersistedSheetData(raw = raw, hdr = hdr, map = map, sourceFileName = fileName)
    }

    fun saveMultiSheetDocuments(docs: List<ExcelFileDocument>) {
        runCatching {
            val json = serializeMultiSheetDocuments(docs)
            val encrypted = SecurityGuard.encryptText(json)
            multiSheetFile.writeText(encrypted, Charsets.UTF_8)
        }
    }

    fun loadMultiSheetDocuments(): List<ExcelFileDocument> {
        if (!multiSheetFile.exists()) return emptyList()
        return runCatching {
            val content = multiSheetFile.readText(Charsets.UTF_8)
            val json = if (content.startsWith("TNTENC1:")) {
                SecurityGuard.decryptText(content) ?: return@runCatching emptyList()
            } else {
                content
            }
            deserializeMultiSheetDocuments(json).orEmpty()
        }.getOrDefault(emptyList())
    }

    fun isMultiSheetFileTampered(): Boolean {
        if (!multiSheetFile.exists()) return false
        val content = runCatching { multiSheetFile.readText(Charsets.UTF_8) }.getOrNull() ?: return true
        if (!content.startsWith("TNTENC1:")) return false
        return SecurityGuard.decryptText(content) == null
    }

    fun clearMultiSheetDocuments() {
        runCatching {
            if (multiSheetFile.exists()) multiSheetFile.delete()
        }
    }

    fun serializeMultiSheetDocuments(docs: List<ExcelFileDocument>): String {
        val docsArr = JSONArray()
        for (doc in docs) {
            val rawArr = JSONArray()
            for (row in doc.raw) {
                val cellArr = JSONArray()
                for (cell in row) cellArr.put(cell)
                rawArr.put(cellArr)
            }
            val selColsArr = JSONArray()
            for (col in doc.selectedColumns.sorted()) {
                selColsArr.put(col)
            }
            docsArr.put(
                JSONObject().apply {
                    put("id", doc.id)
                    put("fileName", doc.fileName)
                    put("hasHeaderRow", doc.hasHeaderRow)
                    put("headerRowIndex", doc.headerRowIndex)
                    put("addedAtMillis", doc.addedAtMillis)
                    put("selectedColumns", selColsArr)
                    put("raw", rawArr)
                }
            )
        }
        return JSONObject().apply { put("files", docsArr) }.toString()
    }

    fun serializeMultiBackupEnvelope(docs: List<ExcelFileDocument>): String {
        val payloadJson = serializeMultiSheetDocuments(docs)
        val digest = SecurityGuard.sha256Hex(payloadJson)
        return JSONObject().apply {
            put("format", "xazine_multi_backup_v1")
            put("sha256", digest)
            put("payload", payloadJson)
        }.toString()
    }

    fun deserializeMultiSheetDocuments(jsonText: String): List<ExcelFileDocument>? {
        if (jsonText.isBlank()) return null
        val root = JSONObject(jsonText)
        val format = root.optString("format", "")
        if (format == "xazine_multi_backup_v1") {
            val payload = root.optString("payload", "")
            val expectedSha = root.optString("sha256", "")
            if (payload.isBlank() || expectedSha.isBlank()) return null
            if (!SecurityGuard.sha256Hex(payload).equals(expectedSha, ignoreCase = true)) {
                return null
            }
            return deserializeMultiSheetDocuments(payload)
        }
        if (format == "tnt_backup_v1") {
            val single = deserializeSheetData(jsonText) ?: return null
            return listOf(
                ExcelFileDocument(
                    id = "imported_single_${System.currentTimeMillis()}",
                    fileName = single.sourceFileName.ifBlank { "Ehtiyat cədvəl" },
                    raw = single.raw,
                    hasHeaderRow = single.raw.size > 1,
                    headerRowIndex = single.hdr,
                )
            )
        }
        val filesArr = root.optJSONArray("files") ?: return null
        val out = ArrayList<ExcelFileDocument>(filesArr.length())
        for (i in 0 until filesArr.length()) {
            val obj = filesArr.optJSONObject(i) ?: continue
            val rawArr = obj.optJSONArray("raw") ?: continue
            val raw = ArrayList<List<String>>(rawArr.length())
            for (r in 0 until rawArr.length()) {
                val cellArr = rawArr.optJSONArray(r) ?: continue
                val cells = ArrayList<String>(cellArr.length())
                for (c in 0 until cellArr.length()) {
                    cells.add(cellArr.optString(c, ""))
                }
                raw.add(cells)
            }
            if (raw.isEmpty()) continue
            val selCols = HashSet<Int>()
            val selArr = obj.optJSONArray("selectedColumns")
            if (selArr != null) {
                for (k in 0 until selArr.length()) {
                    selCols.add(selArr.optInt(k, -1)).also { }
                }
                selCols.remove(-1)
            }
            out.add(
                ExcelFileDocument(
                    id = obj.optString("id", "file_$i"),
                    fileName = obj.optString("fileName", "Fayl ${i + 1}"),
                    raw = raw,
                    hasHeaderRow = obj.optBoolean("hasHeaderRow", true),
                    headerRowIndex = obj.optInt("headerRowIndex", 0),
                    selectedColumns = selCols,
                    addedAtMillis = obj.optLong("addedAtMillis", System.currentTimeMillis()),
                )
            )
        }
        return out
    }
}
