package com.example.domain

import java.util.Calendar
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ClimateForecastConfidence {
    LOW,        // < 3 years
    MODERATE,   // 3 ..< 10 years
    HIGH,       // 10 ..< 20 years
    WMO_NORMAL, // >= 20 years (classic climatology baseline)
}

enum class ClimateRiskTier {
    LOW,
    MODERATE,
    HIGH,
}

enum class ClimateAdvisoryFlag {
    WARMING_SHIFT,
    DRYING_TREND,
    HIGH_IRRIGATION_DEFICIT,
    LATE_SPRING_FROST,
    SUMMER_HEAT_STRESS,
    AUTUMN_HEAVY_RAIN,
    SEVERE_WIND_RISK,
    SURPLUS_MOISTURE,
}

data class ClimateMonthForecast(
    val calendarMonth: Int, // 1..12
    val year: Int,
    val projectedTempMeanC: Double,
    val projectedTempMinC: Double,
    val projectedTempMaxC: Double,
    val projectedPrecipMm: Double,
    val precipRangeLowMm: Double,
    val precipRangeHighMm: Double,
    val projectedEt0Mm: Double,
    val projectedWaterBalanceMm: Double,
    val projectedRainyDays: Double,
    val frostProbabilityPct: Int,
    val heatProbabilityPct: Int,
    val heavyRainProbabilityPct: Int,
    val riskTier: ClimateRiskTier,
)

data class ClimateRiskOutlook(
    val springFrostRiskPct: Int,
    val summerHeatDroughtRiskPct: Int,
    val autumnHeavyRainRiskPct: Int,
    val winterSevereFreezeRiskPct: Int,
    val annualSevereWindYearsPct: Int,
)

data class ClimateForecastReport(
    val analyzedYearsSpan: Double,
    val completeYearsCount: Int,
    val confidence: ClimateForecastConfidence,
    val tempTrendPerDecadeC: Double,
    val precipTrendPerDecadeMm: Double,
    val et0TrendPerDecadeMm: Double,
    val waterBalanceTrendPerDecadeMm: Double,
    val hotDaysTrendPerDecade: Double,
    val frostDaysTrendPerDecade: Double,
    val projectedAnnualTempMeanC: Double,
    val projectedAnnualPrecipMm: Double,
    val projectedAnnualEt0Mm: Double,
    val projectedAnnualWaterBalanceMm: Double,
    val estimatedIrrigationNeedMm: Double,
    val projectedGddBase10C: Double,
    val projectedFrostFreeDays: Int,
    val next12Months: List<ClimateMonthForecast>,
    val riskOutlook: ClimateRiskOutlook,
    val advisoryFlags: Set<ClimateAdvisoryFlag>,
)

object ClimateForecastEngine {

