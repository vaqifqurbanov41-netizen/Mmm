package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ClimateAdvisoryFlag
import com.example.domain.ClimateForecastConfidence
import com.example.domain.ClimateForecastReport
import com.example.domain.ClimateMonthForecast
import com.example.domain.ClimateRiskTier
import com.example.i18n.LocalStrings
import com.example.ui.components.AqroCard
import com.example.ui.components.formatNumber
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LocalAqroColors
import com.example.ui.theme.WarningAmber
import kotlin.math.roundToInt

@Composable
fun ClimateForecastCard(
    report: ClimateForecastReport,
    isLoading: Boolean,
    onQuickLoadYears: (Int) -> Unit,
) {
    val strings = LocalStrings.current
    val extra = LocalAqroColors.current
    var showAll12Months by remember { mutableStateOf(false) }

    val (confidenceLabel, confidenceColor) = when (report.confidence) {
        ClimateForecastConfidence.LOW -> strings.climateForecastConfidenceLow to WarningAmber
        ClimateForecastConfidence.MODERATE -> strings.climateForecastConfidenceModerate to Color(0xFF0284C7)
        ClimateForecastConfidence.HIGH -> strings.climateForecastConfidenceHigh to EmeraldPrimary
        ClimateForecastConfidence.WMO_NORMAL -> strings.climateForecastConfidenceWmo to Color(0xFF0F766E)
    }

    AqroCard(
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        modifier = Modifier.testTag("climate_forecast_card"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoGraph,
                    contentDescription = strings.climateForecastTitle,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Column {
                    Text(
                        text = strings.climateForecastTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = String.format(
                            strings.climateForecastSubtitleFormat,
                            report.analyzedYearsSpan,
                            report.completeYearsCount,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = confidenceColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, confidenceColor.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = confidenceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = confidenceColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        if (report.analyzedYearsSpan < 9.5) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extra.pale,
                border = BorderStroke(1.dp, extra.line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = strings.climateForecastNeedLongerPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = { onQuickLoadYears(10) },
                            enabled = !isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("climate_forecast_quick_10y"),
                        ) {
                            Text(strings.climateForecastQuick10yBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onQuickLoadYears(20) },
                            enabled = !isLoading,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("climate_forecast_quick_20y"),
                        ) {
                            Text(strings.climateForecastQuick20yBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        ) {
            val tSign = if (report.tempTrendPerDecadeC >= 0) "+" else ""
            ForecastTile(
                label = strings.climateForecastTempTrendLabel,
                value = "$tSign${formatNumber(report.tempTrendPerDecadeC, 2)}°C${strings.climateForecastPerDecadeUnit}",
                sub = "${strings.climateForecastProjTempLabel}: ${formatNumber(report.projectedAnnualTempMeanC, 1)}°C",
                accent = if (report.tempTrendPerDecadeC >= 0.25) Color(0xFFEA580C) else MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            val pSign = if (report.precipTrendPerDecadeMm >= 0) "+" else ""
            ForecastTile(
                label = strings.climateForecastPrecipTrendLabel,
                value = "$pSign${report.precipTrendPerDecadeMm.roundToInt()} mm${strings.climateForecastPerDecadeUnit}",
                sub = "${strings.climateForecastProjPrecipLabel}: ${report.projectedAnnualPrecipMm.roundToInt()} mm",
                accent = if (report.precipTrendPerDecadeMm < -15.0) WarningAmber else Color(0xFF0284C7),
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        ) {
            val wbSign = if (report.waterBalanceTrendPerDecadeMm >= 0) "+" else ""
            ForecastTile(
                label = strings.climateForecastIrrigationNeedLabel,
                value = "${report.estimatedIrrigationNeedMm.roundToInt()} mm",
                sub = "${strings.climateForecastWaterTrendLabel}: $wbSign${report.waterBalanceTrendPerDecadeMm.roundToInt()} mm",
                accent = if (report.estimatedIrrigationNeedMm >= 350.0) DangerRed else Color(0xFF0D9488),
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
            ForecastTile(
                label = strings.climateForecastGddLabel,
                value = "${report.projectedGddBase10C.roundToInt()} °Cd",
                sub = "${strings.climateForecastFrostFreeDaysLabel}: ${report.projectedFrostFreeDays} ${strings.dayShortUnit}",
                accent = EmeraldPrimary,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = strings.climateForecastSeasonalRiskTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            RiskBarRow(strings.climateForecastRiskSpringFrost, report.riskOutlook.springFrostRiskPct, Color(0xFF2563EB))
            RiskBarRow(strings.climateForecastRiskSummerHeat, report.riskOutlook.summerHeatDroughtRiskPct, DangerRed)
            RiskBarRow(strings.climateForecastRiskAutumnRain, report.riskOutlook.autumnHeavyRainRiskPct, Color(0xFF0284C7))
            RiskBarRow(strings.climateForecastRiskWinterFreeze, report.riskOutlook.winterSevereFreezeRiskPct, Color(0xFF4F46E5))
            RiskBarRow(strings.climateForecastRiskWind, report.riskOutlook.annualSevereWindYearsPct, WarningAmber)
        }

        if (report.next12Months.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.climateForecastNext12MonthsTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            ForecastNext12MonthsChart(
                months = report.next12Months,
                monthNames = strings.climateMonthShortNames,
                mutedColor = extra.muted,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val displayedMonths = if (showAll12Months) report.next12Months else report.next12Months.take(6)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                displayedMonths.forEach { m ->
                    ForecastMonthRow(m, strings.climateMonthShortNames)
                }
            }
            if (report.next12Months.size > 6) {
                TextButton(
                    onClick = { showAll12Months = !showAll12Months },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("climate_forecast_toggle_months"),
                ) {
                    Text(
                        text = if (showAll12Months) strings.climateForecastShowFirst6Btn else strings.climateForecastShowAll12Btn,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        val advisories = report.advisoryFlags.map { flag ->
            when (flag) {
                ClimateAdvisoryFlag.WARMING_SHIFT -> strings.climateAdvWarming
                ClimateAdvisoryFlag.DRYING_TREND -> strings.climateAdvDrying
                ClimateAdvisoryFlag.HIGH_IRRIGATION_DEFICIT -> strings.climateAdvIrrigation
                ClimateAdvisoryFlag.LATE_SPRING_FROST -> strings.climateAdvSpringFrost
                ClimateAdvisoryFlag.SUMMER_HEAT_STRESS -> strings.climateAdvSummerHeat
                ClimateAdvisoryFlag.AUTUMN_HEAVY_RAIN -> strings.climateAdvAutumnRain
                ClimateAdvisoryFlag.SEVERE_WIND_RISK -> strings.climateAdvWind
                ClimateAdvisoryFlag.SURPLUS_MOISTURE -> strings.climateAdvSurplus
            }
        }
        if (advisories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extra.pale,
                border = BorderStroke(1.dp, extra.line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TipsAndUpdates,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = strings.climateForecastAdvisoriesTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    advisories.forEach { tip ->
                        Text("• $tip", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val extra = LocalAqroColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = extra.pale,
        border = BorderStroke(1.dp, extra.line),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = extra.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = extra.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun RiskBarRow(label: String, pct: Int, color: Color) {
    val extra = LocalAqroColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
            Text("$pct%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(extra.pale),
        ) {
            if (pct > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((pct / 100f).coerceIn(0.03f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(color),
                )
            }
        }
    }
}

@Composable
private fun ForecastNext12MonthsChart(
    months: List<ClimateMonthForecast>,
    monthNames: List<String>,
    mutedColor: Color,
) {
    val strings = LocalStrings.current
    val maxPrecip = (months.maxOfOrNull { it.projectedPrecipMm } ?: 1.0).coerceAtLeast(10.0)
    val minT = (months.minOfOrNull { it.projectedTempMeanC } ?: 0.0) - 2.0
    val maxT = (months.maxOfOrNull { it.projectedTempMeanC } ?: 25.0) + 2.0
    val rangeT = (maxT - minT).coerceAtLeast(1.0)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF0284C7)))
                Text(strings.climateLegendPrecip, style = MaterialTheme.typography.labelSmall, color = mutedColor)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFEA580C)))
                Text("${strings.climateLegendAvg} °C", style = MaterialTheme.typography.labelSmall, color = mutedColor)
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(mutedColor.copy(alpha = 0.06f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            val w = size.width
            val h = size.height
            val slotW = w / months.size.coerceAtLeast(1)
            val barW = (slotW * 0.58f).coerceIn(6f, 22f)
            months.forEachIndexed { idx, m ->
                val bh = ((m.projectedPrecipMm / maxPrecip) * h).toFloat().coerceIn(0f, h)
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = Color(0xFF0284C7).copy(alpha = 0.5f),
                    topLeft = Offset(x, h - bh),
                    size = Size(barW, bh),
                    cornerRadius = CornerRadius(3f, 3f),
                )
            }
            if (months.size >= 2) {
                val path = Path()
                months.forEachIndexed { idx, m ->
                    val x = idx * slotW + slotW / 2f
                    val y = (h - ((m.projectedTempMeanC - minT) / rangeT) * h).toFloat().coerceIn(0f, h)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = Color(0xFFEA580C),
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            val first = months.first()
            val mid = months[months.size / 2]
            val last = months.last()
            Text("${monthNames.getOrElse(first.calendarMonth - 1) { first.calendarMonth.toString() }} ${first.year}", style = MaterialTheme.typography.labelSmall, color = mutedColor)
            Text("${monthNames.getOrElse(mid.calendarMonth - 1) { mid.calendarMonth.toString() }} ${mid.year}", style = MaterialTheme.typography.labelSmall, color = mutedColor)
            Text("${monthNames.getOrElse(last.calendarMonth - 1) { last.calendarMonth.toString() }} ${last.year}", style = MaterialTheme.typography.labelSmall, color = mutedColor)
        }
    }
}

@Composable
private fun ForecastMonthRow(
    month: ClimateMonthForecast,
    monthNames: List<String>,
) {
    val strings = LocalStrings.current
    val extra = LocalAqroColors.current
    val monthLabel = monthNames.getOrElse(month.calendarMonth - 1) { month.calendarMonth.toString() }
    val (tierLabel, tierColor) = when (month.riskTier) {
        ClimateRiskTier.LOW -> strings.climateRiskLow to EmeraldPrimary
        ClimateRiskTier.MODERATE -> strings.climateRiskModerate to WarningAmber
        ClimateRiskTier.HIGH -> strings.climateRiskHigh to DangerRed
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = extra.pale,
        border = BorderStroke(1.dp, extra.line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "$monthLabel ${month.year}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${formatNumber(month.projectedTempMeanC, 1)}°C (${formatNumber(month.projectedTempMinC, 0)}°..${formatNumber(month.projectedTempMaxC, 0)}°)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = tierColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = tierLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = tierColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${month.projectedPrecipMm.roundToInt()} mm (${month.precipRangeLowMm.roundToInt()}–${month.precipRangeHighMm.roundToInt()}) • ET0: ${month.projectedEt0Mm.roundToInt()} mm • ${month.projectedRainyDays.roundToInt()} ${strings.dayShortUnit}",
                style = MaterialTheme.typography.labelSmall,
                color = extra.muted,
            )
            val riskHints = buildList {
                if (month.frostProbabilityPct >= 15) add("${strings.climateExtremeFrostLabel}: ${month.frostProbabilityPct}%")
                if (month.heatProbabilityPct >= 15) add("${strings.climateExtremeHeatLabel}: ${month.heatProbabilityPct}%")
                if (month.heavyRainProbabilityPct >= 15) add("${strings.climateExtremeRainLabel}: ${month.heavyRainProbabilityPct}%")
            }
            if (riskHints.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = tierColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = riskHints.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = tierColor,
                    )
                }
            }
        }
    }
}
