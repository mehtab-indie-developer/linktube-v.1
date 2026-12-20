package com.zgene.linktube

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class SettingsToggle(
    val key: String,
    val title: String,
    val description: String,
    val defaultValue: Boolean
)

private data class SettingsSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val toggles: List<SettingsToggle> = emptyList(),
    val info: String? = null
)

private val settingsSections = listOf(
    SettingsSection("Account & Security", "Account details, password and sign-in", Icons.Filled.AccountCircle,
        info = "Your LinkTube account and sign-in details are managed through your Profile."),
    SettingsSection("Video & Shorts", "Autoplay, playback and captions", Icons.Filled.PlayArrow, listOf(
        SettingsToggle("autoplay_shorts", "Autoplay Shorts", "Start the next Short automatically.", true),
        SettingsToggle("inline_playback", "Inline playback", "Allow videos to continue in the embedded player.", true),
        SettingsToggle("closed_captions", "Captions by default", "Prefer captions when available.", false)
    )),
    SettingsSection("Notifications", "Creator uploads, updates and alerts", Icons.Filled.Notifications, listOf(
        SettingsToggle("notify_creator_uploads", "Creator uploads", "Alerts when subscribed creators publish.", true),
        SettingsToggle("notify_account_updates", "Account updates", "Important LinkTube account notices.", true),
        SettingsToggle("notify_rewards", "Reward reminders", "Reminders about available rewards.", false)
    )),
    SettingsSection("Privacy & Activity", "Watch history and privacy controls", Icons.Filled.History, listOf(
        SettingsToggle("save_watch_history", "Save watch history", "Keep a record of videos and Shorts you watch.", true),
        SettingsToggle("personalized_recommendations", "Personalized recommendations", "Use activity to improve recommendations.", true)
    )),
    SettingsSection("Downloads", "Download preferences and storage", Icons.Filled.Download, listOf(
        SettingsToggle("downloads_wifi_only", "Wi-Fi only", "Prefer Wi-Fi for downloads.", false),
        SettingsToggle("downloads_ask_quality", "Ask quality each time", "Choose quality before starting a download.", true)
    )),
    SettingsSection("Pro Clipboard", "Automatic link saving and clipboard history", Icons.Filled.Bookmark, listOf(
        SettingsToggle("clipboard_auto_save", "Auto-save YouTube links", "Save detected YouTube links to your clipboard list.", true),
        SettingsToggle("clipboard_keep_history", "Keep clipboard history", "Retain saved links for quick access.", true)
    )),
    SettingsSection("Accessibility", "Motion and reading comfort", Icons.Filled.Settings, listOf(
        SettingsToggle("accessibility_reduce_motion", "Reduce animations", "Prefer fewer decorative animations.", false),
        SettingsToggle("accessibility_large_text", "Larger text", "Use larger text where supported.", false)
    )),
    SettingsSection("Ads & Rewards", "Ad preferences and reward activity", Icons.Filled.CreditCard, listOf(
        SettingsToggle("personalized_ads", "Personalized ads", "Allow ads to be tailored to your interests.", false),
        SettingsToggle("reward_notifications", "Reward notifications", "Show notifications about reward activity.", true)
    )),
    SettingsSection("Help & About", "Support, app version and legal information", Icons.Filled.Help,
        info = "Thanks for using LinkTube. Support and legal links can be added here.")
)

@Composable
internal fun LinkTubeSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("linktube_settings", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("settings_dark_theme", false)) }
    var selectedSection by remember { mutableStateOf<SettingsSection?>(null) }

    val page = if (dark) Color(0xFF101318) else Color(0xFFF3F5F9)
    val card = if (dark) Color(0xFF202630) else Color.White
    val ink = if (dark) Color(0xFFF4F6FA) else Color(0xFF172033)
    val muted = if (dark) Color(0xFFAAB3C2) else Color(0xFF687386)
    val blue = Color(0xFF2674E8)
    val red = Color(0xFFED102B)

    Column(
        Modifier.fillMaxSize().background(page).verticalScroll(rememberScrollState()).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onBack),
                color = card,
                shape = CircleShape
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = ink)
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Settings", color = ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text("Personalize your LinkTube experience", color = muted, fontSize = 11.sp)
            }
            Surface(color = red.copy(alpha = 0.10f), shape = RoundedCornerShape(10.dp)) {
                Text("LINKTUBE", color = red, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(19.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("Appearance", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Choose the theme for this Settings page.", color = muted, fontSize = 11.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    ThemeChoice("☀  White", selected = !dark, dark = dark, modifier = Modifier.weight(1f)) {
                        dark = false
                        prefs.edit().putBoolean("settings_dark_theme", false).apply()
                    }
                    ThemeChoice("☾  Black", selected = dark, dark = dark, modifier = Modifier.weight(1f)) {
                        dark = true
                        prefs.edit().putBoolean("settings_dark_theme", true).apply()
                    }
                }
                Text("Selected: ${if (dark) "Black" else "White"}", color = muted, fontSize = 10.sp)
            }
        }

        settingsSections.forEach { section ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { selectedSection = section },
                colors = CardDefaults.cardColors(containerColor = card),
                shape = RoundedCornerShape(17.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(Modifier.size(39.dp).clip(RoundedCornerShape(12.dp)).background(blue.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                        Icon(section.icon, null, tint = blue, modifier = Modifier.size(21.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(section.title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(section.subtitle, color = muted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Text("›", color = muted, fontSize = 25.sp, fontWeight = FontWeight.Light)
                }
            }
        }

        Text("LinkTube  •  Settings", Modifier.fillMaxWidth().padding(vertical = 7.dp), color = muted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }

    selectedSection?.let { section ->
        AlertDialog(
            onDismissRequest = { selectedSection = null },
            containerColor = card,
            title = { Text(section.title, color = ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (section.toggles.isEmpty()) {
                        Text(section.info.orEmpty(), color = muted, fontSize = 13.sp)
                    } else {
                        Text("Preferences are saved on this device.", color = muted, fontSize = 11.sp)
                        section.toggles.forEach { option ->
                            var enabled by remember(section.title, option.key) {
                                mutableStateOf(prefs.getBoolean(option.key, option.defaultValue))
                            }
                            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(option.title, color = ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(option.description, color = muted, fontSize = 10.sp, lineHeight = 14.sp)
                                }
                                Switch(checked = enabled, onCheckedChange = {
                                    enabled = it
                                    prefs.edit().putBoolean(option.key, it).apply()
                                })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSection = null }) { Text("Done", color = blue) }
            }
        )
    }
}

@Composable
private fun ThemeChoice(title: String, selected: Boolean, dark: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val background = if (selected) Color(0xFFEAF1FF) else if (dark) Color(0xFF303946) else Color(0xFFF1F3F7)
    val foreground = if (selected) Color(0xFF2674E8) else if (dark) Color.White else Color(0xFF263246)
    Surface(
        modifier = modifier.height(45.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick),
        color = background,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) Color(0xFF2674E8) else Color.Transparent)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(title, color = foreground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
