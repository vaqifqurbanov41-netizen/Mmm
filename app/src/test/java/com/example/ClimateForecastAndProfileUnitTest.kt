package com.example

import com.example.data.remote.HistoricalClimateResponse
import com.example.data.remote.HistoricalDailyDto
import com.example.data.remote.OpenMeteoService
import com.example.domain.ClimateAdvisoryFlag
import com.example.domain.ClimateForecastConfidence
import com.example.domain.ClimateForecastEngine
import com.example.domain.ClimateHistoryUtils
import com.example.i18n.AppLanguage
import com.example.ui.screens.resolveProfileFullName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.sin

class ClimateForecastAndProfileUnitTest {

    @Test
    fun resolveProfileFullNameUsesGoogleDisplayNameOnlyWhenSavedIsBlank() {
        assertEquals("Rəşad Əliyev", resolveProfileFullName(null, "Rəşad Əliyev"))
        assertEquals("Rəşad Əliyev", resolveProfileFullName("   ", " Rəşad Əliyev "))
        assertEquals("Fərdi Fermer", resolveProfileFullName("Fərdi Fermer", "Rəşad Əliyev"))
        assertEquals("", resolveProfileFullName(null, null))
    }

    @Test
    fun climateDateRangeSupportsUpTo30YearsAndRejectsOlderSpans() {
        val (start30y, end30y) = ClimateHistoryUtils.defaultDateRange(360)
        assertNotNull(ClimateHistoryUtils.validateDateRange(start30y, end30y))
        assertNotNull(ClimateHistoryUtils.validateDateRange("2010-01-01", "2026-01-01"))
        assertNull(ClimateHistoryUtils.validateDateRange("1990-01-01", "2026-01-01"))
        assertNull(ClimateHistoryUtils.validateDateRange("2025-02-01", "2024-02-01"))
    }

    @Test
    fun regionPresetsProvideLocalizedLabelsAcrossAllLanguages() {
        val preset = ClimateHistoryUtils.regionPresets.first()
        assertTrue(preset.localizedName(AppLanguage.AZ).isNotBlank())
        assertTrue(preset.localizedName(AppLanguage.EN).isNotBlank())
        assertTrue(preset.localizedName(AppLanguage.RU).isNotBlank())
    }

    @Test
    fun openMeteoChunksSplit25YearsAndMergeDeduplicatedRows() {
        val chunks = OpenMeteoService.splitDateRangeChunks("2001-01-01", "2025-12-31")
        assertEquals(6, chunks.size)
        assertEquals("2001-01-01", chunks.first().first)
        assertEquals("2025-12-31", chunks.last().second)

        val resp1 = HistoricalClimateResponse(
            latitude = 40.6782,
            longitude = 46.3606,
            elevation = null,
            daily = HistoricalDailyDto(
                time = listOf("2015-01-01", "2015-01-02"),
                tempMax = listOf(8.0, 9.0),
                tempMin = listOf(1.0, 2.0),
                tempMean = listOf(4.5, 5.5),
                precipitationSum = listOf(2.0, 0.0),
            ),
        )
        val resp2 = HistoricalClimateResponse(
            latitude = 40.6782,
            longitude = 46.3606,
            elevation = 412.0,
            daily = HistoricalDailyDto(
                time = listOf("2015-01-02", "2015-01-03"),
                tempMax = listOf(9.0, 11.0),
                tempMin = listOf(2.0, 3.0),
                tempMean = listOf(5.5, 7.0),
                precipitationSum = listOf(0.0, 4.5),
            ),
        )
        val merged = OpenMeteoService.mergeHistoricalResponses(listOf(resp1, resp2))
        assertEquals(412.0, merged.elevation ?: 0.0, 1e-6)
        assertEquals(listOf("2015-01-01", "2015-01-02", "2015-01-03"), merged.daily?.time)
        assertEquals(listOf(2.0, 0.0, 4.5), merged.daily?.precipitationSum)
    }

