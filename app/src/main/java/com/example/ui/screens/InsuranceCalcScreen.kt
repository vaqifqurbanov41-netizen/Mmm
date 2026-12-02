package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AqroSigortaBranch
import com.example.data.model.AqroSigortaCatalog
import com.example.data.model.CultivationType
import com.example.data.model.InsuranceCalculationInput
import com.example.data.model.InsuranceCropTermsDef
import com.example.data.model.InsuranceRegionRateDef
import com.example.i18n.AppLanguage
import com.example.i18n.LocalStrings
import com.example.ui.components.AqroCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.formatNumber
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.LocalAqroColors
import kotlin.math.roundToInt

@Composable
fun InsuranceCalcScreen(
    language: AppLanguage,
    onBack: () -> Unit,
) {
    val strings = LocalStrings.current
    val extra = LocalAqroColors.current
    val context = LocalContext.current

    var selectedRegionId by remember { mutableStateOf("sheki_zaqatala") }
    var selectedCropId by remember { mutableStateOf("barley") }
    var cultivationType by remember { mutableStateOf(CultivationType.IRRIGATED) }
    var areaIsSot by remember { mutableStateOf(false) }

    var areaText by remember { mutableStateOf("10") }
    var yieldText by remember { mutableStateOf("25") }
    var priceText by remember { mutableStateOf("30") }

    var includeDiseasesAndPests by remember { mutableStateOf(false) }
    var includeStemLoss by remember { mutableStateOf(false) }

    var discountsExpanded by remember { mutableStateOf(false) }
    var isYoungFarmer by remember { mutableStateOf(false) }
    var hasHailProtection by remember { mutableStateOf(false) }
    var claimFreeYears by remember { mutableIntStateOf(0) }
    var applyStateSubsidy by remember { mutableStateOf(true) }

    var simulatorExpanded by remember { mutableStateOf(true) }
    var simulatedDamageSlider by remember { mutableFloatStateOf(40f) }
    var simulateDiseaseClaim by remember { mutableStateOf(false) }

    var showRegionPicker by remember { mutableStateOf(false) }
    var showCropPicker by remember { mutableStateOf(false) }
    var showBranchesDialog by remember { mutableStateOf(false) }

    val selectedRegion = remember(selectedRegionId) { AqroSigortaCatalog.regionById(selectedRegionId) }
    val selectedCrop = remember(selectedCropId) { AqroSigortaCatalog.cropById(selectedCropId) }

    val areaParsed = areaText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val yieldParsed = yieldText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val priceParsed = priceText.replace(",", ".").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val result = remember(
        selectedRegionId,
        selectedCropId,
        cultivationType,
        areaParsed,
        areaIsSot,
        yieldParsed,
        priceParsed,
        includeDiseasesAndPests,
        includeStemLoss,
        isYoungFarmer,
        hasHailProtection,
        claimFreeYears,
        applyStateSubsidy,
        simulatedDamageSlider,
        simulateDiseaseClaim,
    ) {
        AqroSigortaCatalog.calculate(
            InsuranceCalculationInput(
                regionId = selectedRegionId,
                cropId = selectedCropId,
                cultivationType = cultivationType,
                areaValue = areaParsed,
                areaIsSot = areaIsSot,
                expectedYieldSentnerHa = yieldParsed,
                marketPriceAznSentner = priceParsed,
                includeDiseasesAndPests = includeDiseasesAndPests,
                includeStemLoss = includeStemLoss && selectedCrop.supportsStemLoss,
                isYoungFarmer = isYoungFarmer,
                hasHailProtection = hasHailProtection,
                claimFreeYears = claimFreeYears,
                applyStateSubsidy = applyStateSubsidy,
                simulatedDamagePct = simulatedDamageSlider.roundToInt(),
                simulateDiseaseClaim = simulateDiseaseClaim && includeDiseasesAndPests,
            )
        )
    }

    fun selectCrop(crop: InsuranceCropTermsDef) {
        selectedCropId = crop.id
        cultivationType = CultivationType.IRRIGATED
        yieldText = formatCleanDecimal(crop.defaultYieldFor(CultivationType.IRRIGATED))
        priceText = formatCleanDecimal(crop.defaultPriceAznSentner)
        if (!crop.supportsStemLoss) includeStemLoss = false
    }

    fun applyPdfBarleySample() {
        selectedRegionId = "sheki_zaqatala"
        selectedCropId = "barley"
        cultivationType = CultivationType.IRRIGATED
        areaIsSot = false
        areaText = "10"
        yieldText = "25"
        priceText = "30"
        includeDiseasesAndPests = false
        includeStemLoss = false
        isYoungFarmer = false
        hasHailProtection = false
        claimFreeYears = 0
        applyStateSubsidy = true
        simulatedDamageSlider = 40f
        simulateDiseaseClaim = false
    }

    fun shareEstimate() {
        val text = buildString {
            appendLine("${strings.appName} — ${strings.insuranceTitle}")
            appendLine("${strings.insuranceRegionLabel}: ${result.region.name.get(language)}")
            appendLine("${strings.insuranceCropLabel}: ${result.crop.name.get(language)}")
            appendLine("${strings.insuranceAreaLabel}: ${formatNumber(result.areaHa, 2)} ha")
            appendLine("${strings.insuranceYieldLabel}: ${formatNumber(result.effectiveYieldSentnerHa, 1)}")
            appendLine("${strings.insurancePriceLabel}: ${formatNumber(result.effectivePriceAznSentner, 1)} AZN")
            appendLine("${strings.insuranceTotalSumLabel}: ${formatNumber(result.insuredSumAzn, 2)} AZN")
            appendLine("${strings.insuranceTariffBreakdownLabel}: ${formatNumber(result.totalTariffPct, 2)}%")
            appendLine("${strings.insuranceGrossPremiumLabel}: ${formatNumber(result.grossPremiumAfterDiscountsAzn, 2)} AZN")
            if (result.appliedDiscountPct > 0) {
                appendLine("${strings.insuranceDiscountAppliedLabel}: -${result.appliedDiscountPct}% (-${formatNumber(result.discountAmountAzn, 2)} AZN)")
            }
            appendLine("${strings.insuranceStateSupportLabel}: -${formatNumber(result.stateSubsidyAzn, 2)} AZN")
            append("${strings.insuranceFarmerPaysLabel}: ${formatNumber(result.farmerPaysAzn, 2)} AZN")
        }
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, strings.insuranceTitle)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(intent, strings.insuranceTitle))
        }
    }

    if (showRegionPicker) {
        InsuranceRegionPickerDialog(
            language = language,
            selectedRegionId = selectedRegionId,
            selectedCrop = selectedCrop,
            onSelect = { region ->
                selectedRegionId = region.id
                showRegionPicker = false
            },
            onDismiss = { showRegionPicker = false },
        )
    }

    if (showCropPicker) {
        InsuranceCropPickerDialog(
            language = language,
            selectedCropId = selectedCropId,
            onSelect = { crop ->
                selectCrop(crop)
                showCropPicker = false
            },
            onDismiss = { showCropPicker = false },
        )
    }

    if (showBranchesDialog) {
        InsuranceBranchesDirectoryDialog(
            title = strings.insuranceBranchesCardTitle,
            searchHint = strings.stationsSearchHint,
            callLabel = strings.stationsCallBtn,
            closeLabel = strings.back,
            onCallBranch = { dialUri -> openExternalUrl(context, dialUri) },
            onOpenPortal = { openExternalUrl(context, "https://asf.gov.az/") },
            onDismiss = { showBranchesDialog = false },
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("insurance_calc_screen"),
    ) {
        item {
            ScreenTopBar(title = strings.insuranceTitle, onBack = onBack)
        }

        // Intro & Branches directory quick access
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                            Text(
                                text = strings.insuranceSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extra.line),
                            ) {
                                Text(
                                    text = if (selectedCrop.isExactOfficialTable) strings.insuranceExactTableBadge else strings.insuranceGuideTableBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extra.line),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { applyPdfBarleySample() }
                                    .testTag("insurance_pdf_preset_btn"),
                            ) {
                                Text(
                                    text = strings.insurancePdfPresetBtn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0369A1),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, extra.line),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showBranchesDialog = true }
                        .testTag("insurance_branches_card"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0369A1).copy(alpha = 0.14f)),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Business,
                                contentDescription = strings.insuranceBranchesCardTitle,
                                tint = Color(0xFF0369A1),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.insuranceBranchesCardTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = strings.insuranceBranchesCardSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = extra.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = strings.open,
                            tint = extra.muted,
                        )
                    }
                }
            }
        }

        // Section 1: Region & Crop compact searchable selectors
        item {
            AqroCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SelectorRowCard(
                        icon = Icons.Filled.LocationOn,
                        iconTint = Color(0xFF0369A1),
                        label = strings.insuranceRegionLabel,
                        value = selectedRegion.name.get(language),
                        badge = "${formatNumber(result.baseTariffPct, 2)}%",
                        onClick = { showRegionPicker = true },
                        modifier = Modifier.testTag("insurance_region_selector"),
                    )

                    SelectorRowCard(
                        icon = Icons.Filled.Agriculture,
                        iconTint = MaterialTheme.colorScheme.primary,
                        label = strings.insuranceCropLabel,
                        value = selectedCrop.name.get(language),
                        badge = "${formatCleanDecimal(result.minAllowedYieldSentnerHa)}–${formatCleanDecimal(result.maxAllowedYieldSentnerHa)} s/ha",
                        onClick = { showCropPicker = true },
                        modifier = Modifier.testTag("insurance_crop_selector"),
                    )

                    if (selectedCrop.supportsCultivationMode) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = cultivationType == CultivationType.IRRIGATED,
                                onClick = {
                                    cultivationType = CultivationType.IRRIGATED
                                    if (yieldParsed < selectedCrop.minYieldIrrigated) {
                                        yieldText = formatCleanDecimal(selectedCrop.defaultYieldIrrigated)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("insurance_mode_irrigated"),
                            ) {
                                Text(strings.insuranceCultivationIrrigated, maxLines = 1)
                            }
                            SegmentedButton(
                                selected = cultivationType == CultivationType.RAINFED,
                                onClick = {
                                    cultivationType = CultivationType.RAINFED
                                    val minRain = selectedCrop.minYieldRainfed ?: selectedCrop.minYieldIrrigated
                                    if (yieldParsed < minRain) {
                                        yieldText = formatCleanDecimal(selectedCrop.defaultYieldFor(CultivationType.RAINFED))
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("insurance_mode_rainfed"),
                            ) {
                                Text(strings.insuranceCultivationRainfed, maxLines = 1)
                            }
                        }
                    }

                    Text(
                        text = selectedCrop.notes.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.muted,
                    )
                }
            }
        }

        // Section 2: Area (Hektar / Sot), Yield (Sentner/ha), Price (AZN/Sentner)
        item {
            AqroCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = areaText,
                            onValueChange = { areaText = it },
                            label = {
                                val unitTxt = if (areaIsSot) strings.insuranceAreaUnitSot else strings.insuranceAreaUnitHa
                                Text("${strings.insuranceAreaLabel} ($unitTxt)")
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("insurance_area_input"),
                        )
                        SingleChoiceSegmentedButtonRow {
                            SegmentedButton(
                                selected = !areaIsSot,
                                onClick = {
                                    if (areaIsSot) {
                                        areaIsSot = false
                                        if (areaParsed > 0) areaText = formatCleanDecimal(areaParsed / 100.0)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("insurance_unit_ha"),
                            ) {
                                Text("ha", maxLines = 1)
                            }
                            SegmentedButton(
                                selected = areaIsSot,
                                onClick = {
                                    if (!areaIsSot) {
                                        areaIsSot = true
                                        if (areaParsed > 0) areaText = formatCleanDecimal(areaParsed * 100.0)
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("insurance_unit_sot"),
                            ) {
                                Text("sot", maxLines = 1)
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = yieldText,
                                onValueChange = { yieldText = it },
                                label = {
                                    Text(
                                        text = strings.insuranceYieldLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                isError = result.isYieldClamped,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("insurance_yield_input"),
                            )
                            Text(
                                text = String.format(
                                    language.locale,
                                    strings.insuranceRangeHintFormat,
                                    formatCleanDecimal(result.minAllowedYieldSentnerHa),
                                    formatCleanDecimal(result.maxAllowedYieldSentnerHa),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (result.isYieldClamped) MaterialTheme.colorScheme.error else extra.muted,
                                modifier = Modifier.padding(top = 3.dp, start = 4.dp),
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { priceText = it },
                                label = {
                                    Text(
                                        text = strings.insurancePriceLabel,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                isError = result.isPriceClamped,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("insurance_price_input"),
                            )
                            Text(
                                text = String.format(
                                    language.locale,
                                    strings.insuranceRangeHintFormat,
                                    formatCleanDecimal(result.minAllowedPriceAznSentner),
                                    formatCleanDecimal(result.maxAllowedPriceAznSentner),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (result.isPriceClamped) MaterialTheme.colorScheme.error else extra.muted,
                                modifier = Modifier.padding(top = 3.dp, start = 4.dp),
                            )
                        }
                    }

                    if (result.isYieldClamped || result.isPriceClamped) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (result.isYieldClamped) {
                                        String.format(
                                            language.locale,
                                            strings.insuranceClampedWarningFormat,
                                            formatCleanDecimal(result.minAllowedYieldSentnerHa),
                                            formatCleanDecimal(result.maxAllowedYieldSentnerHa),
                                        )
                                    } else {
                                        String.format(
                                            language.locale,
                                            strings.insuranceClampedWarningFormat,
                                            formatCleanDecimal(result.minAllowedPriceAznSentner),
                                            formatCleanDecimal(result.maxAllowedPriceAznSentner),
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF78350F),
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        if (result.isYieldClamped) yieldText = formatCleanDecimal(result.effectiveYieldSentnerHa)
                                        if (result.isPriceClamped) priceText = formatCleanDecimal(result.effectivePriceAznSentner)
                                    },
                                ) {
                                    Text(strings.insuranceClampFixBtn, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Coverage Packages & Discounts
        item {
            AqroCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = strings.insurancePackageLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    // Mandatory Base Package
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extra.pale,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.insurancePkgBaseLockedTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = strings.insurancePkgBaseLockedSub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.muted,
                                )
                            }
                            Text(
                                text = "${formatNumber(result.baseTariffPct, 2)}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    // Add-on 1: Plant Diseases & Pests
                    val diseaseRate = AqroSigortaCatalog.diseaseTariffPctFor(selectedRegion)
                    CoverageToggleRow(
                        title = strings.insurancePkgDiseaseTitle,
                        subtitle = strings.insurancePkgDiseaseSub,
                        rateLabel = "+${formatNumber(diseaseRate, 2)}%",
                        checked = includeDiseasesAndPests,
                        onCheckedChange = { includeDiseasesAndPests = it },
                        switchTag = "insurance_pkg_disease_switch",
                    )

                    // Add-on 2: Stem loss (Barley / Wheat)
                    if (selectedCrop.supportsStemLoss) {
                        val stemRate = AqroSigortaCatalog.stemLossTariffPctFor(selectedRegion, selectedCrop)
                        CoverageToggleRow(
                            title = strings.insurancePkgStemTitle,
                            subtitle = strings.insurancePkgStemSub,
                            rateLabel = "+${formatNumber(stemRate, 2)}%",
                            checked = includeStemLoss,
                            onCheckedChange = { includeStemLoss = it },
                            switchTag = "insurance_pkg_stem_switch",
                        )
                    }

                    HorizontalDivider(color = extra.line)

                    // Collapsible ASF Discounts Section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { discountsExpanded = !discountsExpanded }
                            .minimumInteractiveComponentSize()
                            .padding(vertical = 4.dp)
                            .testTag("insurance_discounts_header"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalOffer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Column {
                                Text(
                                    text = strings.insuranceDiscountsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${strings.insuranceDiscountsCapNote} • -${result.appliedDiscountPct}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.muted,
                                )
                            }
                        }
                        Icon(
                            imageVector = if (discountsExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = extra.muted,
                        )
                    }

                    AnimatedVisibility(visible = discountsExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${strings.insuranceYoungFarmerLabel} (-5%)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = isYoungFarmer,
                                    onCheckedChange = { isYoungFarmer = it },
                                    modifier = Modifier.testTag("insurance_young_farmer_switch"),
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${strings.insuranceHailNetLabel} (-5%)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Switch(
                                    checked = hasHailProtection,
                                    onCheckedChange = { hasHailProtection = it },
                                    modifier = Modifier.testTag("insurance_hail_net_switch"),
                                )
                            }

                            Text(
                                text = strings.insuranceClaimFreeYearsLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val options = listOf(
                                    0 to strings.insuranceClaimFreeOption0,
                                    1 to strings.insuranceClaimFreeOption1,
                                    2 to strings.insuranceClaimFreeOption2,
                                    3 to strings.insuranceClaimFreeOption3Plus,
                                )
                                options.forEachIndexed { idx, (yrs, label) ->
                                    SegmentedButton(
                                        selected = claimFreeYears == yrs,
                                        onClick = { claimFreeYears = yrs },
                                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = extra.line)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.insuranceSubsidyToggle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = applyStateSubsidy,
                            onCheckedChange = { applyStateSubsidy = it },
                            modifier = Modifier.testTag("insurance_subsidy_switch"),
                        )
                    }
                }
            }
        }

        // Section 4: Hero Result Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("insurance_result_card"),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    )
                                )
                            )
                            .padding(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.insuranceFarmerPaysLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            )
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "${formatNumber(result.farmerPaysAzn, 2)} AZN",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.testTag("insurance_farmer_pays_value"),
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
                                ) {
                                    Text(
                                        text = String.format(language.locale, strings.insurancePerHaFormat, result.perHectareCostAzn),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        InsuranceStatRow(
                            label = strings.insuranceTotalSumLabel,
                            value = "${formatNumber(result.insuredSumAzn, 2)} AZN",
                        )
                        InsuranceStatRow(
                            label = strings.insuranceTariffBreakdownLabel,
                            value = "${formatNumber(result.totalTariffPct, 2)}%",
                        )
                        InsuranceStatRow(
                            label = strings.insuranceGrossPremiumLabel,
                            value = "${formatNumber(result.grossPremiumBeforeDiscountsAzn, 2)} AZN",
                        )
                        if (result.appliedDiscountPct > 0) {
                            InsuranceStatRow(
                                label = "${strings.insuranceDiscountAppliedLabel} (-${result.appliedDiscountPct}%)",
                                value = "-${formatNumber(result.discountAmountAzn, 2)} AZN",
                                valueColor = Color(0xFF0369A1),
                            )
                        }
                        InsuranceStatRow(
                            label = strings.insuranceStateSupportLabel,
                            value = "-${formatNumber(result.stateSubsidyAzn, 2)} AZN",
                            valueColor = MaterialTheme.colorScheme.primary,
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extra.pale,
                            border = BorderStroke(1.dp, extra.line),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = String.format(
                                    language.locale,
                                    strings.insuranceFirstInstallmentNoteFormat,
                                    result.firstInstallmentMinAzn,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = extra.muted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                        ) {
                            OutlinedButton(
                                onClick = ::shareEstimate,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 48.dp)
                                    .testTag("insurance_share_btn"),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.shareShort,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = { openExternalUrl(context, "https://asf.gov.az/") },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 48.dp)
                                    .testTag("insurance_official_btn"),
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "asf.gov.az",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Loss & Indemnity Simulator (ASF Section 19 & Practical Example)
        item {
            AqroCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { simulatorExpanded = !simulatorExpanded }
                            .minimumInteractiveComponentSize()
                            .testTag("insurance_simulator_header"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Calculate,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = strings.insuranceClaimSimTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Icon(
                            imageVector = if (simulatorExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null,
                            tint = extra.muted,
                        )
                    }

                    AnimatedVisibility(visible = simulatorExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (includeDiseasesAndPests) {
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                    SegmentedButton(
                                        selected = !simulateDiseaseClaim,
                                        onClick = { simulateDiseaseClaim = false },
                                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                    ) {
                                        Text(
                                            text = strings.insuranceClaimRiskBase,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    SegmentedButton(
                                        selected = simulateDiseaseClaim,
                                        onClick = { simulateDiseaseClaim = true },
                                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                    ) {
                                        Text(
                                            text = strings.insuranceClaimRiskDisease,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = strings.insuranceClaimDamageLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "${result.simulatedDamagePct}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }

                            Slider(
                                value = simulatedDamageSlider,
                                onValueChange = { simulatedDamageSlider = it },
                                valueRange = 0f..100f,
                                steps = 19,
                                modifier = Modifier.testTag("insurance_damage_slider"),
                            )

                            InsuranceStatRow(
                                label = strings.insuranceClaimGrossLossLabel,
                                value = "${formatNumber(result.simulatedGrossLossAzn, 2)} AZN",
                            )
                            InsuranceStatRow(
                                label = "${strings.insuranceClaimDeductibleLabel} (${result.simulatedDeductiblePct}%)",
                                value = "-${formatNumber(result.simulatedDeductibleAzn, 2)} AZN",
                                valueColor = MaterialTheme.colorScheme.error,
                            )
                            HorizontalDivider(color = extra.line)
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = strings.insuranceClaimEstimatedPayoutLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                )
                                Text(
                                    text = "${formatNumber(result.simulatedPayoutAzn, 2)} AZN",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    badge: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extra = LocalAqroColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = extra.pale,
        border = BorderStroke(1.dp, extra.line),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.14f)),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.muted,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.line),
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = extra.muted,
            )
        }
    }
}

@Composable
private fun CoverageToggleRow(
    title: String,
    subtitle: String,
    rateLabel: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String,
) {
    val extra = LocalAqroColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (checked) extra.pale else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else extra.line),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    ) {
                        Text(
                            text = rateLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.muted,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(switchTag),
            )
        }
    }
}

@Composable
private fun InsuranceRegionPickerDialog(
    language: AppLanguage,
    selectedRegionId: String,
    selectedCrop: InsuranceCropTermsDef,
    onSelect: (InsuranceRegionRateDef) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    val extra = LocalAqroColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) { AqroSigortaCatalog.filterRegions(query) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 580.dp)
                .testTag("insurance_region_picker_dialog"),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = strings.insuranceRegionPickerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.insuranceRegionSearchHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("insurance_region_search"),
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    items(filtered, key = { it.id }) { region ->
                        val isSelected = region.id == selectedRegionId
                        val rate = AqroSigortaCatalog.baseTariffPctFor(region, selectedCrop)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else extra.line,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(region) }
                                .testTag("insurance_region_${region.id}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = region.name.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                )
                                Text(
                                    text = "${formatNumber(rate, 2)}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsuranceCropPickerDialog(
    language: AppLanguage,
    selectedCropId: String,
    onSelect: (InsuranceCropTermsDef) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalStrings.current
    val extra = LocalAqroColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, language) { AqroSigortaCatalog.filterCrops(query, language) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 580.dp)
                .testTag("insurance_crop_picker_dialog"),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = strings.insuranceCropPickerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.insuranceCropSearchHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("insurance_crop_search"),
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    items(filtered, key = { it.id }) { crop ->
                        val isSelected = crop.id == selectedCropId
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else extra.line,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(crop) }
                                .testTag("insurance_crop_${crop.id}"),
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = crop.name.get(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${formatCleanDecimal(crop.minYieldIrrigated)}–${formatCleanDecimal(crop.maxYieldSentnerHa)} s/ha • ${formatCleanDecimal(crop.minPriceAznSentner)}–${formatCleanDecimal(crop.maxPriceAznSentner)} AZN/s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.muted,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatCleanDecimal(value: Double): String {
    val roundedInt = value.roundToInt()
    return if (kotlin.math.abs(value - roundedInt) < 0.001) {
        roundedInt.toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", value)
    }
}

@Composable
private fun InsuranceStatRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val extra = LocalAqroColors.current
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = extra.muted,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            softWrap = false,
            maxLines = 1,
        )
    }
}

@Composable
private fun InsuranceBranchesDirectoryDialog(
    title: String,
    searchHint: String,
    callLabel: String,
    closeLabel: String,
    onCallBranch: (String) -> Unit,
    onOpenPortal: () -> Unit,
    onDismiss: () -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredBranches = remember(searchQuery) {
        AqroSigortaCatalog.filterBranches(searchQuery)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 600.dp)
                .testTag("insurance_branches_dialog"),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp),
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
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = Color(0xFF0369A1),
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = closeLabel,
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(searchHint) },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("insurance_branches_search"),
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth(),
                ) {
                    items(filteredBranches, key = { it.id }) { branch ->
                        InsuranceBranchItemCard(
                            branch = branch,
                            callLabel = callLabel,
                            onCall = { onCallBranch(branch.dialUri) },
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(onClick = onOpenPortal) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("asf.gov.az", fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = onDismiss) {
                        Text(closeLabel, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsuranceBranchItemCard(
    branch: AqroSigortaBranch,
    callLabel: String,
    onCall: () -> Unit,
) {
    val extra = LocalAqroColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extra.line),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aqrosigorta_card_${branch.id}"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Text(
                text = branch.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = branch.address,
                style = MaterialTheme.typography.bodySmall,
                color = extra.muted,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = extra.pale,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onCall)
                    .minimumInteractiveComponentSize()
                    .testTag("aqrosigorta_call_${branch.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = callLabel,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = branch.phone,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
