package com.example.data.model

import com.example.i18n.AppLanguage
import kotlin.math.roundToInt

data class AqroSigortaBranch(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val regionTag: String,
    val mapQuery: String,
) {
    val dialUri: String
        get() = "tel:${phone.filter { it.isDigit() || it == '+' }}"
}

enum class CultivationType {
    IRRIGATED, // Suvarma
    RAINFED,   // Dəmyə
}

data class InsuranceRegionRateDef(
    val id: String,
    val name: LocalizedText,
    val isNakhchivan: Boolean = false,
    val barleyBasePct: Double,
    val barleyDiseasePct: Double,
    val barleyStemPct: Double,
)

data class InsuranceCropTermsDef(
    val id: String,
    val name: LocalizedText,
    val unitLabel: LocalizedText,
    val supportsCultivationMode: Boolean = false,
    val minYieldRainfed: Double? = null,
    val minYieldIrrigated: Double,
    val maxYieldSentnerHa: Double,
    val defaultYieldRainfed: Double? = null,
    val defaultYieldIrrigated: Double,
    val minPriceAznSentner: Double,
    val maxPriceAznSentner: Double,
    val defaultPriceAznSentner: Double,
    val supportsStemLoss: Boolean = false,
    val stemLossRatioOfBase: Double = 0.40,
    val waitingPeriodDays: Int = 7,
    val regionalBaseScaleVsBarley: Double = 1.0,
    val regionBaseOverrides: Map<String, Double> = emptyMap(),
    val isExactOfficialTable: Boolean = false,
    val notes: LocalizedText,
) {
    fun minYieldFor(cultivation: CultivationType): Double =
        if (supportsCultivationMode && cultivation == CultivationType.RAINFED && minYieldRainfed != null) {
            minYieldRainfed
        } else {
            minYieldIrrigated
        }

    fun defaultYieldFor(cultivation: CultivationType): Double =
        if (supportsCultivationMode && cultivation == CultivationType.RAINFED && defaultYieldRainfed != null) {
            defaultYieldRainfed
        } else {
            defaultYieldIrrigated
        }
}

data class InsuranceCalculationInput(
    val regionId: String = "sheki_zaqatala",
    val cropId: String = "barley",
    val cultivationType: CultivationType = CultivationType.IRRIGATED,
    val areaValue: Double = 10.0,
    val areaIsSot: Boolean = false,
    val expectedYieldSentnerHa: Double = 25.0,
    val marketPriceAznSentner: Double = 30.0,
    val includeDiseasesAndPests: Boolean = false,
    val includeStemLoss: Boolean = false,
    val isYoungFarmer: Boolean = false,
    val hasHailProtection: Boolean = false,
    val claimFreeYears: Int = 0, // 0, 1, 2, 3+
    val applyStateSubsidy: Boolean = true,
    val simulatedDamagePct: Int = 40,
    val simulateDiseaseClaim: Boolean = false,
)

data class InsuranceCalculationResult(
    val region: InsuranceRegionRateDef,
    val crop: InsuranceCropTermsDef,
    val areaHa: Double,
    val rawYieldSentnerHa: Double,
    val effectiveYieldSentnerHa: Double,
    val minAllowedYieldSentnerHa: Double,
    val maxAllowedYieldSentnerHa: Double,
    val isYieldClamped: Boolean,
    val rawPriceAznSentner: Double,
    val effectivePriceAznSentner: Double,
    val minAllowedPriceAznSentner: Double,
    val maxAllowedPriceAznSentner: Double,
    val isPriceClamped: Boolean,
    val insuredSumAzn: Double,
    val baseTariffPct: Double,
    val diseasePestTariffPct: Double,
    val stemLossTariffPct: Double,
    val totalTariffPct: Double,
    val grossPremiumBeforeDiscountsAzn: Double,
    val youngFarmerDiscountPct: Int,
    val hailProtectionDiscountPct: Int,
    val claimFreeDiscountPct: Int,
    val rawDiscountPct: Int,
    val appliedDiscountPct: Int, // capped at 25% per ASF rule 10.3
    val discountAmountAzn: Double,
    val grossPremiumAfterDiscountsAzn: Double,
    val stateSubsidyAzn: Double,
    val farmerPaysAzn: Double,
    val firstInstallmentMinAzn: Double, // >= 25% per ASF rule 9.5
    val perHectareCostAzn: Double,
    val simulatedDamagePct: Int,
    val simulatedDeductiblePct: Int,
    val simulatedAggregateLimitPct: Int,
    val simulatedGrossLossAzn: Double,
    val simulatedDeductibleAzn: Double,
    val simulatedPayoutAzn: Double,
)

object AqroSigortaCatalog {

