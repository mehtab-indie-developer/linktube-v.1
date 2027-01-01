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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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

private data class SettingsEntry(
    val title: String,
    val description: String,
    val status: String = "SETUP REQUIRED",
    val destination: String? = null,
    val url: String? = null,
    val group: String? = null
)

private data class SettingsAboutBlock(
    val eyebrow: String,
    val title: String,
    val description: String
)

private data class SettingsSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val entries: List<SettingsEntry>,
    val aboutBlocks: List<SettingsAboutBlock> = emptyList()
)

private val settingsSections = listOf(
    SettingsSection(
        "Account & Security",
        "Sign-in, account details and device security",
        Icons.Filled.AccountCircle,
        listOf(
            SettingsEntry("LinkTube account", "Your signed-in identity and creator account.", "ACCOUNT SESSION"),
            SettingsEntry("Profile information", "Manage your public creator details from Profile.", "PROFILE AREA"),
            SettingsEntry("Password and two-step verification", "Security controls depend on the connected sign-in provider."),
            SettingsEntry("Devices and active sessions", "Review and revoke other signed-in devices."),
            SettingsEntry("Deactivate or delete account", "Permanent account actions require a verified account-security flow.")
        )
    ),
    SettingsSection(
        "Privacy & Safety",
        "History, visibility and content protection",
        Icons.Filled.History,
        listOf(
            SettingsEntry("Watch history", "Pause, review or clear your watched videos and Shorts."),
            SettingsEntry("Search history", "Review or clear searches made in LinkTube."),
            SettingsEntry("Personalized recommendations", "Use viewing activity to tailor the Home feed."),
            SettingsEntry("Restricted Mode", "Limit potentially unsuitable content where classification is available."),
            SettingsEntry("Blocked creators", "Review creators you have blocked."),
            SettingsEntry("Profile and subscription visibility", "Choose what other people can see on your profile."),
            SettingsEntry("Ad personalization", "Manage whether supported ads may use personalization.")
        )
    ),
    SettingsSection(
        "Video & Shorts",
        "Playback, quality, captions and data usage",
        Icons.Filled.PlayArrow,
        listOf(
            SettingsEntry("Autoplay Shorts", "Choose whether the next Short starts automatically."),
            SettingsEntry("Autoplay next video", "Continue to another video when the current one ends."),
            SettingsEntry("Default video quality", "Choose preferred quality for Wi-Fi and mobile data."),
            SettingsEntry("Playback speed", "Choose your preferred starting playback speed."),
            SettingsEntry("Captions", "Set captions on or off and choose a preferred language."),
            SettingsEntry("Shorts sound", "Choose how Shorts sound behaves when playback starts."),
            SettingsEntry("Data Saver", "Reduce data use on mobile connections."),
            SettingsEntry("Inline playback", "Choose whether supported videos can play in feeds.")
        )
    ),
    SettingsSection(
        "Notifications",
        "Creator activity, account alerts and reminders",
        Icons.Filled.Notifications,
        listOf(
            SettingsEntry("Subscribed creator uploads", "Alerts when creators you subscribe to publish."),
            SettingsEntry("New Shorts", "Alerts for new Shorts from subscribed creators."),
            SettingsEntry("Creator activity", "Updates about your creator account and content."),
            SettingsEntry("LinkTube Pass", "Membership, renewal and purchase updates."),
            SettingsEntry("Earnings and payouts", "Monetization balance and payout status alerts."),
            SettingsEntry("Gifts and stickers", "Updates about gifts, stickers and creator activity."),
            SettingsEntry("Security alerts", "Important sign-in and account-security notices."),
            SettingsEntry("Quiet hours", "Set a time window when non-critical notifications are muted.")
        )
    ),
    SettingsSection(
        "Downloads & Storage",
        "Download quality, network use and device storage",
        Icons.Filled.Download,
        listOf(
            SettingsEntry("Open Downloads", "Open LinkTube's download tools and available download options.", "AVAILABLE", "downloads"),
            SettingsEntry("Wi-Fi only", "Restrict downloads to Wi-Fi connections."),
            SettingsEntry("Ask quality each time", "Choose a download quality before starting."),
            SettingsEntry("Download location", "Choose where supported downloads are stored."),
            SettingsEntry("Storage usage", "Review downloaded files and LinkTube cache usage.")
        )
    ),
    SettingsSection(
        "Pro Clipboard",
        "YouTube link detection and saved clipboard history",
        Icons.Filled.Bookmark,
        listOf(
            SettingsEntry("Auto-save YouTube links", "Save supported YouTube links when they are copied."),
            SettingsEntry("Clipboard detection", "Choose whether LinkTube checks copied text for YouTube links."),
            SettingsEntry("Keep clipboard history", "Retain saved links for quick access."),
            SettingsEntry("Clear clipboard history", "Remove saved clipboard entries from this device.")
        )
    ),
    SettingsSection(
        "Creator Settings",
        "Publishing preferences and creator controls",
        Icons.Filled.AccountCircle,
        listOf(
            SettingsEntry("Default upload category", "Choose the category preselected when creating content."),
            SettingsEntry("Creator profile visibility", "Manage public creator information and visibility."),
            SettingsEntry("Video publishing preferences", "Review your default publishing choices."),
            SettingsEntry("Shorts publishing preferences", "Review your default Shorts publishing choices."),
            SettingsEntry("Creator activity alerts", "Choose which creator updates you receive.")
        )
    ),
    SettingsSection(
        "Membership & Payments",
        "LinkTube Pass, purchases and creator earnings",
        Icons.Filled.CreditCard,
        listOf(
            SettingsEntry("LinkTube Pass", "View Black, Golden and Purple membership options.", "AVAILABLE", "pass"),
            SettingsEntry("Monetization dashboard", "Open creator earnings and payout information.", "AVAILABLE", "monetization"),
            SettingsEntry("Auto-renewal", "Manage renewal after Google Play Billing is connected."),
            SettingsEntry("Purchase history and receipts", "Review verified purchases and receipts."),
            SettingsEntry("Restore purchases", "Restore eligible purchases from the connected billing account.")
        )
    ),
    SettingsSection(
        "Appearance & Accessibility",
        "Theme, motion and reading comfort",
        Icons.Filled.Settings,
        listOf(
            SettingsEntry("White and Black themes", "Change the appearance across the entire LinkTube app.", "AVAILABLE"),
            SettingsEntry("Reduce animations", "Reduce decorative movement where supported."),
            SettingsEntry("Larger text", "Increase text size in supported screens."),
            SettingsEntry("Caption appearance", "Adjust caption size and readability."),
            SettingsEntry("Screen reader support", "Accessibility labels and navigation improvements.")
        )
    ),
    SettingsSection(
        "Help & About",
        "About LinkTube, its studio and official web resources",
        Icons.Filled.Help,
        listOf(
            SettingsEntry(
                "LinkTube Project Page",
                "Discover LinkTube on the official Zgene Network Studio project board.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-network-studio/projects.html#linktube",
                group = "LINKTUBE WEB LINKS"
            ),
            SettingsEntry(
                "LinkTube Policy Centre",
                "Open LinkTube's published community and platform policy pages.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-community-guidelines/",
                group = "LINKTUBE WEB LINKS"
            ),
            SettingsEntry(
                "Community Guidelines",
                "Community standards for viewers and creators.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-community-guidelines/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Copyright & Takedown",
                "Copyright complaints, intellectual-property notices and takedown process.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-copyright-takedown/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Child Safety",
                "LinkTube's child-protection and safety standards.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-child-safety/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Content Moderation",
                "Content review, enforcement, strikes and appeals.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-content-moderation/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Creator Revenue Share",
                "Eligibility, qualifying activity and creator payment policy.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-revenue-share/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Grievance Redressal",
                "Official complaint and grievance information.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-grievance-officer/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Platform Disclaimer",
                "Information about LinkTube and third-party platforms.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/linktube-disclaimer/",
                group = "LINKTUBE POLICIES"
            ),
            SettingsEntry(
                "Zgene Network Studio Website",
                "Visit the independent studio behind LinkTube.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-network-studio/",
                group = "ZGENE NETWORK STUDIO"
            ),
            SettingsEntry(
                "Studio Projects",
                "Explore the studio's products, work in progress and future concepts.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-network-studio/projects.html",
                group = "ZGENE NETWORK STUDIO"
            ),
            SettingsEntry(
                "Contact Zgene Network Studio",
                "Contact the studio for support, collaboration and general enquiries.",
                "OPEN EMAIL",
                url = "mailto:zgenenetwork@gmail.com?subject=LinkTube%20and%20Zgene%20Enquiry",
                group = "ZGENE NETWORK STUDIO"
            ),
            SettingsEntry(
                "Privacy Policy",
                "Studio-wide privacy framework. Read it with any LinkTube-specific notices.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-privacy-policy/",
                group = "STUDIO POLICY LINKS"
            ),
            SettingsEntry(
                "Terms of Service",
                "Studio-wide service terms and conditions.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-terms-of-service/",
                group = "STUDIO POLICY LINKS"
            ),
            SettingsEntry(
                "Refund Policy",
                "Information about refunds for eligible studio purchases.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-refund-policy/",
                group = "STUDIO POLICY LINKS"
            ),
            SettingsEntry(
                "Account & Data Deletion",
                "How to request account and associated personal-data deletion.",
                "OPEN WEBSITE",
                url = "https://mehtab-indie-developer.github.io/zgene-account-data-deletion/",
                group = "STUDIO POLICY LINKS"
            ),
            SettingsEntry(
                "App version",
                "LinkTube version information from the installed app.",
                "APP INFORMATION",
                group = "APP INFORMATION"
            )
        ),
        aboutBlocks = listOf(
            SettingsAboutBlock(
                "THE PRODUCT",
                "About LinkTube",
                "LinkTube is an independent, creator-focused video discovery app developed by Zgene Network Studio. It brings YouTube videos and Shorts together with creator profiles, subscriptions, playlists and creator-focused tools in one connected experience. Our aim is to make discovering content and sharing a creator's work feel clear, useful and connected. LinkTube is an independent product and is not affiliated with or endorsed by YouTube or Google."
            ),
            SettingsAboutBlock(
                "THE STUDIO",
                "About Zgene Network Studio",
                "Zgene Network Studio is an independent creative technology studio building applications, games, animation and digital experiences. We are a small, focused team with a wide creative and technical outlook. We bring ideas through design, engineering and iteration, aiming to make products that feel considered, useful and different—not simply more of the same. Our work is guided by curiosity, thoughtful craft, collaboration and continuous learning. We believe ambition is not measured by team size, but by the care and originality behind what we build."
            )
        )
    )
)