    fun buildForecast(
        summary: ClimateHistorySummary,
        referenceCalendar: Calendar = Calendar.getInstance(),
    ): ClimateForecastReport? {
        if (summary.daysCount < 30 || summary.monthlyChronological.isEmpty()) return null

        val monthly = summary.monthlyChronological
        val yearsSpan = (summary.daysCount / 365.25).coerceAtLeast(monthly.size / 12.0)

        val completeYears = summary.yearlySummaries.filter { it.daysCount >= 330 }
            .ifEmpty { summary.yearlySummaries.filter { it.daysCount >= 250 } }
        val completeYearCount = completeYears.size

        val confidence = when {
            yearsSpan >= 19.5 || completeYearCount >= 20 -> ClimateForecastConfidence.WMO_NORMAL
            yearsSpan >= 9.5 || completeYearCount >= 10 -> ClimateForecastConfidence.HIGH
            yearsSpan >= 2.8 || completeYearCount >= 3 -> ClimateForecastConfidence.MODERATE
            else -> ClimateForecastConfidence.LOW
        }

        // 1) Deseasonalized monthly temperature linear trend (°C per decade)
        val monthMeanClimatology = (1..12).associateWith { m ->
            val vals = monthly.filter { parseMonth(it.yearMonth) == m }.map { it.avgTempMean }
            if (vals.isNotEmpty()) vals.average() else summary.avgTempC
        }
        val tempTrendPerYear = if (monthly.size >= 24) {
            val points = monthly.mapIndexedNotNull { _, row ->
                val calYear = parseYear(row.yearMonth) ?: return@mapIndexedNotNull null
                val calMonth = parseMonth(row.yearMonth) ?: return@mapIndexedNotNull null
                val x = calYear + (calMonth - 0.5) / 12.0
                val baseline = monthMeanClimatology[calMonth] ?: summary.avgTempC
                x to (row.avgTempMean - baseline)
            }
            linearSlope(points)
        } else {
            0.0
        }
        val tempTrendPerDecadeC = tempTrendPerYear * 10.0

        // 2) Complete-year linear regressions for precipitation, ET0, water balance, hot & frost days
        val precipSlopePerYear = if (completeYears.size >= 3) {
            linearSlope(
                completeYears.mapNotNull { y ->
                    y.year.toDoubleOrNull()?.let { yr -> yr to y.totalPrecipMm }
                }
            )
        } else 0.0

        val et0SlopePerYear = if (completeYears.size >= 3) {
            linearSlope(
                completeYears.mapNotNull { y ->
                    y.year.toDoubleOrNull()?.let { yr -> yr to y.totalEt0Mm }
                }
            )
        } else 0.0

        val precipTrendPerDecadeMm = precipSlopePerYear * 10.0
        val et0TrendPerDecadeMm = et0SlopePerYear * 10.0
        val waterBalanceTrendPerDecadeMm = precipTrendPerDecadeMm - et0TrendPerDecadeMm

        // Monthly-derived annual hot/frost day counts for complete years
        val completeYearSet = completeYears.map { it.year }.toSet()
        val monthlyByYear = monthly.groupBy { it.yearMonth.take(4) }
        val hotDaysSlopePerYear = if (completeYearSet.size >= 3) {
            linearSlope(
                completeYears.mapNotNull { y ->
                    val yrNum = y.year.toDoubleOrNull() ?: return@mapNotNull null
                    val sumHot = monthlyByYear[y.year].orEmpty().sumOf { it.heatDays }.toDouble()
                    yrNum to sumHot
                }
            )
        } else 0.0
        val frostDaysSlopePerYear = if (completeYearSet.size >= 3) {
            linearSlope(
                completeYears.mapNotNull { y ->
                    val yrNum = y.year.toDoubleOrNull() ?: return@mapNotNull null
                    val sumFrost = monthlyByYear[y.year].orEmpty().sumOf { it.frostDays }.toDouble()
                    yrNum to sumFrost
                }
            )
        } else 0.0

        // 3) Climatology per calendar month (1..12) + gentle trend projection for next 12 months
        val byCalendarMonth = monthly.groupBy { parseMonth(it.yearMonth) ?: 0 }
        val startCal = (referenceCalendar.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, 1)
        }

        // Bounded trend adjustment over a 1-year horizon so noisy short series do not blow up
        val trendTrustFactor = when {
            yearsSpan >= 10.0 -> 1.0
            yearsSpan >= 3.0 -> 0.5
            else -> 0.0
        }
        val annualTempDrift = (tempTrendPerYear * trendTrustFactor).coerceIn(-0.6, 0.6)
        val annualPrecipRatio = if (summary.totalPrecipMm > 0.0 && yearsSpan > 0.0) {
            val meanAnnualPrecip = (summary.totalPrecipMm / yearsSpan).coerceAtLeast(50.0)
            (1.0 + (precipSlopePerYear * trendTrustFactor) / meanAnnualPrecip).coerceIn(0.85, 1.15)
        } else 1.0
        val annualEt0Ratio = if (summary.totalEt0Mm > 0.0 && yearsSpan > 0.0) {
            val meanAnnualEt0 = (summary.totalEt0Mm / yearsSpan).coerceAtLeast(50.0)
            (1.0 + (et0SlopePerYear * trendTrustFactor) / meanAnnualEt0).coerceIn(0.88, 1.15)
        } else 1.0

