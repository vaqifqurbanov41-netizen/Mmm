package com.example

import com.example.data.ai.OfflineAgronomistAdvisor
import com.example.data.local.normalizeAndValidateIsoDate
import com.example.data.model.CropProtectionCatalog
import com.example.data.model.ThreatKind
import com.example.notifications.EquipmentReminderManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PesticideAndAuditUnitTest {

    @Test
    fun `cropProtectionCatalogContainsAll33AzerbaijaniCropsWithDiseasesPestsAndPreparations`() {
        assertEquals(33, CropProtectionCatalog.crops.size)

        val expectedAddedIds = listOf(
            "pomegranate",
            "persimmon",
            "cherry",
            "peach",
            "apricot",
            "pear",
            "plum",
            "walnut",
            "almond",
            "olive",
            "citrus",
            "tea",
            "strawberry",
            "melon",
            "pepper_eggplant",
            "cabbage",
            "onion_garlic",
            "sugar_beet",
            "sunflower",
            "tobacco",
            "rice",
            "legumes",
        )
        val actualIds = CropProtectionCatalog.crops.map { it.id }.toSet()
        expectedAddedIds.forEach { cropId ->
            assertTrue("Missing crop $cropId", cropId in actualIds)
        }

        val addedIdSet = expectedAddedIds.toSet()
        CropProtectionCatalog.crops.forEach { crop ->
            val cropThreats = CropProtectionCatalog.threatsForCrop(crop.id)
            assertTrue("Expected >= 2 threats for ${crop.id}, found ${cropThreats.size}", cropThreats.size >= 2)
            if (crop.id in addedIdSet) {
                val diseaseCount = cropThreats.count { it.kind == ThreatKind.DISEASE }
                val pestCount = cropThreats.count { it.kind == ThreatKind.PEST }
                assertTrue("Expected >= 2 diseases for ${crop.id}, found $diseaseCount", diseaseCount >= 2)
                assertTrue("Expected >= 2 pests for ${crop.id}, found $pestCount", pestCount >= 2)
            }
        }

        CropProtectionCatalog.threats.forEach { threat ->
            val matchingPreps = CropProtectionCatalog.searchPreparations(threat.searchIngredientKey)
            assertTrue(
                "Threat ${threat.id} has searchIngredientKey='${threat.searchIngredientKey}' with 0 matching preparations",
                matchingPreps.isNotEmpty(),
            )
        }
    }

    @Test
    fun `cropAndPreparationSearchNormalizesAzerbaijaniDiacriticsAccurately`() {
        val searchTerms = listOf(
            "Nar",
            "xurma",
            "ərik",
            "çay",
            "çiyələk",
            "şəkər çuğunduru",
            "günəbaxan",
            "çəltik",
        )
        searchTerms.forEach { term ->
            val norm = CropProtectionCatalog.normalizeSearch(term)
            val found = CropProtectionCatalog.crops.any { crop ->
                CropProtectionCatalog.normalizeSearch(crop.name.az).contains(norm)
            }
            assertTrue("Search failed for $term", found)
        }

        assertTrue(CropProtectionCatalog.searchPreparations("Kaptan").isNotEmpty())
        assertTrue(CropProtectionCatalog.searchPreparations("Spinosad").isNotEmpty())
        assertTrue(CropProtectionCatalog.searchPreparations("Spirotetramat").isNotEmpty())
    }

    @Test
    fun `offlineAdvisorWordBoundaryPreventsShortCropFalsePositives`() {
        val falseMatch = OfflineAgronomistAdvisor.findRelevantThreats("yanvar ayı")
        assertTrue(
            "Query 'yanvar ayı' should not match 'nar', matched: ${falseMatch.map { it.cropId }}",
            falseMatch.none { it.cropId == "pomegranate" },
        )

        val pomegranateMatch = OfflineAgronomistAdvisor.findRelevantThreats("nar meyvəyeyəni")
        assertTrue(
            "Query 'nar meyvəyeyəni' should match pomegranate threats",
            pomegranateMatch.any { it.cropId == "pomegranate" },
        )
    }

    @Test
    fun `equipmentAlertSoundCooldownBlocksDoubleBurstWithin4Seconds`() {
        val cooldown = EquipmentReminderManager.SOUND_BURST_COOLDOWN_MS
        assertTrue(EquipmentReminderManager.shouldPlayAlertSound(nowMs = 10_000L, lastSoundAtMs = 0L))
        assertFalse(EquipmentReminderManager.shouldPlayAlertSound(nowMs = 10_500L, lastSoundAtMs = 10_000L))
        assertFalse(EquipmentReminderManager.shouldPlayAlertSound(nowMs = 10_000L + cooldown - 1L, lastSoundAtMs = 10_000L))
        assertTrue(EquipmentReminderManager.shouldPlayAlertSound(nowMs = 10_000L + cooldown, lastSoundAtMs = 10_000L))
    }

    @Test
    fun `normalizeAndValidateIsoDateNormalizesValidFormatsAndRejectsInvalidDates`() {
        assertEquals("", normalizeAndValidateIsoDate("   ", allowBlank = true))
        assertNull(normalizeAndValidateIsoDate("   ", allowBlank = false))

        assertEquals("2026-05-14", normalizeAndValidateIsoDate("2026-05-14"))
        assertEquals("2026-05-14", normalizeAndValidateIsoDate("14.05.2026"))
        assertEquals("2026-05-14", normalizeAndValidateIsoDate("14/05/2026"))
        assertEquals("2026-05-14", normalizeAndValidateIsoDate("2026/05/14"))

        assertNotNull(normalizeAndValidateIsoDate("2024-02-29"))
        assertNull(normalizeAndValidateIsoDate("2026-02-30"))
        assertNull(normalizeAndValidateIsoDate("2026-13-01"))
        assertNull(normalizeAndValidateIsoDate("99-99-9999"))
        assertNull(normalizeAndValidateIsoDate("salam"))
    }
}