    val branches: List<AqroSigortaBranch> = listOf(
        AqroSigortaBranch(
            id = "absheron",
            name = "Abşeron regional mərkəzi",
            address = "Bakı şəhəri, Nərimanov rayonu, Səməd Vurğun küçəsi, 103",
            phone = "1651",
            regionTag = "Bakı / Abşeron",
            mapQuery = "Bakı şəhəri, Nərimanov rayonu, Səməd Vurğun küçəsi, 103 Aqrar Sığorta Fondu",
        ),
        AqroSigortaBranch(
            id = "celilabad",
            name = "Cəlilabad Filialı",
            address = "Cəlilabad şəhəri Qurtuluş küçəsi 114 A",
            phone = "051 244 56 77",
            regionTag = "Cəlilabad",
            mapQuery = "Cəlilabad şəhəri Qurtuluş küçəsi 114 A",
        ),
        AqroSigortaBranch(
            id = "goranboy",
            name = "Goranboy filialı",
            address = "GORANBOY RAYONU, H.Əliyev p. -19",
            phone = "010 228 13 00",
            regionTag = "Goranboy",
            mapQuery = "Goranboy rayonu Heydər Əliyev prospekti 19",
        ),
        AqroSigortaBranch(
            id = "goycay",
            name = "Göyçay filialı",
            address = "Natavan küçəsi 84",
            phone = "051 270 98 02",
            regionTag = "Göyçay",
            mapQuery = "Göyçay şəhəri Natavan küçəsi 84",
        ),
        AqroSigortaBranch(
            id = "quba_xacmaz",
            name = "Quba-Xaçmaz filialı",
            address = "Heydər Əliyev pr-ti 282A",
            phone = "010 300 36 48",
            regionTag = "Quba-Xaçmaz",
            mapQuery = "Quba-Xaçmaz Heydər Əliyev prospekti 282A Aqrar Sığorta",
        ),
        AqroSigortaBranch(
            id = "sheki",
            name = "Şəki filialı",
            address = "Şəki şəhər Istiqlaliyyət prospekti N149",
            phone = "051 244 56 50",
            regionTag = "Şəki",
            mapQuery = "Şəki şəhəri İstiqlaliyyət prospekti 149",
        ),
        AqroSigortaBranch(
            id = "shemkir",
            name = "Şəmkir Filialı",
            address = "Şəmkir rayonu S.Vurğun küç 202B",
            phone = "010 230 37 17",
            regionTag = "Şəmkir",
            mapQuery = "Şəmkir rayonu Səməd Vurğun küçəsi 202B",
        ),
    )

