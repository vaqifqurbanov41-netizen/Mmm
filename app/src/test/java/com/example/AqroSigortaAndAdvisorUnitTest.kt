package com.example

import com.example.data.ai.OfflineAgronomistAdvisor
import com.example.data.model.AqroSigortaCatalog
import com.example.data.model.CultivationType
import com.example.data.model.InsuranceCalculationInput
import com.example.data.model.FarmField
import com.example.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AqroSigortaAndAdvisorUnitTest {

    @Test
    fun `asfBarleyOfficialPdfExampleMatchesExactCentnerAndPayoutMath`() {
        val result = AqroSigortaCatalog.calculate(
            InsuranceCalculationInput(
                regionId = "sheki_zaqatala",
                cropId = "barley",
                cultivationType = CultivationType.IRRIGATED,
                areaValue = 10.0,
                areaIsSot = false,
                expectedYieldSentnerHa = 25.0,
                marketPriceAznSentner = 30.0,
                includeDiseasesAndPests = false,
                includeStemLoss = false,
                isYoungFarmer = false,
                hasHailProtection = false,
                claimFreeYears = 0,
                applyStateSubsidy = true,
                simulatedDamagePct = 40,
                simulateDiseaseClaim = false,
            )
        )

        assertEquals(7500.0, result.insuredSumAzn, 0.01)
        assertEquals(4.72, result.totalTariffPct, 0.001)
        assertEquals(354.0, result.grossPremiumBeforeDiscountsAzn, 0.01)
        assertEquals(177.0, result.stateSubsidyAzn, 0.01)
        assertEquals(177.0, result.farmerPaysAzn, 0.01)
        assertEquals(17.70, result.perHectareCostAzn, 0.01)
        assertEquals(44.25, result.firstInstallmentMinAzn, 0.01)
        assertEquals(2250.0, result.simulatedPayoutAzn, 0.01)
        assertFalse(result.isYieldClamped)
        assertFalse(result.isPriceClamped)
    }

    @Test
    fun `asfBarleyAddOnsDiscountsCapAt25PctAndSotConversionWorkAccurately`() {
        val withAddonsAndDiscounts = AqroSigortaCatalog.calculate(
            InsuranceCalculationInput(
                regionId = "sheki_zaqatala",
                cropId = "barley",
                cultivationType = CultivationType.RAINFED,
                areaValue = 1000.0,
                areaIsSot = true,
                expectedYieldSentnerHa = 25.0,
                marketPriceAznSentner = 30.0,
                includeDiseasesAndPests = true,
                includeStemLoss = true,
                isYoungFarmer = true,
                hasHailProtection = true,
                claimFreeYears = 5,
                applyStateSubsidy = true,
                simulatedDamagePct = 50,
                simulateDiseaseClaim = true,
            )
        )

        assertEquals(10.0, withAddonsAndDiscounts.areaHa, 0.001)
        assertEquals(7.61, withAddonsAndDiscounts.totalTariffPct, 0.001)
        assertEquals(25, withAddonsAndDiscounts.appliedDiscountPct)
        assertEquals(570.75, withAddonsAndDiscounts.grossPremiumBeforeDiscountsAzn, 0.01)
        assertEquals(428.06, withAddonsAndDiscounts.grossPremiumAfterDiscountsAzn, 0.01)
        assertEquals(214.03, withAddonsAndDiscounts.farmerPaysAzn, 0.01)
        // Disease claim: 50% damage - 30% deductible = 20% of 7500 = 1500 AZN
        assertEquals(1500.0, withAddonsAndDiscounts.simulatedPayoutAzn, 0.01)

        // Verify Nakhchivan disease tariff is 2% and limits clamp properly
        val nakhchivanClamped = AqroSigortaCatalog.calculate(
            InsuranceCalculationInput(
                regionId = "naxcivan_babek",
                cropId = "barley",
                cultivationType = CultivationType.IRRIGATED,
                areaValue = 1.0,
                expectedYieldSentnerHa = 10.0, // below irrigated min 25.0
                marketPriceAznSentner = 10.0,  // below min 23.0
                includeDiseasesAndPests = true,
            )
        )
        assertEquals(2.71, nakhchivanClamped.baseTariffPct, 0.001)
        assertEquals(2.00, nakhchivanClamped.diseasePestTariffPct, 0.001)
        assertTrue(nakhchivanClamped.isYieldClamped)
        assertTrue(nakhchivanClamped.isPriceClamped)
        assertEquals(25.0, nakhchivanClamped.effectiveYieldSentnerHa, 0.001)
        assertEquals(23.0, nakhchivanClamped.effectivePriceAznSentner, 0.001)
    }

    @Test
    fun `asfCropsAndRegionsCatalogSupportMultiCropAndSearchableFiltering`() {
        assertEquals(20, AqroSigortaCatalog.regionRates.size)
        assertTrue(AqroSigortaCatalog.crops.size >= 20)
        assertTrue(AqroSigortaCatalog.filterRegions("Şəki").any { it.id == "sheki_city" })
        assertTrue(AqroSigortaCatalog.filterCrops("pambiq", AppLanguage.AZ).any { it.id == "cotton" })
        assertTrue(AqroSigortaCatalog.filterCrops("findiq", AppLanguage.AZ).any { it.id == "hazelnut" })
    }

    @Test
    fun `aqroSigortaCatalogContainsAllSevenRegionalBranchesWithValidDialUris`() {
        assertEquals(7, AqroSigortaCatalog.branches.size)

        val byId = AqroSigortaCatalog.branches.associateBy { it.id }
        assertEquals("Abşeron regional mərkəzi", byId["absheron"]?.name)
        assertEquals("1651", byId["absheron"]?.phone)
        assertEquals("tel:1651", byId["absheron"]?.dialUri)

        assertEquals("Cəlilabad Filialı", byId["celilabad"]?.name)
        assertEquals("051 244 56 77", byId["celilabad"]?.phone)
        assertEquals("tel:0512445677", byId["celilabad"]?.dialUri)

        assertEquals("Goranboy filialı", byId["goranboy"]?.name)
        assertEquals("010 228 13 00", byId["goranboy"]?.phone)

        assertEquals("Göyçay filialı", byId["goycay"]?.name)
        assertEquals("051 270 98 02", byId["goycay"]?.phone)

        assertEquals("Quba-Xaçmaz filialı", byId["quba_xacmaz"]?.name)
        assertEquals("010 300 36 48", byId["quba_xacmaz"]?.phone)

        assertEquals("Şəki filialı", byId["sheki"]?.name)
        assertEquals("051 244 56 50", byId["sheki"]?.phone)

        assertEquals("Şəmkir Filialı", byId["shemkir"]?.name)
        assertEquals("010 230 37 17", byId["shemkir"]?.phone)
    }

    @Test
    fun `aqroSigortaFilterMatchesAzerbaijaniDiacriticsAndPhoneNumbers`() {
        val shekiMatches = AqroSigortaCatalog.filterBranches("Şəki")
        assertEquals(1, shekiMatches.size)
        assertEquals("sheki", shekiMatches.first().id)

        val normalizedSheki = AqroSigortaCatalog.filterBranches("seki")
        assertEquals(1, normalizedSheki.size)
        assertEquals("sheki", normalizedSheki.first().id)

        val hotlineMatch = AqroSigortaCatalog.filterBranches("1651")
        assertEquals(1, hotlineMatch.size)
        assertEquals("absheron", hotlineMatch.first().id)

        assertEquals(7, AqroSigortaCatalog.filterBranches("").size)
    }

    @Test
    fun `offlineAdvisorHandlesDiseasesFertilizerIrrigationInsuranceAndFarmContext`() {
        val tomatoResponse = OfflineAgronomistAdvisor.answerOffline("Pomidor fitoftoroz", AppLanguage.AZ)
        assertTrue(tomatoResponse.contains("Mankozeb", ignoreCase = true))

        val fertilizerResponse = OfflineAgronomistAdvisor.answerOffline("Buğda azot və fosfor gübrəsi", AppLanguage.AZ)
        assertTrue(fertilizerResponse.contains("Karbamid", ignoreCase = true))
        assertTrue(fertilizerResponse.contains("NPK", ignoreCase = true))

        val irrigationResponse = OfflineAgronomistAdvisor.answerOffline("Damcılı suvarma nə vaxt aparılmalıdır?", AppLanguage.AZ)
        assertTrue(irrigationResponse.contains("Damcılı Suvarma", ignoreCase = true))

        val insuranceResponse = OfflineAgronomistAdvisor.answerOffline("Aqrosığorta filialları haradadır?", AppLanguage.AZ)
        assertTrue(insuranceResponse.contains("1651"))
        assertTrue(insuranceResponse.contains("Goranboy"))
        assertTrue(insuranceResponse.contains("Şəmkir"))

        val enSoil = OfflineAgronomistAdvisor.answerOffline("How to manage saline soil?", AppLanguage.EN)
        assertTrue(enSoil.contains("leaching", ignoreCase = true))

        val contextSummary = OfflineAgronomistAdvisor.buildFarmContextSummary(
            fields = listOf(FarmField(id = "1", name = "Cənub sahəsi", crop = "Buğda", sizeHa = 4.5)),
            region = "Gəncə",
            tempC = 22.4,
            hazardLabels = listOf("Şaxta (-1°C)"),
        )
        assertTrue(contextSummary.contains("Cənub sahəsi"))
        assertTrue(contextSummary.contains("4.50 ha"))
        assertTrue(contextSummary.contains("22.4°C"))
    }
}