@Composable
internal fun LinkTubeSettingsScreen(
    onBack: () -> Unit,
    onOpenDownloads: () -> Unit = {},
    onOpenPass: () -> Unit = {},
    onOpenMonetization: () -> Unit = {}
) {
    val context = LocalContext.current
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    val dark = LinkTubeAppTheme.isDark
    var selectedSection by remember { mutableStateOf<SettingsSection?>(null) }
    var searchText by remember { mutableStateOf("") }

    val page = LinkTubeAppTheme.background
    val card = LinkTubeAppTheme.surfaceElevated
    val ink = LinkTubeAppTheme.text
    val muted = LinkTubeAppTheme.mutedText
    val blue = Color(0xFF2674E8)
    val red = Color(0xFFED102B)

    val visibleSections = remember(searchText) {
        val query = searchText.trim()
        if (query.isBlank()) settingsSections else settingsSections.filter { section ->
            section.title.contains(query, ignoreCase = true) ||
                section.subtitle.contains(query, ignoreCase = true) ||
                section.entries.any { entry ->
                    entry.title.contains(query, ignoreCase = true) ||
                        entry.description.contains(query, ignoreCase = true)
                }
        }
    }

    fun openDestination(destination: String?) {
        when (destination) {
            "downloads" -> onOpenDownloads()
            "pass" -> onOpenPass()
            "monetization" -> onOpenMonetization()
        }
    }

    fun openEntry(entry: SettingsEntry) {
        when {
            entry.destination != null -> openDestination(entry.destination)
            entry.url != null -> runCatching { uriHandler.openUri(entry.url) }
        }
    }

    Column(
        Modifier.fillMaxSize().background(page).verticalScroll(rememberScrollState()).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(42.dp).clip(CircleShape).clickable {
                    if (selectedSection != null) selectedSection = null else onBack()
                },
                color = card,
                shape = CircleShape
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = ink)
                }
            }
            Column(Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(selectedSection?.title ?: "Settings", color = ink, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    selectedSection?.subtitle ?: "Personalize your LinkTube experience",
                    color = muted,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(color = red.copy(alpha = 0.10f), shape = RoundedCornerShape(10.dp)) {
                Text("LINKTUBE", color = red, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
            }
        }

        if (selectedSection == null) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("Search settings", color = muted, fontSize = 12.sp) }
            )

            Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(19.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    Text("Appearance", color = ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Choose the theme for your entire LinkTube app.", color = muted, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        ThemeChoice("☀  White", selected = !dark, modifier = Modifier.weight(1f)) {
                            LinkTubeAppTheme.setDark(context, false)
                        }
                        ThemeChoice("☾  Black", selected = dark, modifier = Modifier.weight(1f)) {
                            LinkTubeAppTheme.setDark(context, true)
                        }
                    }
                    Text("Selected: ${if (dark) "Black" else "White"}", color = muted, fontSize = 10.sp)
                }
            }

            Text(
                "SETTINGS CATEGORIES",
                color = muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 3.dp, top = 2.dp)
            )

            visibleSections.forEach { section ->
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
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(blue.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                            Icon(section.icon, null, tint = blue, modifier = Modifier.size(22.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(section.title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(section.subtitle, color = muted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Text("›", color = muted, fontSize = 25.sp, fontWeight = FontWeight.Light)
                    }
                }
            }

            if (visibleSections.isEmpty()) {
                Surface(color = card, shape = RoundedCornerShape(14.dp)) {
                    Text("No settings match your search.", color = muted, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(18.dp), textAlign = TextAlign.Center)
                }
            }

            Text(
                "Only connected controls are active. Items marked Setup Required need their account, app or payment integration before they can change live behaviour.",
                Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 5.dp),
                color = muted,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                textAlign = TextAlign.Center
            )
        } else {
            val section = selectedSection!!
            if (section.title == "Appearance & Accessibility") {
                Card(colors = CardDefaults.cardColors(containerColor = card), shape = RoundedCornerShape(17.dp)) {
                    Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("App theme", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("This setting applies across LinkTube and is saved on this device.", color = muted, fontSize = 11.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            ThemeChoice("☀  White", selected = !dark, modifier = Modifier.weight(1f)) {
                                LinkTubeAppTheme.setDark(context, false)
                            }
                            ThemeChoice("☾  Black", selected = dark, modifier = Modifier.weight(1f)) {
                                LinkTubeAppTheme.setDark(context, true)
                            }
                        }
                    }
                }
            }

            if (section.aboutBlocks.isNotEmpty()) {
                section.aboutBlocks.forEach { block ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = card),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                block.eyebrow,
                                color = red,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.1.sp
                            )
                            Text(block.title, color = ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(block.description, color = muted, fontSize = 11.sp, lineHeight = 17.sp)
                        }
                    }
                }
            }

            Text(
                if (section.title == "Help & About") "OFFICIAL WEB LINKS" else "SETTINGS",
                color = muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 3.dp, top = 3.dp)
            )

            var previousGroup: String? = null
            section.entries.forEach { entry ->
                if (entry.group != null && entry.group != previousGroup) {
                    Text(
                        entry.group,
                        color = muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp,
                        modifier = Modifier.padding(start = 3.dp, top = 8.dp, bottom = 1.dp)
                    )
                    previousGroup = entry.group
                }
                val isAvailable = entry.status == "AVAILABLE" || entry.status.startsWith("OPEN ")
                val canOpen = entry.destination != null || entry.url != null
                Surface(
                    modifier = Modifier.fillMaxWidth().then(
                        if (canOpen) Modifier.clickable { openEntry(entry) } else Modifier
                    ),
                    color = card,
                    shape = RoundedCornerShape(15.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline.copy(alpha = 0.65f))
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.title, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(entry.description, color = muted, fontSize = 10.sp, lineHeight = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            SettingsStatus(entry.status, available = isAvailable, accent = blue, muted = muted)
                            if (canOpen) {
                                Text("OPEN  ↗", color = blue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            Surface(color = card, shape = RoundedCornerShape(14.dp)) {
                Text(
                    "LinkTube does not show a switch for a feature until its behaviour is connected. This keeps settings honest and prevents controls that appear to work but do nothing.",
                    color = muted,
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.fillMaxWidth().padding(13.dp)
                )
            }
        }

        Text("LinkTube  •  Settings", Modifier.fillMaxWidth().padding(vertical = 7.dp), color = muted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingsStatus(status: String, available: Boolean, accent: Color, muted: Color) {
    val background = if (available) Color(0xFF16834A).copy(alpha = 0.12f) else muted.copy(alpha = 0.10f)
    val foreground = if (available) Color(0xFF16834A) else muted
    Surface(color = background, shape = RoundedCornerShape(6.dp)) {
        Text(status, color = foreground, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp))
    }
}

@Composable
private fun ThemeChoice(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val background = if (selected) LinkTubeAppTheme.selectedSurface else LinkTubeAppTheme.surfaceMuted
    val foreground = if (selected) Color(0xFF2674E8) else LinkTubeAppTheme.text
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