    // Cədvəl 2 — Aqrar Sığorta Fondu İdarə Heyətinin 10 dekabr 2025-ci il İH 25/25 nömrəli Qərarı
    val regionRates: List<InsuranceRegionRateDef> = listOf(
        InsuranceRegionRateDef(
            id = "sheki_zaqatala",
            name = LocalizedText(
                "Şəki-Zaqatala (Şəki şəh. istisna)",
                "Shaki-Zagatala (excl. Shaki city)",
                "Шеки-Загатала (кроме г. Шеки)",
            ),
            barleyBasePct = 4.72,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.89,
        ),
        InsuranceRegionRateDef(
            id = "sheki_city",
            name = LocalizedText("Şəki şəhəri", "Shaki City", "Город Шеки"),
            barleyBasePct = 5.25,
            barleyDiseasePct = 1.00,
            barleyStemPct = 2.10,
        ),
        InsuranceRegionRateDef(
            id = "merkezi_aran",
            name = LocalizedText(
                "Mərkəzi Aran (və Bərdə rayonu)",
                "Central Aran (incl. Barda)",
                "Центральный Аран (и Барда)",
            ),
            barleyBasePct = 1.84,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.74,
        ),
        InsuranceRegionRateDef(
            id = "mil_mugan",
            name = LocalizedText(
                "Mil-Muğan (və Füzuli şərq/cənub)",
                "Mil-Mughan (incl. E/S Fuzuli)",
                "Миль-Мугань (и В/Ю Физули)",
            ),
            barleyBasePct = 1.81,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.72,
        ),
        InsuranceRegionRateDef(
            id = "shirvan_salyan",
            name = LocalizedText("Şirvan-Salyan", "Shirvan-Salyan", "Ширван-Сальян"),
            barleyBasePct = 1.85,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.74,
        ),
        InsuranceRegionRateDef(
            id = "quba_xacmaz",
            name = LocalizedText("Quba-Xaçmaz", "Guba-Khachmaz", "Губа-Хачмаз"),
            barleyBasePct = 1.98,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.79,
        ),
        InsuranceRegionRateDef(
            id = "lenkeran_astara",
            name = LocalizedText("Lənkəran-Astara", "Lankaran-Astara", "Ленкорань-Астара"),
            barleyBasePct = 1.92,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.77,
        ),
        InsuranceRegionRateDef(
            id = "ganja_dashkesen",
            name = LocalizedText(
                "Gəncə-Daşkəsən (Samux istisna)",
                "Ganja-Dashkasan (excl. Samukh)",
                "Гянджа-Дашкесан (кроме Самуха)",
            ),
            barleyBasePct = 4.78,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.91,
        ),
        InsuranceRegionRateDef(
            id = "samux",
            name = LocalizedText("Samux rayonu", "Samukh District", "Самухский район"),
            barleyBasePct = 2.57,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.03,
        ),
        InsuranceRegionRateDef(
            id = "qazax_tovuz",
            name = LocalizedText("Qazax-Tovuz", "Gazakh-Tovuz", "Газах-Товуз"),
            barleyBasePct = 4.92,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.97,
        ),
        InsuranceRegionRateDef(
            id = "dagliq_shirvan",
            name = LocalizedText(
                "Dağlıq Şirvan (Qobustan istisna)",
                "Mountainous Shirvan (excl. Gobustan)",
                "Горный Ширван (кроме Гобустана)",
            ),
            barleyBasePct = 3.16,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.26,
        ),
        InsuranceRegionRateDef(
            id = "qobustan",
            name = LocalizedText("Qobustan rayonu", "Gobustan District", "Гобустанский район"),
            barleyBasePct = 4.08,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.63,
        ),
        InsuranceRegionRateDef(
            id = "qarabag",
            name = LocalizedText(
                "Qarabağ (Ağcabədi, Bərdə, Tərtər istisna)",
                "Karabakh (excl. Aghjabadi, Barda, Tartar)",
                "Карабах (кроме Агджабеди, Барды, Тертера)",
            ),
            barleyBasePct = 4.92,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.97,
        ),
        InsuranceRegionRateDef(
            id = "agcabedi",
            name = LocalizedText("Ağcabədi rayonu", "Aghjabadi District", "Агджабединский район"),
            barleyBasePct = 2.83,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.13,
        ),
        InsuranceRegionRateDef(
            id = "terter",
            name = LocalizedText("Tərtər rayonu", "Tartar District", "Тертерский район"),
            barleyBasePct = 2.84,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.13,
        ),
        InsuranceRegionRateDef(
            id = "sherqi_zengezur",
            name = LocalizedText("Şərqi Zəngəzur", "East Zangazur", "Восточный Зангезур"),
            barleyBasePct = 4.76,
            barleyDiseasePct = 1.00,
            barleyStemPct = 1.90,
        ),
        InsuranceRegionRateDef(
            id = "baki",
            name = LocalizedText("Bakı", "Baku", "Баку"),
            barleyBasePct = 1.08,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.43,
        ),
        InsuranceRegionRateDef(
            id = "absheron_xizi",
            name = LocalizedText("Abşeron-Xızı", "Absheron-Khizi", "Абшерон-Хызы"),
            barleyBasePct = 1.08,
            barleyDiseasePct = 1.00,
            barleyStemPct = 0.43,
        ),
        InsuranceRegionRateDef(
            id = "naxcivan_babek",
            name = LocalizedText(
                "Naxçıvan — Babək, Kəngərli, Naxçıvan ş., Sədərək, Şərur",
                "Nakhchivan — Babek, Kangarli, City, Sadarak, Sharur",
                "Нахчыван — Бабек, Кенгерли, г. Нахчыван, Садарак, Шарур",
            ),
            isNakhchivan = true,
            barleyBasePct = 2.71,
            barleyDiseasePct = 2.00,
            barleyStemPct = 1.08,
        ),
        InsuranceRegionRateDef(
            id = "naxcivan_culfa",
            name = LocalizedText(
                "Naxçıvan — Culfa, Ordubad, Şahbuz",
                "Nakhchivan — Julfa, Ordubad, Shahbuz",
                "Нахчыван — Джульфа, Ордубад, Шахбуз",
            ),
            isNakhchivan = true,
            barleyBasePct = 2.43,
            barleyDiseasePct = 2.00,
            barleyStemPct = 0.97,
        ),
    )

