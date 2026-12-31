package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.net.toUri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarRate
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import com.example.AppConfig
import com.example.core.GitHubReleaseInfo
import com.example.core.GitHubUpdateChecker
import com.example.core.ReleaseCheckResult
import com.example.data.content.IslamicContent
import com.example.data.content.OfflineCity
import com.example.data.preferences.DynamicSettingsItem
import com.example.data.preferences.LiveContentState
import com.example.data.preferences.RemoteThemeConfig
import com.example.data.preferences.UpdatePreferencesState
import com.example.data.preferences.UpdateSyncStatus
import com.example.data.preferences.UserPreferences
import com.example.ui.components.CityPickerDialog
import com.example.ui.theme.SourceCodeProFamily
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Settings Screen strictly using uniform Outlined Material Icons (zero emojis) across grouped sections.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    liveContent: LiveContentState,
    updatePrefs: UpdatePreferencesState,
    updateSyncStatus: UpdateSyncStatus,
    savedTasbeehCount: Int,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetFontScale: (Int) -> Unit,
    onToggleUrdu: () -> Unit,
    onToggleEnglish: () -> Unit,
    onSetQuranContinuousPlay: (Boolean) -> Unit,
    onSetQuranAutoScroll: (Boolean) -> Unit,
    onSetTasbeehTarget: (Int) -> Unit,
    onSetTasbeehUnlimited: (Boolean) -> Unit,
    onClearTasbeehHistory: () -> Unit,
    onSetPrayerNotifications: (Boolean) -> Unit,
    onSetTasbeehHaptic: (Boolean) -> Unit,
    onSetHanafiAsr: (Boolean) -> Unit,
    onSetUserName: (String) -> Unit,
    onSelectCity: (OfflineCity) -> Unit,
    onBuildBackupJson: suspend () -> String,
    onCheckUpdates: () -> Unit,
    onSetAutoCheckUpdates: (Boolean) -> Unit,
    onSetLiveContentSync: (Boolean) -> Unit,
    onSetDynamicSettingsEnabled: (Boolean) -> Unit,
    onSetPreferChromeFallback: (Boolean) -> Unit,
    onOpenInternalRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
    remoteTheme: RemoteThemeConfig = RemoteThemeConfig(),
    availableRelease: GitHubReleaseInfo? = null,
    releaseCheckResult: ReleaseCheckResult? = null,
    isCheckingRelease: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val (installedVersionCode, installedVersionName) = remember(context) {
        GitHubUpdateChecker.getInstalledVersionInfo(context)
    }

    var showLanguageMenu by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showTasbeehDefaultDialog by remember { mutableStateOf(false) }
    var customDefaultTarget by remember(prefs.tasbeehGoal) { mutableStateOf(prefs.tasbeehGoal.toString()) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showEmailFallbackDialog by remember { mutableStateOf(false) }
    var showDeveloperDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var editedName by remember(prefs.userName) { mutableStateOf(prefs.userName) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetPrayerNotifications(granted)
    }

    val currentLangLabel = IslamicContent.supportedLanguages
        .firstOrNull { it.first == prefs.languageCode }?.second ?: "English"
    val fontScaleLabel = when (prefs.fontScaleIndex) {
        0 -> "Small (${prefs.quranArabicFontSp}sp)"
        1 -> "Medium (${prefs.quranArabicFontSp}sp)"
        else -> "Large (${prefs.quranArabicFontSp}sp)"
    }
    val tasbeehDefaultLabel = if (prefs.tasbeehUnlimited) "Unlimited (Free Mode)"
    else "Target: ${prefs.tasbeehGoal}"

    fun launchFeedbackEmail() {
        val subject = "${AppConfig.APP_NAME} Feedback (v$installedVersionName)"
        val body = buildString {
            appendLine("Assalam-o-Alaikum DSZ Studio,")
            appendLine()
            appendLine("Write your feedback or issue below:")
            appendLine()
            appendLine("----------------------------")
            appendLine("App: ${AppConfig.APP_NAME} v$installedVersionName (Build $installedVersionCode)")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
        }
        val mailUri = ("mailto:${AppConfig.SUPPORT_EMAIL}" +
            "?subject=${android.net.Uri.encode(subject)}" +
            "&body=${android.net.Uri.encode(body)}").toUri()
        val emailIntent = Intent(Intent.ACTION_SENDTO, mailUri).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(AppConfig.SUPPORT_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val started = runCatching {
            context.startActivity(emailIntent)
            true
        }.getOrDefault(false)
        if (!started) {
            showEmailFallbackDialog = true
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Personalize your offline reading, tasbeeh & prayer experience",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Section 1: Appearance & Typography
        item {
            SettingsSectionCard(title = "Appearance & Typography") {
                SettingsSwitchRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Deep forest dark theme for night recitation",
                    checked = prefs.darkTheme,
                    onCheckedChange = { onSetDarkTheme(it) },
                    testTag = "settings_dark_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.LightMode,
                    title = "Light Theme",
                    subtitle = "Soft daylight parchment green theme",
                    checked = !prefs.darkTheme,
                    onCheckedChange = { onSetDarkTheme(!it) },
                    testTag = "settings_light_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Box(modifier = Modifier.fillMaxWidth()) {
                    SettingsActionRow(
                        icon = Icons.Outlined.Language,
                        title = "App Language",
                        subtitle = "$currentLangLabel • RTL Urdu & Arabic supported",
                        onClick = { showLanguageMenu = true },
                        testTag = "settings_language_row"
                    )
                    DropdownMenu(
                        expanded = showLanguageMenu,
                        onDismissRequest = { showLanguageMenu = false }
                    ) {
                        IslamicContent.supportedLanguages.forEach { (code, label, _) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    onSetLanguage(code)
                                    showLanguageMenu = false
                                }
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.FormatSize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Arabic Font Size", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = fontScaleLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Slider(
                        value = prefs.fontScaleIndex.toFloat(),
                        onValueChange = { onSetFontScale(it.toInt().coerceIn(0, 2)) },
                        valueRange = 0f..2f,
                        steps = 1,
                        modifier = Modifier.testTag("settings_font_slider")
                    )
                }
            }
        }

        // Section 2: Quran Playback & Auto-Scroll
        item {
            SettingsSectionCard(title = "Quran Playback & Reading") {
                SettingsSwitchRow(
                    icon = Icons.AutoMirrored.Outlined.PlaylistPlay,
                    title = "Continuous Recitation",
                    subtitle = "Automatically play the next ayah after current finishes",
                    checked = prefs.quranContinuousPlay,
                    onCheckedChange = onSetQuranContinuousPlay,
                    testTag = "settings_continuous_play_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.SwapVert,
                    title = "Auto-Scroll Follow",
                    subtitle = "Keep the active reciting ayah scrolled into view",
                    checked = prefs.quranAutoScroll,
                    onCheckedChange = onSetQuranAutoScroll,
                    testTag = "settings_autoscroll_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Translate,
                    title = "Show Urdu Translation",
                    subtitle = "Display Fateh Muhammad Jalandhry Urdu translation",
                    checked = prefs.showUrduTranslation,
                    onCheckedChange = { onToggleUrdu() },
                    testTag = "settings_urdu_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Translate,
                    title = "Show English Translation",
                    subtitle = "Display Saheeh International English translation",
                    checked = prefs.showEnglishTranslation,
                    onCheckedChange = { onToggleEnglish() },
                    testTag = "settings_english_switch"
                )
            }
        }

        // Section 3: Tasbeeh & Prayer
        item {
            SettingsSectionCard(title = "Tasbeeh & Prayer") {
                SettingsSwitchRow(
                    icon = Icons.Outlined.Vibration,
                    title = "Tasbeeh Haptic Vibration",
                    subtitle = "Gentle tap feedback during dhikr counting",
                    checked = prefs.tasbeehHapticEnabled,
                    onCheckedChange = onSetTasbeehHaptic,
                    testTag = "settings_haptic_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.Flag,
                    title = "Default Tasbeeh Target",
                    subtitle = tasbeehDefaultLabel,
                    onClick = {
                        customDefaultTarget = prefs.tasbeehGoal.toString()
                        showTasbeehDefaultDialog = true
                    },
                    testTag = "settings_tasbeeh_default_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.DeleteOutline,
                    title = "Clear Tasbeeh History",
                    subtitle = if (savedTasbeehCount > 0) "$savedTasbeehCount saved record(s)"
                    else "No saved sessions to clear",
                    onClick = {
                        if (savedTasbeehCount > 0) showClearHistoryDialog = true
                    },
                    testTag = "settings_clear_history_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Prayer Time Notifications",
                    subtitle = "Enable prayer reminder preference",
                    checked = prefs.prayerNotificationsEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onSetPrayerNotifications(true)
                            } else {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            onSetPrayerNotifications(enable)
                        }
                    },
                    testTag = "settings_notif_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Schedule,
                    title = "Hanafi Asr Calculation",
                    subtitle = if (prefs.isHanafiAsr) "Hanafi (Shadow 2x)" else "Shafi / Standard (Shadow 1x)",
                    checked = prefs.isHanafiAsr,
                    onCheckedChange = onSetHanafiAsr,
                    testTag = "settings_hanafi_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.Person,
                    title = "Display Name",
                    subtitle = prefs.userName,
                    onClick = {
                        editedName = prefs.userName
                        showNameDialog = true
                    },
                    testTag = "settings_name_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.LocationCity,
                    title = "City & Coordinates",
                    subtitle = "${prefs.cityName}, ${prefs.countryName}",
                    onClick = { showCityPicker = true },
                    testTag = "settings_city_row"
                )
            }
        }

        // Section 4: App Updates & Live Sync (Zero-login, zero-popup direct behavior)
        item {
            val isChecking = isCheckingRelease || updateSyncStatus is UpdateSyncStatus.Checking
            val dateFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }
            val lastCheckedLabel = if (liveContent.lastCheckedEpochMs > 0L) {
                dateFmt.format(Date(liveContent.lastCheckedEpochMs))
            } else {
                "Never"
            }
            val inlineStatusText = when {
                isChecking -> "Checking…"
                availableRelease != null -> "Update ${availableRelease.tagName}"
                releaseCheckResult is ReleaseCheckResult.UpToDate -> "Up to date"
                releaseCheckResult is ReleaseCheckResult.NoInternet -> "No internet"
                releaseCheckResult is ReleaseCheckResult.RateLimited -> "Rate limited"
                releaseCheckResult is ReleaseCheckResult.NoRelease -> "No release"
                releaseCheckResult is ReleaseCheckResult.Error -> "Check failed"
                updateSyncStatus is UpdateSyncStatus.UpToDate -> "Up to date"
                updateSyncStatus is UpdateSyncStatus.ContentUpdated -> "Rev ${updateSyncStatus.revision} synced"
                updateSyncStatus is UpdateSyncStatus.OpeningBrowser -> "Opening ${updateSyncStatus.versionName}…"
                updateSyncStatus is UpdateSyncStatus.Offline -> "Offline"
                updateSyncStatus is UpdateSyncStatus.Unavailable -> "Unavailable"
                else -> null
            }
            val statusSubtitle = buildString {
                append("v$installedVersionName (Build $installedVersionCode)")
                append(" • Rev ${liveContent.lastContentRevision}")
                if (!remoteTheme.isDefault) append(" • ${remoteTheme.themeId}")
            }

            SettingsSectionCard(title = "App Updates & Live Sync") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCheckUpdates)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("settings_update_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BadgedBox(
                        badge = { if (availableRelease != null) Badge() }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.SystemUpdate,
                            contentDescription = "Check for Updates",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Check for Updates",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = statusSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    when {
                        isChecking -> CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        inlineStatusText != null -> Surface(
                            shape = RoundedCornerShape(50),
                            color = if (availableRelease != null) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = inlineStatusText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (availableRelease != null) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("settings_update_inline_status")
                            )
                        }
                        else -> Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Last checked: $lastCheckedLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Source: GitHub Releases (${AppConfig.GITHUB_REPO})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Autorenew,
                    title = "Auto-check on launch",
                    subtitle = "Silently sync live updates when online",
                    checked = updatePrefs.autoCheckEnabled,
                    onCheckedChange = onSetAutoCheckUpdates,
                    testTag = "settings_auto_check_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Sync,
                    title = "Live content sync",
                    subtitle = "Apply banner, theme & flags without APK update",
                    checked = updatePrefs.liveContentSyncEnabled,
                    onCheckedChange = onSetLiveContentSync,
                    testTag = "settings_live_sync_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.Outlined.Public,
                    title = "Dynamic settings items",
                    subtitle = "Show live remote links & tools inside Settings",
                    checked = updatePrefs.dynamicSettingsEnabled,
                    onCheckedChange = onSetDynamicSettingsEnabled,
                    testTag = "settings_dynamic_items_switch"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsSwitchRow(
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    title = "Chrome releases fallback",
                    subtitle = "Open public releases page instead of direct APK link",
                    checked = updatePrefs.preferChromeFallback,
                    onCheckedChange = onSetPreferChromeFallback,
                    testTag = "settings_chrome_fallback_switch"
                )
            }
        }

        // Dynamic remote settings items (Channel A, cached icons + uniform fallback)
        if (updatePrefs.dynamicSettingsEnabled && liveContent.dynamicSettingsItems.isNotEmpty()) {
            item {
                SettingsSectionCard(title = "Live Links & Resources") {
                    liveContent.dynamicSettingsItems.forEachIndexed { index, item ->
                        if (index > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        DynamicSettingsRow(
                            item = item,
                            onClick = {
                                when (item.actionType) {
                                    "browser" -> {
                                        if (item.target.startsWith("https://")) {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, item.target.toUri()))
                                            }
                                        }
                                    }
                                    "route" -> onOpenInternalRoute(item.target)
                                    "copy" -> {
                                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cb?.setPrimaryClip(ClipData.newPlainText(item.title, item.target))
                                        Toast.makeText(context, "Copied: ${item.title}", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        val msg = item.target.ifBlank { item.subtitle.ifBlank { item.title } }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Section 5: Backup & Sharing
        item {
            SettingsSectionCard(title = "Backup & Sharing") {
                SettingsActionRow(
                    icon = Icons.Outlined.Backup,
                    title = "Export Backup (JSON)",
                    subtitle = "Share bookmarks, last read & tasbeeh logs",
                    onClick = {
                        scope.launch {
                            val json = onBuildBackupJson()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, "${AppConfig.APP_NAME} Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, "Export Noor-e-Huda Backup"))
                            }
                        }
                    },
                    testTag = "settings_export_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.Share,
                    title = "Share App",
                    subtitle = "Invite family & friends to ${AppConfig.APP_NAME}",
                    onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Read the complete offline Quran, Duas, Qibla Compass & Kids Mode with Noor-e-Huda! ${AppConfig.PLAY_STORE_WEB_URL}"
                            )
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(share, "Share Noor-e-Huda"))
                        }
                    },
                    testTag = "settings_share_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.StarRate,
                    title = "Rate App",
                    subtitle = "Support us on Google Play",
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, AppConfig.PLAY_STORE_MARKET_URL.toUri()))
                        }.onFailure {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, AppConfig.PLAY_STORE_WEB_URL.toUri()))
                            }
                        }
                    },
                    testTag = "settings_rate_row"
                )
            }
        }

        // Section 5: Support & About
        item {
            SettingsSectionCard(title = "Support & About") {
                SettingsActionRow(
                    icon = Icons.Outlined.Email,
                    title = "Send Feedback / Contact DSZ",
                    subtitle = AppConfig.SUPPORT_EMAIL,
                    onClick = { launchFeedbackEmail() },
                    testTag = "settings_feedback_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.DeveloperMode,
                    title = "About Developer",
                    subtitle = AppConfig.DEVELOPER_NAME,
                    onClick = { showDeveloperDialog = true },
                    testTag = "settings_developer_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.Info,
                    title = "About App",
                    subtitle = "Version $installedVersionName (Build $installedVersionCode) • Offline-First",
                    onClick = { showAboutDialog = true },
                    testTag = "settings_about_row"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsActionRow(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy Policy",
                    subtitle = "100% local data, optional GPS & online-only updates",
                    onClick = { showPrivacyDialog = true },
                    testTag = "settings_privacy_row"
                )
            }
        }

        // Subtle DSZ Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${AppConfig.APP_NAME} • v$installedVersionName",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Crafted by ${AppConfig.DEVELOPER_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Display Name") },
            text = {
                OutlinedTextField(
                    value = editedName,
                    onValueChange = { editedName = it },
                    singleLine = true,
                    placeholder = { Text("Enter your name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetUserName(editedName)
                    showNameDialog = false
                }) { Text("Save") }
            }
        )
    }

    if (showTasbeehDefaultDialog) {
        AlertDialog(
            onDismissRequest = { showTasbeehDefaultDialog = false },
            title = { Text("Default Tasbeeh Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(33, 99, 100, 200, 300, 1000).forEach { target ->
                            val selected = !prefs.tasbeehUnlimited && prefs.tasbeehGoal == target
                            Surface(
                                onClick = {
                                    onSetTasbeehTarget(target)
                                    showTasbeehDefaultDialog = false
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = target.toString(),
                                        fontFamily = SourceCodeProFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = {
                                onSetTasbeehUnlimited(true)
                                showTasbeehDefaultDialog = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (prefs.tasbeehUnlimited) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "Unlimited",
                                    fontFamily = SourceCodeProFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (prefs.tasbeehUnlimited) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customDefaultTarget,
                        onValueChange = { value ->
                            customDefaultTarget = value.filter { it.isDigit() }.take(6)
                        },
                        label = { Text("Custom target") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showTasbeehDefaultDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val parsed = customDefaultTarget.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            onSetTasbeehTarget(parsed)
                            showTasbeehDefaultDialog = false
                        }
                    },
                    enabled = (customDefaultTarget.toIntOrNull() ?: 0) > 0
                ) { Text("Apply") }
            }
        )
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Clear Tasbeeh History?") },
            text = {
                Text("Delete all $savedTasbeehCount saved dhikr session(s)? This cannot be undone.")
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearTasbeehHistory()
                        showClearHistoryDialog = false
                    },
                    modifier = Modifier.testTag("settings_confirm_clear_history")
                ) {
                    Text("Clear All", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    if (showEmailFallbackDialog) {
        AlertDialog(
            onDismissRequest = { showEmailFallbackDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Contact ${AppConfig.DEVELOPER_NAME}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "No email app was found on this device. Please send your feedback to:"
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = AppConfig.SUPPORT_EMAIL,
                            fontFamily = SourceCodeProFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("DSZ Support Email", AppConfig.SUPPORT_EMAIL))
                            Toast.makeText(context, "Email copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_copy_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Email Address")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmailFallbackDialog = false }) { Text("Close") }
            }
        )
    }

    if (showCityPicker) {
        CityPickerDialog(
            currentCity = prefs.cityName,
            onSelect = onSelectCity,
            onDismiss = { showCityPicker = false }
        )
    }

    if (showDeveloperDialog) {
        AlertDialog(
            onDismissRequest = { showDeveloperDialog = false },
            title = { Text("About Developer") },
            text = {
                Text(
                    """
                    M Wasif DSZ
                    Developer & Creator
                    میرا نام M Wasif DSZ ہے۔ ہم ایسی کارآمد ایپس، ویب سائٹس اور سمارٹ ٹولز بناتے ہیں جو روزمرہ زندگی کو آسان بنائیں۔
                    DSZ (Dera Shah Zubair) ہمارا ڈیجیٹل برانڈ ہے، جہاں خیالات کو عملی ٹیکنالوجی میں بدلا جاتا ہے۔
                    آپ کی رائے اور سپورٹ ہی ہماری بہتری کی وجہ ہے۔ ❤️
                    🇵🇰 Made in Pakistan
                    Powered by DSZ Labs
                    """.trimIndent()
                )
            },
            confirmButton = {
                TextButton(onClick = { showDeveloperDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("${AppConfig.APP_NAME} v$installedVersionName") },
            text = {
                Text("Build $installedVersionCode • Included 100% offline:\n• Complete Quran-e-Majeed (114 Surahs, 30 Paras, 6,236 Ayat in Arabic, Urdu & English)\n• Continuous Ayah recitation & auto-scroll follow\n• Astronomical Prayer Times (Hanafi & Shafi)\n• Live Sensor Qibla Compass\n• Digital Tasbeeh Counter with fixed, custom & unlimited modes\n• Daily Duas across 6 categories\n• Kids Mode with Duas, Wudu, Namaz & Prophet Stories")
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Privacy Policy — Noor-e-Huda",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Effective Date: December 31, 2026\nApp: Noor-e-Huda (v1.0, Build 8)\nDeveloper: DSZ Studio",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "1. Local Storage & App Data",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Noor-e-Huda is an offline-first app and does not require an account. Quran bookmarks, last read positions, Tasbeeh history and targets, translation and playback settings, theme/font preferences, prayer notification settings, Hanafi Asr calculation preferences, display name, and Kids Mode stars are stored locally on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "2. Location",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Location access is optional and requested only when you tap \"Use GPS\". You may instead select your city or coordinates. Location is used to calculate prayer times and Qibla direction. DSZ Studio does not sell your location data.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "3. Advertising (Google AdMob)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Noor-e-Huda uses Google AdMob to show ads, including bottom banner ads and occasional ads when you perform actions such as opening a Para or saving/exporting items.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "4. Data Collected & Shared by Ads",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Google AdMob may collect and share your IP address (which can indicate approximate location), Advertising ID and other device identifiers, app and ad interactions, and diagnostics, for advertising, analytics and fraud prevention. How Google uses this data:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "https://policies.google.com/technologies/partner-sites",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                val webIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    "https://policies.google.com/technologies/partner-sites".toUri()
                                )
                                runCatching {
                                    context.startActivity(webIntent)
                                }.onFailure {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cb?.setPrimaryClip(
                                        ClipData.newPlainText(
                                            "Google Partner Sites Policy",
                                            "https://policies.google.com/technologies/partner-sites"
                                        )
                                    )
                                    Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 8.dp)
                            .testTag("privacy_policy_google_link")
                    )
                    Text(
                        text = "5. Kids Mode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Kids Mode progress and stars are stored locally on your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "6. Updates, Live Sync & Backups",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Optional online features (Auto-check on launch, Live content sync, Dynamic settings items, and Chrome releases fallback) connect to GitHub (dszlabs844/Noor-e-Huda) to check for app updates and live content. GitHub receives your IP address when the app connects. Exported JSON backups are created locally and shared only with apps you choose.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "7. Data Retention & Deletion",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Data stored by the app remains on your device until you clear app data or uninstall the app. Exported backup files remain until you delete them. Data processed by Google or GitHub is retained under their own policies.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "8. Your Choices",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "You can deny or revoke location permission, turn off optional online features, and reset or delete your Advertising ID in Android settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "9. Changes & Contact",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "We may update this policy when the app or its data practices change. For questions or privacy requests, contact:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "dszlabs.844@gmail.com",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = "mailto:dszlabs.844@gmail.com".toUri()
                                    putExtra(Intent.EXTRA_SUBJECT, "Privacy Policy Inquiry — Noor-e-Huda")
                                }
                                runCatching {
                                    context.startActivity(mailIntent)
                                }.onFailure {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cb?.setPrimaryClip(ClipData.newPlainText("Support Email", "dszlabs.844@gmail.com"))
                                    Toast.makeText(context, "Email copied to clipboard", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .padding(vertical = 8.dp)
                            .testTag("privacy_policy_email_link")
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier.testTag("privacy_policy_understood_button")
                ) {
                    Text("Understood")
                }
            }
        )
    }
}

@Composable
private fun DynamicSettingsRow(
    item: DynamicSettingsItem,
    onClick: () -> Unit
) {
    val fallbackIcon = when (item.actionType) {
        "copy" -> Icons.Outlined.ContentCopy
        "info" -> Icons.Outlined.Info
        "browser" -> Icons.AutoMirrored.Outlined.OpenInNew
        else -> Icons.Outlined.Public
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("dynamic_setting_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            if (item.iconUrl.startsWith("https://")) {
                AsyncImage(
                    model = item.iconUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            if (item.subtitle.isNotBlank()) {
                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (item.actionType == "browser") {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}