        val next12Months = (0 until 12).map { offset ->
            val cal = (startCal.clone() as Calendar).apply { add(Calendar.MONTH, offset) }
            val m = cal.get(Calendar.MONTH) + 1
            val yr = cal.get(Calendar.YEAR)
            val rows = byCalendarMonth[m].orEmpty()
            if (rows.isEmpty()) {
                ClimateMonthForecast(
                    calendarMonth = m,
                    year = yr,
                    projectedTempMeanC = summary.avgTempC,
                    projectedTempMinC = summary.avgTempMinC,
                    projectedTempMaxC = summary.avgTempMaxC,
                    projectedPrecipMm = 0.0,
                    precipRangeLowMm = 0.0,
                    precipRangeHighMm = 0.0,
                    projectedEt0Mm = 0.0,
                    projectedWaterBalanceMm = 0.0,
                    projectedRainyDays = 0.0,
                    frostProbabilityPct = 0,
                    heatProbabilityPct = 0,
                    heavyRainProbabilityPct = 0,
                    riskTier = ClimateRiskTier.LOW,
                )
            } else {
                val baseTempMean = rows.map { it.avgTempMean }.average() + annualTempDrift
                val baseTempMin = rows.map { it.avgTempMin }.average() + annualTempDrift * 0.9
                val baseTempMax = rows.map { it.avgTempMax }.average() + annualTempDrift * 1.1
                val precipValues = rows.map { it.totalPrecipMm }.sorted()
                val basePrecip = (precipValues.average() * annualPrecipRatio).coerceAtLeast(0.0)
                val pLow = percentile(precipValues, 0.25).coerceAtLeast(0.0)
                val pHigh = percentile(precipValues, 0.75).coerceAtLeast(pLow)
                val baseEt0 = (rows.map { it.totalEt0Mm }.average() * annualEt0Ratio).coerceAtLeast(0.0)
                val balance = basePrecip - baseEt0
                val rainyDays = rows.map { it.rainyDays.toDouble() }.average()

                val frostPct = ((rows.count { it.frostDays > 0 } * 100.0) / rows.size).roundToInt().coerceIn(0, 100)
                val heatPct = ((rows.count { it.heatDays > 0 } * 100.0) / rows.size).roundToInt().coerceIn(0, 100)
                val heavyRainPct = ((rows.count { it.heavyRainDays > 0 } * 100.0) / rows.size).roundToInt().coerceIn(0, 100)

                val maxHazardPct = maxOf(frostPct, heatPct, heavyRainPct)
                val tier = when {
                    maxHazardPct >= 50 || (balance < -110.0 && baseTempMax >= 30.0) -> ClimateRiskTier.HIGH
                    maxHazardPct >= 25 || balance < -60.0 -> ClimateRiskTier.MODERATE
                    else -> ClimateRiskTier.LOW
                }

                ClimateMonthForecast(
                    calendarMonth = m,
                    year = yr,
                    projectedTempMeanC = baseTempMean,
                    projectedTempMinC = baseTempMin,
                    projectedTempMaxC = baseTempMax,
                    projectedPrecipMm = basePrecip,
                    precipRangeLowMm = pLow,
                    precipRangeHighMm = pHigh,
                    projectedEt0Mm = baseEt0,
                    projectedWaterBalanceMm = balance,
                    projectedRainyDays = rainyDays,
                    frostProbabilityPct = frostPct,
                    heatProbabilityPct = heatPct,
                    heavyRainProbabilityPct = heavyRainPct,
                    riskTier = tier,
                )
            }
        }

        val projAnnualTemp = next12Months.map { it.projectedTempMeanC }.average()
        val projAnnualPrecip = next12Months.sumOf { it.projectedPrecipMm }
        val projAnnualEt0 = next12Months.sumOf { it.projectedEt0Mm }
        val projAnnualBalance = projAnnualPrecip - projAnnualEt0

        // Growing-season effective irrigation deficit (ET0 - 0.8 * Precip when temp >= 10°C)
        val irrigationNeed = next12Months
            .filter { it.projectedTempMeanC >= 10.0 }
            .sumOf { (it.projectedEt0Mm - it.projectedPrecipMm * 0.80).coerceAtLeast(0.0) }

        val gddTotal = summary.records.sumOf { (it.tempMean - 10.0).coerceAtLeast(0.0) }
        val projGddPerYear = if (yearsSpan > 0.0) gddTotal / yearsSpan else 0.0

        val avgFrostDaysPerYear = if (yearsSpan > 0.0) summary.frostDays / yearsSpan else 0.0
        val frostFreeDays = (365.0 - avgFrostDaysPerYear).roundToInt().coerceIn(0, 365)

        // 4) Seasonal Risk Outlook across historical years
        val springMonths = setOf(3, 4, 5)
        val summerMonths = setOf(6, 7, 8)
        val autumnMonths = setOf(9, 10, 11)
        val winterMonths = setOf(12, 1, 2)

        val springFrostRiskPct = yearSeasonRiskPct(monthlyByYear) { yrRows ->
            yrRows.any { (parseMonth(it.yearMonth) in springMonths) && it.frostDays > 0 }
        }
        val summerHeatDroughtRiskPct = yearSeasonRiskPct(monthlyByYear) { yrRows ->
            yrRows.any { (parseMonth(it.yearMonth) in summerMonths) && (it.heatDays >= 5 || it.totalPrecipMm < 15.0 && it.totalEt0Mm > 110.0) }
        }
        val autumnHeavyRainRiskPct = yearSeasonRiskPct(monthlyByYear) { yrRows ->
            yrRows.any { (parseMonth(it.yearMonth) in autumnMonths) && (it.heavyRainDays > 0 || it.stormDays > 0) }
        }
        val winterSevereFreezeRiskPct = yearSeasonRiskPct(monthlyByYear) { yrRows ->
            yrRows.any { (parseMonth(it.yearMonth) in winterMonths) && it.minTemp <= -5.0 }
        }
        val severeWindYearsPct = yearSeasonRiskPct(monthlyByYear) { yrRows ->
            yrRows.any { it.highWindDays > 0 || it.stormDays > 0 }
        }

