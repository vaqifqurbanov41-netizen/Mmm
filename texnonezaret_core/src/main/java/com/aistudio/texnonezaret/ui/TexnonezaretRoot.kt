package com.aistudio.texnonezaret.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.texnonezaret.domain.TntAppConfig
import com.aistudio.texnonezaret.ui.theme.TexnonezaretTheme

@Composable
fun TexnonezaretRoot(
    config: TntAppConfig = TntAppConfig(),
    viewModel: TexnonezaretViewModel = viewModel(
        key = "tnt_vm_${config.prefsName}",
        factory = TexnonezaretViewModel.factory(config),
    ),
) {
    val pinState by viewModel.pinState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val securityState by viewModel.securityState.collectAsStateWithLifecycle()
    val vaultState by viewModel.vaultState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    val enforceSecureScreen = if (config.allowScreenshotToggleInSettings) {
        !securityState.allowScreenshots
    } else {
        true
    }

    LaunchedEffect(context, config.allowScreenshotToggleInSettings, enforceSecureScreen) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        if (enforceSecureScreen) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE,
            )
        } else if (config.allowScreenshotToggleInSettings) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.checkIdleLockOnForeground()
                Lifecycle.Event.ON_STOP -> viewModel.onAppBackgrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    TexnonezaretTheme(
        themeMode = searchState.themeMode,
        useVipTheme = config.useVipTheme,
    ) {
        if (config.requireInterventionPassword && securityState.tamperAlertActive) {
            TamperLockScreen(
                reasons = securityState.integrityReport?.tamperReasons.orEmpty(),
                errorMessage = securityState.masterPasswordError,
                cooldownSecondsLeft = securityState.masterCooldownSecondsLeft,
                onUnlockWithPassword = { pw -> viewModel.clearTamperLockWithPassword(pw) },
            )
        } else if (pinState.isLocked) {
            PinLockScreen(
                state = pinState,
                masterErrorMessage = securityState.masterPasswordError,
                masterCooldownSecondsLeft = securityState.masterCooldownSecondsLeft,
                onDigitPress = viewModel::pressPinDigit,
                onBackspacePress = viewModel::pressPinBackspace,
                onClearPress = viewModel::pressPinClear,
                onBackToSetup = { viewModel.openPinScreen(PinFlowMode.SETUP) },
                onCancelChange = viewModel::cancelPinChange,
                onConfirmResetWithPassword = viewModel::resetPinWithInterventionPassword,
                brandBadge = config.brandBadge,
                requireInterventionPassword = config.requireInterventionPassword,
                onConfirmResetWithoutPassword = viewModel::resetPinWithoutInterventionPassword,
            )
        } else {
            MainSearchScreen(
                state = searchState,
                securityState = securityState,
                vaultState = vaultState,
                effects = viewModel.effects,
                onImportSpreadsheet = viewModel::importSpreadsheetUri,
                onClearData = viewModel::clearLoadedSpreadsheet,
                onRequestProtectedAction = viewModel::requestProtectedAction,
                onLockInterventionMode = viewModel::lockInterventionMode,
                onOpenSecurityCenter = viewModel::openSecurityCenter,
                onToggleColumnMapExpanded = viewModel::toggleColumnMapExpanded,
                onUpdateColumnMapping = viewModel::updateColumnMapping,
                onPlateQueryChange = viewModel::updatePlateQuery,
                onNameQueryChange = viewModel::updateNameQuery,
                onSelectStatusFilter = viewModel::selectStatusFilter,
                onCycleThemeMode = viewModel::cycleThemeMode,
                onLockApp = viewModel::lockNow,
                onBuildBackupJson = viewModel::buildBackupJson,
                onImportBackupUri = viewModel::importBackupUri,
                onSelectTab = viewModel::setActiveTab,
                onMarkExternalCapturePending = viewModel::markExternalCapturePending,
                onSaveCapturedPhoto = { file, plate ->
                    viewModel.processAndSaveCapturedPhoto(file, plate)
                },
                onOpenPhotoPreview = viewModel::openPhotoPreview,
                onClosePhotoPreview = viewModel::closePhotoPreview,
                onDeleteVaultPhoto = viewModel::deleteVaultPhoto,
                onLoadPhotoBytes = viewModel::loadDecryptedPhotoBytes,
                onImportPhotoUri = viewModel::importPhotoFromUri,
                onDownloadEncryptedJpg = viewModel::downloadEncryptedJpg,
                onCompleteSafEncryptedSave = viewModel::completeSafEncryptedSave,
                onPrepareShareJpgFile = viewModel::prepareShareJpgFile,
                onRefreshDraftImportGps = viewModel::refreshDraftImportGps,
                onConfirmGalleryImport = viewModel::confirmGalleryPhotoImport,
                onCancelGalleryImport = viewModel::cancelGalleryPhotoImport,
                onSubmitEncryptedImportPassword = viewModel::submitEncryptedJpgPassword,
                onCancelEncryptedImportPassword = viewModel::cancelEncryptedJpgPasswordPrompt,
                config = config,
                enforceSecureScreen = enforceSecureScreen,
                onImportMultipleSpreadsheets = viewModel::importMultipleSpreadsheets,
                onRemoveExcelFile = viewModel::removeExcelFile,
                onToggleFileHasHeaders = viewModel::toggleFileHasHeaders,
                onSetFileHeaderRowIndex = viewModel::setFileHeaderRowIndex,
                onToggleFileColumnSelection = viewModel::toggleFileColumnSelection,
                onClearFileColumnSelection = viewModel::clearFileColumnSelection,
                onSelectGlobalFileFilter = viewModel::selectGlobalFileFilter,
                onSelectGlobalHeaderFilter = viewModel::selectGlobalHeaderFilter,
                onToggleManagedFilesExpanded = viewModel::toggleManagedFilesExpanded,
                onUniversalQueryChange = viewModel::updateUniversalQuery,
                onOpenStampSettings = viewModel::openStampSettings,
            )

            if (config.requireInterventionPassword && securityState.showInterventionDialog) {
                InterventionPasswordDialog(
                    actionLabel = securityState.pendingActionLabel,
                    errorMessage = securityState.masterPasswordError,
                    cooldownSecondsLeft = securityState.masterCooldownSecondsLeft,
                    onSubmit = viewModel::submitInterventionPassword,
                    onDismiss = viewModel::dismissInterventionDialog,
                )
            }

            if (securityState.showSecurityCenterDialog) {
                if (config.requireInterventionPassword) {
                    SecurityCenterDialog(
                        report = securityState.integrityReport,
                        isInterventionUnlocked = securityState.isInterventionUnlocked,
                        immediateBgLock = securityState.immediateBgLock,
                        onToggleImmediateBgLock = viewModel::toggleImmediateBgLock,
                        onUnlockIntervention = {
                            viewModel.requestProtectedAction(PendingInterventionAction.OpenSecurityCenter)
                        },
                        onLockIntervention = viewModel::lockInterventionMode,
                        onDismiss = viewModel::dismissSecurityCenter,
                    )
                } else {
                    TntSettingsDialog(
                        report = securityState.integrityReport,
                        allowScreenshots = securityState.allowScreenshots,
                        onToggleAllowScreenshots = viewModel::toggleAllowScreenshots,
                        immediateBgLock = securityState.immediateBgLock,
                        onToggleImmediateBgLock = viewModel::toggleImmediateBgLock,
                        themeMode = searchState.themeMode,
                        onSelectThemeMode = viewModel::selectThemeMode,
                        onChangePin = { viewModel.openPinScreen(PinFlowMode.CHANGE_OLD) },
                        onLockApp = viewModel::lockNow,
                        onDismiss = viewModel::dismissSecurityCenter,
                        allowPhotoStampCustomization = config.allowPhotoStampCustomization,
                        stampConfig = vaultState.stampConfig,
                        onOpenStampSettings = viewModel::openStampSettings,
                    )
                }
            }

            if (config.allowPhotoStampCustomization && vaultState.showStampSettingsDialog) {
                PhotoStampSettingsDialog(
                    initialConfig = vaultState.stampConfig,
                    brandBadge = config.brandBadge,
                    onSave = viewModel::updatePhotoStampConfig,
                    onDismiss = viewModel::dismissStampSettings,
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
