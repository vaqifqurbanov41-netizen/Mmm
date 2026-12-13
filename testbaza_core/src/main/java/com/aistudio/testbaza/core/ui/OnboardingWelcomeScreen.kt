package com.aistudio.testbaza.core.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.testbaza.core.domain.TestBazaLanguage
import com.aistudio.testbaza.core.ui.theme.LocalTestBazaStrings
import com.aistudio.testbaza.core.ui.theme.LocalVipColors

@Composable
fun OnboardingWelcomeScreen(
    selectedLanguage: TestBazaLanguage,
    existingStorageUri: String?,
    onSelectLanguage: (TestBazaLanguage) -> Unit,
    onCompleteOnboarding: (Uri?) -> Unit,
) {
    val vip = LocalVipColors.current
    val s = LocalTestBazaStrings.current
    var pickedTreeUri by remember(existingStorageUri) {
        mutableStateOf(existingStorageUri?.let { runCatching { Uri.parse(it) }.getOrNull() })
    }

    val openTreeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            pickedTreeUri = uri
            onCompleteOnboarding(uri)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        vip.surfaceElevated,
                        vip.background,
                        vip.background,
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.weight(0.25f, fill = false))

            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(vip.goldSoft, vip.emeraldSoft))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = s.appTitle,
                    tint = vip.gold,
                    modifier = Modifier.size(38.dp),
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = vip.goldSoft,
                    border = BorderStroke(1.dp, vip.goldBorder),
                ) {
                    Text(
                        text = s.welcomeBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = vip.gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }

                Text(
                    text = s.welcomeTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = vip.textPrimary,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = s.welcomeSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = vip.textSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            // 1. Language picker card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = vip.surface,
                border = BorderStroke(1.dp, vip.borderStrong),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = s.welcomeLangLabel,
                            tint = vip.gold,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = s.welcomeLangLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = vip.gold,
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TestBazaLanguage.entries.forEach { lang ->
                            val selected = lang == selectedLanguage
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectLanguage(lang) }
                                    .testTag("onboarding_lang_${lang.code}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) vip.emeraldSoft else vip.surfaceElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.4.dp else 1.dp,
                                    color = if (selected) vip.emeraldBorder else vip.border,
                                ),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    LanguageFlagBadge(language = lang, width = 30.dp, height = 21.dp)
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) vip.emerald else vip.textPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = s.selectedBadge,
                                            tint = vip.emerald,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Storage access request card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = vip.surface,
                border = BorderStroke(1.dp, vip.emeraldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(vip.emeraldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = s.welcomeStorageTitle,
                                tint = vip.emerald,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = s.welcomeStorageTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = vip.emerald,
                        )
                    }

                    Text(
                        text = s.welcomeStorageBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = vip.textSecondary,
                    )

                    if (pickedTreeUri != null) {
                        Text(
                            text = s.welcomeStorageGranted,
                            style = MaterialTheme.typography.labelLarge,
                            color = vip.emerald,
                        )
                    }

                    Button(
                        onClick = {
                            if (pickedTreeUri != null) {
                                onCompleteOnboarding(pickedTreeUri)
                            } else {
                                openTreeLauncher.launch(null)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("onboarding_allow_storage_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = vip.emerald,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = s.welcomeAllowAndStartButton,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            TextButton(
                onClick = { onCompleteOnboarding(pickedTreeUri) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("onboarding_skip_storage_button"),
            ) {
                Text(
                    text = s.welcomeContinueDirectButton,
                    style = MaterialTheme.typography.labelLarge,
                    color = vip.textSecondary,
                )
            }

            Spacer(modifier = Modifier.weight(0.25f, fill = false))
        }
    }
}