        val riskOutlook = ClimateRiskOutlook(
            springFrostRiskPct = springFrostRiskPct,
            summerHeatDroughtRiskPct = summerHeatDroughtRiskPct,
            autumnHeavyRainRiskPct = autumnHeavyRainRiskPct,
            winterSevereFreezeRiskPct = winterSevereFreezeRiskPct,
            annualSevereWindYearsPct = severeWindYearsPct,
        )

        val flags = buildSet {
            if (tempTrendPerDecadeC >= 0.25) add(ClimateAdvisoryFlag.WARMING_SHIFT)
            if (precipTrendPerDecadeMm <= -20.0 || waterBalanceTrendPerDecadeMm <= -30.0) add(ClimateAdvisoryFlag.DRYING_TREND)
            if (irrigationNeed >= 350.0 || projAnnualBalance <= -300.0) add(ClimateAdvisoryFlag.HIGH_IRRIGATION_DEFICIT)
            if (springFrostRiskPct >= 30) add(ClimateAdvisoryFlag.LATE_SPRING_FROST)
            if (summerHeatDroughtRiskPct >= 40) add(ClimateAdvisoryFlag.SUMMER_HEAT_STRESS)
            if (autumnHeavyRainRiskPct >= 35) add(ClimateAdvisoryFlag.AUTUMN_HEAVY_RAIN)
            if (severeWindYearsPct >= 40) add(ClimateAdvisoryFlag.SEVERE_WIND_RISK)
            if (projAnnualBalance > 50.0) add(ClimateAdvisoryFlag.SURPLUS_MOISTURE)
        }

        return ClimateForecastReport(
            analyzedYearsSpan = yearsSpan,
            completeYearsCount = completeYearCount,
            confidence = confidence,
            tempTrendPerDecadeC = tempTrendPerDecadeC,
            precipTrendPerDecadeMm = precipTrendPerDecadeMm,
            et0TrendPerDecadeMm = et0TrendPerDecadeMm,
            waterBalanceTrendPerDecadeMm = waterBalanceTrendPerDecadeMm,
            hotDaysTrendPerDecade = hotDaysSlopePerYear * 10.0,
            frostDaysTrendPerDecade = frostDaysSlopePerYear * 10.0,
            projectedAnnualTempMeanC = projAnnualTemp,
            projectedAnnualPrecipMm = projAnnualPrecip,
            projectedAnnualEt0Mm = projAnnualEt0,
            projectedAnnualWaterBalanceMm = projAnnualBalance,
            estimatedIrrigationNeedMm = irrigationNeed,
            projectedGddBase10C = projGddPerYear,
            projectedFrostFreeDays = frostFreeDays,
            next12Months = next12Months,
            riskOutlook = riskOutlook,
            advisoryFlags = flags,
        )
    }

    private fun yearSeasonRiskPct(
        monthlyByYear: Map<String, List<ClimateMonthlySummary>>,
        predicate: (List<ClimateMonthlySummary>) -> Boolean,
    ): Int {
        val validYears = monthlyByYear.values.filter { it.isNotEmpty() }
        if (validYears.isEmpty()) return 0
        val matched = validYears.count(predicate)
        return ((matched * 100.0) / validYears.size).roundToInt().coerceIn(0, 100)
    }

    private fun parseYear(yearMonth: String): Int? = yearMonth.take(4).toIntOrNull()

    private fun parseMonth(yearMonth: String): Int? =
        if (yearMonth.length >= 7) yearMonth.substring(5, 7).toIntOrNull()?.takeIf { it in 1..12 } else null

    private fun linearSlope(points: List<Pair<Double, Double>>): Double {
        if (points.size < 2) return 0.0
        val meanX = points.sumOf { it.first } / points.size
        val meanY = points.sumOf { it.second } / points.size
        var num = 0.0
        var den = 0.0
        points.forEach { (x, y) ->
            val dx = x - meanX
            num += dx * (y - meanY)
            den += dx.pow(2)
        }
        if (den < 1e-9) return 0.0
        val slope = num / den
        return if (slope.isFinite()) slope else 0.0
    }

    private fun percentile(sorted: List<Double>, q: Double): Double {
        if (sorted.isEmpty()) return 0.0
        if (sorted.size == 1) return sorted.first()
        val pos = q.coerceIn(0.0, 1.0) * (sorted.size - 1)
        val low = pos.toInt()
        val high = (low + 1).coerceAtMost(sorted.lastIndex)
        val frac = pos - low
        return sorted[low] + (sorted[high] - sorted[low]) * frac
    }

    fun stdDev(values: List<Double>): Double {
        if (values.size < 2) return 0.0
        val mean = values.average()
        val variance = values.sumOf { (it - mean).pow(2) } / values.size
        return sqrt(variance)
    }
}