    val crops: List<InsuranceCropTermsDef> = listOf(
        InsuranceCropTermsDef(
            id = "barley",
            name = LocalizedText("Arpa (Payızlıq və Yazlıq)", "Barley (Winter & Spring)", "Ячмень (озимый и яровой)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            supportsCultivationMode = true,
            minYieldRainfed = 15.0,
            minYieldIrrigated = 25.0,
            maxYieldSentnerHa = 70.0,
            defaultYieldRainfed = 18.0,
            defaultYieldIrrigated = 25.0,
            minPriceAznSentner = 23.0,
            maxPriceAznSentner = 80.0,
            defaultPriceAznSentner = 30.0,
            supportsStemLoss = true,
            stemLossRatioOfBase = 0.40,
            waitingPeriodDays = 7,
            isExactOfficialTable = true,
            notes = LocalizedText(
                "ASF 10.12.2025 (İH 25/25) Cədvəl 1 və Cədvəl 2 rəsmi şərtləri. Gözləmə müddəti: 7 gün.",
                "Official ASF Decision IH 25/25 (10 Dec 2025) Table 1 & Table 2 rates. Waiting period: 7 days.",
                "Официальные тарифы ASF (решение № 25/25 от 10.12.2025). Период ожидания: 7 дней.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "wheat",
            name = LocalizedText("Buğda (Payızlıq və Yazlıq)", "Wheat (Winter & Spring)", "Пшеница (озимая и яровая)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            supportsCultivationMode = true,
            minYieldRainfed = 5.2,
            minYieldIrrigated = 18.0,
            maxYieldSentnerHa = 167.0,
            defaultYieldRainfed = 22.0,
            defaultYieldIrrigated = 35.0,
            minPriceAznSentner = 30.0,
            maxPriceAznSentner = 45.0,
            defaultPriceAznSentner = 35.0,
            supportsStemLoss = true,
            stemLossRatioOfBase = 0.40,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 1.00,
            notes = LocalizedText(
                "ASF buğda hədləri: 5.2–167 sentner/ha, 30–45 AZN/sentner. Gövdə/küləş təminatı mövcuddur.",
                "ASF wheat limits: 5.2–167 centners/ha, 30–45 AZN/centner. Optional stem/straw loss coverage.",
                "Нормы ASF для пшеницы: 5.2–167 ц/га, 30–45 AZN/ц. Доступно покрытие потери стебля.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "corn_grain",
            name = LocalizedText("Qarğıdalı (Dənlik)", "Corn (Grain)", "Кукуруза (на зерно)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 2.0,
            maxYieldSentnerHa = 200.0,
            defaultYieldIrrigated = 65.0,
            minPriceAznSentner = 40.0,
            maxPriceAznSentner = 55.0,
            defaultPriceAznSentner = 45.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.72,
            notes = LocalizedText(
                "ASF dənlik qarğıdalı hədləri: 2–200 sentner/ha, 40–55 AZN/sentner.",
                "ASF grain corn limits: 2–200 centners/ha, 40–55 AZN/centner.",
                "Нормы ASF для зерновой кукурузы: 2–200 ц/га, 40–55 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "corn_silage",
            name = LocalizedText("Qarğıdalı (Silos / Yemlik)", "Corn (Silage / Forage)", "Кукуруза (силосная)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 135.0,
            maxYieldSentnerHa = 2500.0,
            defaultYieldIrrigated = 350.0,
            minPriceAznSentner = 3.0,
            maxPriceAznSentner = 5.0,
            defaultPriceAznSentner = 4.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.65,
            notes = LocalizedText(
                "ASF silos qarğıdalı hədləri: 135–2500 sentner/ha, 3–5 AZN/sentner.",
                "ASF silage corn limits: 135–2500 centners/ha, 3–5 AZN/centner.",
                "Нормы ASF для силосной кукурузы: 135–2500 ц/га, 3–5 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "cotton",
            name = LocalizedText("Pambıq", "Cotton", "Хлопчатник"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 1.0,
            maxYieldSentnerHa = 54.3,
            defaultYieldIrrigated = 32.0,
            minPriceAznSentner = 50.0,
            maxPriceAznSentner = 65.0,
            defaultPriceAznSentner = 60.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.56,
            regionBaseOverrides = mapOf(
                "merkezi_aran" to 0.95,
                "mil_mugan" to 0.95,
                "shirvan_salyan" to 0.95,
                "agcabedi" to 1.18,
                "terter" to 1.18,
                "qarabag" to 1.18,
                "ganja_dashkesen" to 2.91,
                "qazax_tovuz" to 2.91,
            ),
            notes = LocalizedText(
                "ASF pambıq hədləri: 1–54.3 sentner/ha, 50–65 AZN/sentner (Aran ~0.95%, Qarabağ ~1.18%).",
                "ASF cotton limits: 1–54.3 centners/ha, 50–65 AZN/centner (Aran ~0.95%, Karabakh ~1.18%).",
                "Нормы ASF для хлопка: 1–54.3 ц/га, 50–65 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "potato",
            name = LocalizedText("Kartof", "Potato", "Картофель"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 9.0,
            maxYieldSentnerHa = 900.0,
            defaultYieldIrrigated = 220.0,
            minPriceAznSentner = 40.0,
            maxPriceAznSentner = 100.0,
            defaultPriceAznSentner = 55.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.80,
            notes = LocalizedText(
                "ASF kartof hədləri: 9–900 sentner/ha, 40–100 AZN/sentner.",
                "ASF potato limits: 9–900 centners/ha, 40–100 AZN/centner.",
                "Нормы ASF для картофеля: 9–900 ц/га, 40–100 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "tomato_table",
            name = LocalizedText("Pomidor (Süfrəlik)", "Tomato (Table)", "Томат (столовый)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 100.0,
            maxYieldSentnerHa = 2500.0,
            defaultYieldIrrigated = 300.0,
            minPriceAznSentner = 40.0,
            maxPriceAznSentner = 130.0,
            defaultPriceAznSentner = 60.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.85,
            notes = LocalizedText(
                "ASF süfrəlik pomidor hədləri: 100–2500 sentner/ha, 40–130 AZN/sentner.",
                "ASF table tomato limits: 100–2500 centners/ha, 40–130 AZN/centner.",
                "Нормы ASF для столового томата: 100–2500 ц/га, 40–130 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "tomato_industrial",
            name = LocalizedText("Pomidor (Tomatlıq)", "Tomato (Processing)", "Томат (переработка)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 100.0,
            maxYieldSentnerHa = 2500.0,
            defaultYieldIrrigated = 450.0,
            minPriceAznSentner = 30.0,
            maxPriceAznSentner = 50.0,
            defaultPriceAznSentner = 35.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.85,
            notes = LocalizedText(
                "ASF tomatlıq pomidor hədləri: 100–2500 sentner/ha, 30–50 AZN/sentner.",
                "ASF processing tomato limits: 100–2500 centners/ha, 30–50 AZN/centner.",
                "Нормы ASF для технического томата: 100–2500 ц/га, 30–50 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "sugar_beet",
            name = LocalizedText("Şəkər çuğunduru", "Sugar Beet", "Сахарная свёкла"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 8.0,
            maxYieldSentnerHa = 930.0,
            defaultYieldIrrigated = 420.0,
            minPriceAznSentner = 30.0,
            maxPriceAznSentner = 60.0,
            defaultPriceAznSentner = 35.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.72,
            notes = LocalizedText(
                "ASF şəkər çuğunduru hədləri: 8–930 sentner/ha, 30–60 AZN/sentner.",
                "ASF sugar beet limits: 8–930 centners/ha, 30–60 AZN/centner.",
                "Нормы ASF для сахарной свёклы: 8–930 ц/га, 30–60 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "sunflower",
            name = LocalizedText("Günəbaxan", "Sunflower", "Подсолнечник"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 15.0,
            maxYieldSentnerHa = 30.0,
            defaultYieldIrrigated = 22.0,
            minPriceAznSentner = 30.0,
            maxPriceAznSentner = 150.0,
            defaultPriceAznSentner = 80.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.78,
            notes = LocalizedText(
                "ASF günəbaxan hədləri: 15–30 sentner/ha, 30–150 AZN/sentner.",
                "ASF sunflower limits: 15–30 centners/ha, 30–150 AZN/centner.",
                "Нормы ASF для подсолнечника: 15–30 ц/га, 30–150 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "tobacco",
            name = LocalizedText("Tütün", "Tobacco", "Табак"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 10.0,
            maxYieldSentnerHa = 200.0,
            defaultYieldIrrigated = 28.0,
            minPriceAznSentner = 18.0,
            maxPriceAznSentner = 30.0,
            defaultPriceAznSentner = 30.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.85,
            notes = LocalizedText(
                "ASF tütün hədləri: maks. 200 sentner/ha, maks. 30 AZN/sentner.",
                "ASF tobacco limits: up to 200 centners/ha, max 30 AZN/centner.",
                "Нормы ASF для табака: до 200 ц/га, макс. 30 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "alfalfa",
            name = LocalizedText("Yonca", "Alfalfa", "Люцерна"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 20.0,
            maxYieldSentnerHa = 160.0,
            defaultYieldIrrigated = 85.0,
            minPriceAznSentner = 15.0,
            maxPriceAznSentner = 35.0,
            defaultPriceAznSentner = 25.0,
            waitingPeriodDays = 7,
            regionalBaseScaleVsBarley = 0.70,
            notes = LocalizedText(
                "ASF yonca hədləri: 20–160 sentner/ha, 15–35 AZN/sentner.",
                "ASF alfalfa limits: 20–160 centners/ha, 15–35 AZN/centner.",
                "Нормы ASF для люцерны: 20–160 ц/га, 15–35 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "hazelnut",
            name = LocalizedText("Fındıq", "Hazelnut", "Фундук"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 0.1,
            maxYieldSentnerHa = 135.0,
            defaultYieldIrrigated = 18.0,
            minPriceAznSentner = 350.0,
            maxPriceAznSentner = 550.0,
            defaultPriceAznSentner = 420.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.68,
            regionBaseOverrides = mapOf(
                "sheki_zaqatala" to 3.21,
                "quba_xacmaz" to 1.31,
            ),
            notes = LocalizedText(
                "ASF fındıq hədləri: 0.1–135 sentner/ha, 350–550 AZN/sentner (Şəki-Zaqatala 3.21%, Quba-Xaçmaz 1.31%).",
                "ASF hazelnut limits: 0.1–135 centners/ha, 350–550 AZN/centner.",
                "Нормы ASF для фундука: 0.1–135 ц/га, 350–550 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "grape_table",
            name = LocalizedText("Üzüm (Süfrə)", "Grape (Table)", "Виноград (столовый)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 2.4,
            maxYieldSentnerHa = 500.0,
            defaultYieldIrrigated = 120.0,
            minPriceAznSentner = 40.0,
            maxPriceAznSentner = 90.0,
            defaultPriceAznSentner = 60.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.90,
            notes = LocalizedText(
                "ASF süfrə üzümü hədləri: 2.4–500 sentner/ha, 40–90 AZN/sentner.",
                "ASF table grape limits: 2.4–500 centners/ha, 40–90 AZN/centner.",
                "Нормы ASF для столового винограда: 2.4–500 ц/га, 40–90 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "grape_wine",
            name = LocalizedText("Üzüm (Texniki / Şərablıq)", "Grape (Wine / Technical)", "Виноград (технический)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 108.0,
            maxYieldSentnerHa = 800.0,
            defaultYieldIrrigated = 160.0,
            minPriceAznSentner = 30.0,
            maxPriceAznSentner = 50.0,
            defaultPriceAznSentner = 40.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.85,
            notes = LocalizedText(
                "ASF texniki üzüm hədləri: 108–800 sentner/ha, 30–50 AZN/sentner.",
                "ASF wine grape limits: 108–800 centners/ha, 30–50 AZN/centner.",
                "Нормы ASF для технического винограда: 108–800 ц/га, 30–50 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "pomegranate",
            name = LocalizedText("Nar", "Pomegranate", "Гранат"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 10.0,
            maxYieldSentnerHa = 250.0,
            defaultYieldIrrigated = 50.0,
            minPriceAznSentner = 35.0,
            maxPriceAznSentner = 90.0,
            defaultPriceAznSentner = 50.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.85,
            notes = LocalizedText(
                "ASF nar nümunəsi: orta 50 sentner/ha × 50 AZN/sentner = 2500 AZN sığorta məbləği.",
                "ASF pomegranate guide: typical 50 centners/ha × 50 AZN/centner.",
                "Нормы ASF для граната: типично 50 ц/га × 50 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "persimmon",
            name = LocalizedText("Xurma (Karalyok)", "Persimmon", "Хурма"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 50.0,
            maxYieldSentnerHa = 280.0,
            defaultYieldIrrigated = 120.0,
            minPriceAznSentner = 30.0,
            maxPriceAznSentner = 75.0,
            defaultPriceAznSentner = 45.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.88,
            regionBaseOverrides = mapOf(
                "merkezi_aran" to 2.14,
                "mil_mugan" to 2.14,
                "sheki_zaqatala" to 4.36,
            ),
            notes = LocalizedText(
                "ASF xurma hədləri: 50–280 sentner/ha; baza tarifləri bölgəyə görə 2.14%–4.36%.",
                "ASF persimmon limits: 50–280 centners/ha; base tariffs 2.14%–4.36%.",
                "Нормы ASF для хурмы: 50–280 ц/га; базовые тарифы 2.14%–4.36%.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "apple",
            name = LocalizedText("Alma (Meyvə bağları)", "Apple (Orchards)", "Яблоня (сады)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 20.0,
            maxYieldSentnerHa = 450.0,
            defaultYieldIrrigated = 140.0,
            minPriceAznSentner = 40.0,
            maxPriceAznSentner = 120.0,
            defaultPriceAznSentner = 70.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.96,
            notes = LocalizedText(
                "ASF alma bağı: 20–450 sentner/ha, 40–120 AZN/sentner (şaxtavurma, dolu, fırtına və s.).",
                "ASF apple orchard: 20–450 centners/ha, 40–120 AZN/centner.",
                "Яблоневый сад: 20–450 ц/га, 40–120 AZN/ц.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "stone_fruits",
            name = LocalizedText("Şaftalı, Ərik, Gilas, Gavalı", "Stone Fruits (Peach, Apricot, Cherry, Plum)", "Косточковые (Персик, Абрикос, Вишня, Слива)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 15.0,
            maxYieldSentnerHa = 280.0,
            defaultYieldIrrigated = 90.0,
            minPriceAznSentner = 50.0,
            maxPriceAznSentner = 160.0,
            defaultPriceAznSentner = 85.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 1.02,
            notes = LocalizedText(
                "Çəyirdəkli meyvə bağları üzrə təxmini ASF sığorta kalkulyasiyası.",
                "ASF orchard insurance calculation for stone fruit orchards.",
                "Расчёт агрострахования для косточковых плодовых садов.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "citrus",
            name = LocalizedText("Sitrus (Mandarin, Limon)", "Citrus (Mandarin, Lemon)", "Цитрусовые (Мандарин, Лимон)"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 20.0,
            maxYieldSentnerHa = 300.0,
            defaultYieldIrrigated = 110.0,
            minPriceAznSentner = 55.0,
            maxPriceAznSentner = 140.0,
            defaultPriceAznSentner = 80.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.92,
            notes = LocalizedText(
                "Lənkəran-Astara və subtropik bölgələrdə sitrus bağlarının şaxtavurma və dolu sığortası.",
                "Subtropical citrus orchard coverage for frost, hail, and storm.",
                "Страхование цитрусовых садов от заморозков, града и бурь.",
            ),
        ),
        InsuranceCropTermsDef(
            id = "olive",
            name = LocalizedText("Zeytun", "Olive", "Олива"),
            unitLabel = LocalizedText("sentner", "centner (100 kg)", "центнер (100 кг)"),
            minYieldIrrigated = 10.0,
            maxYieldSentnerHa = 180.0,
            defaultYieldIrrigated = 60.0,
            minPriceAznSentner = 80.0,
            maxPriceAznSentner = 180.0,
            defaultPriceAznSentner = 120.0,
            waitingPeriodDays = 10,
            regionalBaseScaleVsBarley = 0.85,
            notes = LocalizedText(
                "Abşeron-Xızı və digər bölgələrdə zeytun bağlarının sığortası.",
                "Olive orchard coverage for Absheron-Khizi and other regions.",
                "Страхование оливковых садов.",
            ),
        ),
    )

    fun regionById(id: String): InsuranceRegionRateDef =
        regionRates.firstOrNull { it.id == id } ?: regionRates.first()

    fun cropById(id: String): InsuranceCropTermsDef =
        crops.firstOrNull { it.id == id } ?: crops.first()

    fun baseTariffPctFor(region: InsuranceRegionRateDef, crop: InsuranceCropTermsDef): Double {
        if (crop.id == "barley") return region.barleyBasePct
        crop.regionBaseOverrides[region.id]?.let { return it }
        return ((region.barleyBasePct * crop.regionalBaseScaleVsBarley) * 100.0).roundToInt() / 100.0
    }

    fun diseaseTariffPctFor(region: InsuranceRegionRateDef): Double = region.barleyDiseasePct

    fun stemLossTariffPctFor(region: InsuranceRegionRateDef, crop: InsuranceCropTermsDef): Double {
        if (!crop.supportsStemLoss) return 0.0
        if (crop.id == "barley") return region.barleyStemPct
        val base = baseTariffPctFor(region, crop)
        return ((base * crop.stemLossRatioOfBase) * 100.0).roundToInt() / 100.0
    }

    fun calculate(input: InsuranceCalculationInput): InsuranceCalculationResult {
        val region = regionById(input.regionId)
        val crop = cropById(input.cropId)

        val areaHa = if (input.areaIsSot) {
            (input.areaValue / 100.0).coerceAtLeast(0.0)
        } else {
            input.areaValue.coerceAtLeast(0.0)
        }

        val minYield = crop.minYieldFor(input.cultivationType)
        val maxYield = crop.maxYieldSentnerHa
        val rawYield = input.expectedYieldSentnerHa.coerceAtLeast(0.0)
        val effectiveYield = rawYield.coerceIn(minYield, maxYield)
        val isYieldClamped = rawYield > 0.0 && (rawYield < minYield || rawYield > maxYield)

        val minPrice = crop.minPriceAznSentner
        val maxPrice = crop.maxPriceAznSentner
        val rawPrice = input.marketPriceAznSentner.coerceAtLeast(0.0)
        val effectivePrice = rawPrice.coerceIn(minPrice, maxPrice)
        val isPriceClamped = rawPrice > 0.0 && (rawPrice < minPrice || rawPrice > maxPrice)

        // ASF Section 6: Sığorta məbləği = Sahə (ha) × Məhsuldarlıq (sentner/ha) × Qiymət (AZN/sentner)
        val insuredSumAzn = if (rawYield <= 0.0 || rawPrice <= 0.0 || areaHa <= 0.0) {
            0.0
        } else {
            areaHa * effectiveYield * effectivePrice
        }

        val basePct = baseTariffPctFor(region, crop)
        val diseasePct = if (input.includeDiseasesAndPests) diseaseTariffPctFor(region) else 0.0
        val stemPct = if (crop.supportsStemLoss && input.includeStemLoss) stemLossTariffPctFor(region, crop) else 0.0
        val totalTariffPct = ((basePct + diseasePct + stemPct) * 100.0).roundToInt() / 100.0

        // ASF Section 9.6: Sığorta haqqı = Sığorta məbləği × sığorta tarifi / 100
        val grossBeforeDiscounts = insuredSumAzn * (totalTariffPct / 100.0)

        // ASF Section 10: Güzəştlər (Gənc fermer 5%, Dolu konstruksiya 5%, Zərərsizlik 5%/10%/15%; cəm <= 25%)
        val youngDiscount = if (input.isYoungFarmer) 5 else 0
        val hailDiscount = if (input.hasHailProtection) 5 else 0
        val claimFreeDiscount = when {
            input.claimFreeYears >= 3 -> 15
            input.claimFreeYears == 2 -> 10
            input.claimFreeYears == 1 -> 5
            else -> 0
        }
        val rawDiscount = youngDiscount + hailDiscount + claimFreeDiscount
        val appliedDiscount = rawDiscount.coerceAtMost(25)
        val discountAmount = grossBeforeDiscounts * (appliedDiscount / 100.0)
        val grossAfterDiscounts = (grossBeforeDiscounts - discountAmount).coerceAtLeast(0.0)

        // ASF Section 9.2 & 9.6: 50% dövlət dəstəyi
        val stateSubsidy = if (input.applyStateSubsidy) grossAfterDiscounts * 0.50 else 0.0
        val farmerPays = (grossAfterDiscounts - stateSubsidy).coerceAtLeast(0.0)
        val firstInstallmentMin = farmerPays * 0.25 // Section 9.5
        val perHaCost = if (areaHa > 0.0) farmerPays / areaHa else 0.0

        // ASF Section 19 & Cədvəl 2: Zərər və sığorta ödənişi hesablanması
        val damagePct = input.simulatedDamagePct.coerceIn(0, 100)
        val useDiseaseDeductible = input.simulateDiseaseClaim && input.includeDiseasesAndPests
        val deductiblePct = if (useDiseaseDeductible) 30 else 10
        val aggregateLimitPct = if (useDiseaseDeductible) 50 else 100

        val grossLossAzn = insuredSumAzn * (damagePct / 100.0)
        val deductibleAzn = insuredSumAzn * (deductiblePct / 100.0)
        val uncappedPayout = (grossLossAzn - deductibleAzn).coerceAtLeast(0.0)
        val maxAggregateAzn = insuredSumAzn * (aggregateLimitPct / 100.0)
        val simulatedPayout = uncappedPayout.coerceAtMost(maxAggregateAzn)

        return InsuranceCalculationResult(
            region = region,
            crop = crop,
            areaHa = areaHa,
            rawYieldSentnerHa = rawYield,
            effectiveYieldSentnerHa = effectiveYield,
            minAllowedYieldSentnerHa = minYield,
            maxAllowedYieldSentnerHa = maxYield,
            isYieldClamped = isYieldClamped,
            rawPriceAznSentner = rawPrice,
            effectivePriceAznSentner = effectivePrice,
            minAllowedPriceAznSentner = minPrice,
            maxAllowedPriceAznSentner = maxPrice,
            isPriceClamped = isPriceClamped,
            insuredSumAzn = insuredSumAzn,
            baseTariffPct = basePct,
            diseasePestTariffPct = diseasePct,
            stemLossTariffPct = stemPct,
            totalTariffPct = totalTariffPct,
            grossPremiumBeforeDiscountsAzn = grossBeforeDiscounts,
            youngFarmerDiscountPct = youngDiscount,
            hailProtectionDiscountPct = hailDiscount,
            claimFreeDiscountPct = claimFreeDiscount,
            rawDiscountPct = rawDiscount,
            appliedDiscountPct = appliedDiscount,
            discountAmountAzn = discountAmount,
            grossPremiumAfterDiscountsAzn = grossAfterDiscounts,
            stateSubsidyAzn = stateSubsidy,
            farmerPaysAzn = farmerPays,
            firstInstallmentMinAzn = firstInstallmentMin,
            perHectareCostAzn = perHaCost,
            simulatedDamagePct = damagePct,
            simulatedDeductiblePct = deductiblePct,
            simulatedAggregateLimitPct = aggregateLimitPct,
            simulatedGrossLossAzn = grossLossAzn,
            simulatedDeductibleAzn = deductibleAzn,
            simulatedPayoutAzn = simulatedPayout,
        )
    }

    fun filterBranches(query: String): List<AqroSigortaBranch> {
        val norm = CropProtectionCatalog.normalizeSearch(query)
        if (norm.isBlank()) return branches
        return branches.filter { branch ->
            CropProtectionCatalog.normalizeSearch(
                "${branch.name} ${branch.address} ${branch.phone} ${branch.regionTag}"
            ).contains(norm)
        }
    }

    fun filterRegions(query: String): List<InsuranceRegionRateDef> {
        val norm = CropProtectionCatalog.normalizeSearch(query)
        if (norm.isBlank()) return regionRates
        return regionRates.filter { region ->
            CropProtectionCatalog.normalizeSearch(
                "${region.name.az} ${region.name.en} ${region.name.ru}"
            ).contains(norm)
        }
    }

    fun filterCrops(query: String, language: AppLanguage): List<InsuranceCropTermsDef> {
        val norm = CropProtectionCatalog.normalizeSearch(query)
        if (norm.isBlank()) return crops
        return crops.filter { crop ->
            CropProtectionCatalog.normalizeSearch(
                "${crop.name.az} ${crop.name.en} ${crop.name.ru} ${crop.name.get(language)}"
            ).contains(norm)
        }
    }
}