    @Test
    fun buildForecastDetectsWarmingDryingTrendsOver10YearsAndWmo22Years() {
        val summary10y = buildSyntheticDailySummary(startYear = 2016, years = 10)
        val refCal = Calendar.getInstance().apply { set(2026, Calendar.MARCH, 15) }
        val forecast10y = ClimateForecastEngine.buildForecast(summary10y, referenceCalendar = refCal)
        assertNotNull(forecast10y)
        forecast10y!!
        assertEquals(ClimateForecastConfidence.HIGH, forecast10y.confidence)
        assertEquals(10, forecast10y.completeYearsCount)
        assertTrue("Expected positive warming trend, was ${forecast10y.tempTrendPerDecadeC}", forecast10y.tempTrendPerDecadeC > 0.3)
        assertTrue("Expected drying precip trend, was ${forecast10y.precipTrendPerDecadeMm}", forecast10y.precipTrendPerDecadeMm < -20.0)
        assertTrue(ClimateAdvisoryFlag.WARMING_SHIFT in forecast10y.advisoryFlags)
        assertTrue(ClimateAdvisoryFlag.DRYING_TREND in forecast10y.advisoryFlags)
        assertEquals(12, forecast10y.next12Months.size)
        assertEquals(4, forecast10y.next12Months.first().calendarMonth) // April follows March
        assertEquals(3, forecast10y.next12Months.last().calendarMonth)

        val summary22y = buildSyntheticDailySummary(startYear = 2004, years = 22)
        val forecast22y = ClimateForecastEngine.buildForecast(summary22y, referenceCalendar = refCal)
        assertNotNull(forecast22y)
        assertEquals(ClimateForecastConfidence.WMO_NORMAL, forecast22y!!.confidence)
        assertEquals(22, forecast22y.completeYearsCount)
        assertTrue(forecast22y.projectedGddBase10C > 500.0)
        assertTrue(forecast22y.estimatedIrrigationNeedMm > 0.0)
        assertTrue(forecast22y.riskOutlook.springFrostRiskPct in 0..100)
        assertTrue(forecast22y.riskOutlook.summerHeatDroughtRiskPct > 0)
    }

    private fun buildSyntheticDailySummary(startYear: Int, years: Int) = run {
        val times = mutableListOf<String>()
        val tMax = mutableListOf<Double?>()
        val tMin = mutableListOf<Double?>()
        val tMean = mutableListOf<Double?>()
        val precip = mutableListOf<Double?>()
        val et0 = mutableListOf<Double?>()
        val windMax = mutableListOf<Double?>()
        val radiation = mutableListOf<Double?>()
        val humidity = mutableListOf<Double?>()

        val cal = Calendar.getInstance()
        cal.set(startYear, Calendar.JANUARY, 1, 12, 0, 0)

        for (yOffset in 0 until years) {
            val year = startYear + yOffset
            val daysInYear = if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 366 else 365
            for (doy in 0 until daysInYear) {
                val curYear = cal.get(Calendar.YEAR)
                val curMonth = cal.get(Calendar.MONTH) + 1
                val curDay = cal.get(Calendar.DAY_OF_MONTH)
                times.add(
                    "${curYear}-${curMonth.toString().padStart(2, '0')}-${curDay.toString().padStart(2, '0')}"
                )
                val seasonal = 13.0 - 12.5 * sin(2.0 * PI * ((doy + 80) % 365) / 365.0)
                val warmingShift = yOffset * 0.08 // +0.8°C per decade
                val mean = seasonal + warmingShift
                val maxT = mean + 6.5
                val minT = mean - 6.0
                val dailyRainBase = if (curMonth in 6..8) 0.35 else 1.55
                val dryingFactor = (1.0 - yOffset * 0.015).coerceAtLeast(0.45)
                val p = if (doy % 5 == 0) dailyRainBase * 4.5 * dryingFactor else 0.0
                val e = if (curMonth in 6..8) 6.2 else 2.0

                tMean.add(mean)
                tMax.add(maxT)
                tMin.add(minT)
                precip.add(p)
                et0.add(e)
                windMax.add(if (doy % 30 == 0) 38.0 else 12.0)
                radiation.add(if (curMonth in 6..8) 24.0 else 10.0)
                humidity.add(if (curMonth in 6..8) 42.0 else 74.0)

                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        ClimateHistoryUtils.summarizeResponse(
            HistoricalClimateResponse(
                latitude = 40.6782,
                longitude = 46.3606,
                elevation = 412.0,
                daily = HistoricalDailyDto(
                    time = times,
                    tempMax = tMax,
                    tempMin = tMin,
                    tempMean = tMean,
                    precipitationSum = precip,
                    et0Sum = et0,
                    windMax = windMax,
                    radiationSum = radiation,
                    humidityMean = humidity,
                ),
            )
        )
    }
}
