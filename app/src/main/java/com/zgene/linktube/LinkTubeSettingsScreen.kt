package com.zgene.linktube

import android.content.Context
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

private data class SettingsSection(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val entries: List<SettingsEntry>
)

private data class AboutWebLink(val title: String, val description: String, val url: String)

private data class AboutWebGroup(val title: String, val subtitle: String, val links: List<AboutWebLink>)

private data class OpenSourceCredit(
    val name: String,
    val purpose: String,
    val version: String,
    val licence: String,
    val url: String
)

private val aboutWebGroups = listOf(
    AboutWebGroup("LINKTUBE", "Product information and community resources", listOf(
        AboutWebLink("LinkTube project", "Product overview on the official Zgene Network Studio project board.", "https://mehtab-indie-developer.github.io/zgene-network-studio/projects.html#linktube"),
        AboutWebLink("LinkTube community guidelines", "Standards for creators, viewers and community participation.", "https://mehtab-indie-developer.github.io/linktube-community-guidelines/")
    )),
    AboutWebGroup("TRUST, SAFETY & CREATOR POLICIES", "Official LinkTube policy documents", listOf(
        AboutWebLink("Copyright & takedown", "Rights notices, copyright complaints and removal requests.", "https://mehtab-indie-developer.github.io/linktube-copyright-takedown/"),
        AboutWebLink("Child safety", "Child protection and safeguarding standards.", "https://mehtab-indie-developer.github.io/linktube-child-safety/"),
        AboutWebLink("Content moderation", "Content review, enforcement, strikes and appeals.", "https://mehtab-indie-developer.github.io/linktube-content-moderation/"),
        AboutWebLink("Creator revenue share", "Eligibility, qualifying activity and payment framework.", "https://mehtab-indie-developer.github.io/linktube-revenue-share/"),
        AboutWebLink("Grievance redressal", "Official grievance and complaint information.", "https://mehtab-indie-developer.github.io/linktube-grievance-officer/"),
        AboutWebLink("Platform disclaimer", "LinkTube's independent status and third-party platform notice.", "https://mehtab-indie-developer.github.io/linktube-disclaimer/")
    )),
    AboutWebGroup("ZGENE NETWORK STUDIO", "The independent studio behind LinkTube", listOf(
        AboutWebLink("Studio website", "The official Zgene Network Studio website.", "https://mehtab-indie-developer.github.io/zgene-network-studio/"),
        AboutWebLink("Studio projects", "Products, work in progress and future concepts.", "https://mehtab-indie-developer.github.io/zgene-network-studio/projects.html"),
        AboutWebLink("Contact the studio", "Support, collaboration and general enquiries.", "mailto:zgenenetwork@gmail.com?subject=LinkTube%20and%20Zgene%20Enquiry")
    )),
    AboutWebGroup("STUDIO LEGAL INFORMATION", "Studio-wide policies; read alongside applicable LinkTube notices", listOf(
        AboutWebLink("Privacy policy", "Studio-wide privacy framework and data rights.", "https://mehtab-indie-developer.github.io/zgene-privacy-policy/"),
        AboutWebLink("Terms of service", "General terms for Zgene Network Studio services.", "https://mehtab-indie-developer.github.io/zgene-terms-of-service/"),
        AboutWebLink("Refund policy", "Refund and cancellation information for eligible purchases.", "https://mehtab-indie-developer.github.io/zgene-refund-policy/"),
        AboutWebLink("Account & data deletion", "How to request account and associated data deletion.", "https://mehtab-indie-developer.github.io/zgene-account-data-deletion/")
    ))
)

private val openSourceCredits = listOf(
    OpenSourceCredit("AndroidX & Jetpack Compose", "Android UI, app components and platform compatibility.", "AndroidX libraries", "Apache License 2.0", "https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt"),
    OpenSourceCredit("Kotlin", "Application language and compiler.", "Kotlin 2.2.10", "Apache License 2.0", "https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt"),
    OpenSourceCredit("Ktor", "HTTP networking client.", "Ktor 3.2.1", "Apache License 2.0", "https://github.com/ktorio/ktor/blob/main/LICENSE"),
    OpenSourceCredit("Coil", "Image loading for Android and Compose.", "Coil 2.7.0", "Apache License 2.0", "https://github.com/coil-kt/coil/blob/main/README.md#license"),
    OpenSourceCredit("Supabase Kotlin", "Authentication, database and storage client SDK.", "Supabase BOM 3.2.0", "MIT License", "https://github.com/supabase/supabase-kt/blob/master/LICENSE")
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
        "Product information, studio credits and official resources",
        Icons.Filled.Help,
        emptyList()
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
            if (section.title == "Help & About") {
                LinkTubeAboutPage(
                    appVersion = BuildConfig.VERSION_NAME,
                    onOpenUrl = { url -> runCatching { uriHandler.openUri(url) } }
                )
            } else {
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
                Text("SETTINGS", color = muted, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp, modifier = Modifier.padding(start = 3.dp, top = 3.dp))
                section.entries.forEach { entry ->
                    val isAvailable = entry.status == "AVAILABLE"
                    val canOpen = entry.destination != null
                    Surface(
                        modifier = Modifier.fillMaxWidth().then(
                            if (canOpen) Modifier.clickable { openDestination(entry.destination) } else Modifier
                        ),
                        color = card,
                        shape = RoundedCornerShape(15.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline.copy(alpha = 0.65f))
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(entry.title, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(entry.description, color = muted, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                SettingsStatus(entry.status, available = isAvailable, accent = blue, muted = muted)
                                if (canOpen) Text("OPEN  ›", color = blue, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
                Surface(color = card, shape = RoundedCornerShape(14.dp)) {
                    Text(
                        "LinkTube does not show a switch for a feature until its behaviour is connected. This keeps settings honest and prevents controls that appear to work but do nothing.",
                        color = muted, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.fillMaxWidth().padding(13.dp)
                    )
                }
            }
        }

        Text("LinkTube  •  Settings", Modifier.fillMaxWidth().padding(vertical = 7.dp), color = muted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}


@Composable
private fun LinkTubeAboutPage(appVersion: String, onOpenUrl: (String) -> Unit) {
    val ink = LinkTubeAppTheme.text
    val muted = LinkTubeAppTheme.mutedText
    val card = LinkTubeAppTheme.surfaceElevated
    val outline = LinkTubeAppTheme.outline

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            modifier = Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF101B2B), Color(0xFF173A5D), Color(0xFF10263D))))
                .padding(19.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.linktube_official_logo),
                        contentDescription = "Official LinkTube logo",
                        modifier = Modifier.width(176.dp).height(52.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.weight(1f))
                    Surface(color = Color.White.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                        Text("V$appVersion", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.16f)))
                Text("A ZGENE NETWORK STUDIO PRODUCT", color = Color(0xFF9EC5E8), fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.25.sp)
                Text("Video discovery,\nwith creators at the centre.", color = Color.White,
                    fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text("An independent creator-focused platform built to bring YouTube videos, Shorts and creator experiences together.",
                    color = Color(0xFFD4E0ED), fontSize = 11.sp, lineHeight = 17.sp)
            }
        }
        AboutNarrativeCard(
            "THE PRODUCT", "About LinkTube",
            "LinkTube is an independent, creator-focused video discovery app developed by Zgene Network Studio. It brings YouTube videos and Shorts together with creator profiles, subscriptions, playlists and creator tools in one connected experience. Our aim is to make discovering content and following the work of creators feel clear, useful and connected.",
            "LinkTube is an independent product. It is not owned, operated, sponsored or endorsed by YouTube or Google.",
            card, ink, muted, Color(0xFFED3044)
        )
        AboutNarrativeCard(
            "THE STUDIO", "Zgene Network Studio",
            "Zgene Network Studio is an independent creative technology and development studio building applications, games, animation and digital experiences. We are a small, focused team working across product design, engineering and visual craft. We take ideas from concept through experimentation and iteration, with the aim of making products that are useful, engaging and distinctive.",
            "Small team. Distinctive work. Built with curiosity, care and continuous learning.",
            card, ink, muted, Color(0xFF2674E8)
        )
        AboutCreditsCard(card, ink, muted, outline)
        AboutCopyrightCard(card, ink, muted, outline, onOpenUrl)
        OpenSourceAcknowledgementsCard(card, ink, muted, outline, onOpenUrl)
        aboutWebGroups.forEach { group ->
            AboutWebGroupCard(group, card, ink, muted, outline, onOpenUrl)
        }
        Text("© 2027 Zgene Network Studio. All rights reserved.",
            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
            color = muted, fontSize = 10.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun AboutNarrativeCard(
    eyebrow: String, title: String, body: String, note: String,
    card: Color, ink: Color, muted: Color, accent: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, LinkTubeAppTheme.outline.copy(alpha = 0.65f))
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(eyebrow, color = accent, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
            Text(title, color = ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text(body, color = muted, fontSize = 11.sp, lineHeight = 18.sp)
            Box(Modifier.fillMaxWidth().height(1.dp).background(LinkTubeAppTheme.outline.copy(alpha = 0.7f)))
            Text(note, color = ink, fontSize = 10.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AboutCreditsCard(card: Color, ink: Color, muted: Color, outline: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, outline.copy(alpha = 0.65f))
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("CREATORS & OWNERSHIP", color = Color(0xFF2674E8), fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
            Text("Created and developed by Zgene Network Studio", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Product direction, application design and development are led by Zgene Network Studio. LinkTube is developed as an original, independent studio product.",
                color = muted, fontSize = 11.sp, lineHeight = 17.sp)
            Box(Modifier.fillMaxWidth().height(1.dp).background(outline.copy(alpha = 0.7f)))
            Text("Creator content remains creator-owned", color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("Creators retain the rights they hold in their videos, Shorts, names and submitted materials. Linking to creator content does not transfer ownership of that content to LinkTube.",
                color = muted, fontSize = 11.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun AboutCopyrightCard(
    card: Color, ink: Color, muted: Color, outline: Color, onOpenUrl: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, outline.copy(alpha = 0.65f))
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("INTELLECTUAL PROPERTY", color = Color(0xFFED3044), fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
            Text("Copyright & trademarks", color = ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("© 2027 Zgene Network Studio. All rights reserved. The LinkTube name, official logo, original artwork, application interface, software and other original LinkTube materials are owned by Zgene Network Studio or used under licence. They may not be copied, republished, redistributed or used commercially without permission, except where permitted by law.",
                color = muted, fontSize = 11.sp, lineHeight = 18.sp)
            Text("YouTube, Google and other third-party names, logos and content remain the property of their respective owners. Their appearance in LinkTube does not imply a partnership or endorsement.",
                color = muted, fontSize = 11.sp, lineHeight = 18.sp)
            AboutActionRow("Copyright & takedown policy", "Submit an intellectual-property notice or read the process.",
                "VIEW POLICY", { onOpenUrl("https://mehtab-indie-developer.github.io/linktube-copyright-takedown/") }, ink, muted)
            AboutActionRow("Third-party platform disclaimer", "Read LinkTube's independent-platform notice.",
                "VIEW NOTICE", { onOpenUrl("https://mehtab-indie-developer.github.io/linktube-disclaimer/") }, ink, muted)
        }
    }
}

@Composable
private fun OpenSourceAcknowledgementsCard(
    card: Color, ink: Color, muted: Color, outline: Color, onOpenUrl: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, outline.copy(alpha = 0.65f))
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("THIRD-PARTY SOFTWARE", color = Color(0xFF2674E8), fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.1.sp)
            Text("Open-source acknowledgements", color = ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
            Text("LinkTube uses the open-source components listed below. Each component remains the property of its respective authors and is provided under its own licence.",
                color = muted, fontSize = 11.sp, lineHeight = 17.sp)
            openSourceCredits.forEachIndexed { index, credit ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(outline.copy(alpha = 0.7f)))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).clickable { onOpenUrl(credit.url) }.padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(credit.name, color = ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(credit.licence, color = Color(0xFF2674E8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(credit.purpose, color = muted, fontSize = 10.sp, lineHeight = 15.sp)
                    Text(credit.version + "  ·  View licence ↗", color = muted, fontSize = 9.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(outline.copy(alpha = 0.7f)))
            Text("This is a selected list of direct app dependencies from the Android build configuration. Transitive packages may carry additional notices and licence terms.",
                color = muted, fontSize = 10.sp, lineHeight = 15.sp)
            Text("THIRD-PARTY SDK NOTICE", color = Color(0xFFED3044), fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 0.9.sp)
            Text("Google Mobile Ads SDK is a separate third-party SDK and is not listed as open-source software here. Its own Google terms apply.",
                color = muted, fontSize = 10.sp, lineHeight = 15.sp)
            AboutActionRow("Google Mobile Ads documentation", "SDK information and applicable Google terms.",
                "OPEN ↗", { onOpenUrl("https://developers.google.com/admob/android/quick-start") }, ink, muted)
        }
    }
}

@Composable
private fun AboutWebGroupCard(
    group: AboutWebGroup, card: Color, ink: Color, muted: Color, outline: Color, onOpenUrl: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = card),
        shape = RoundedCornerShape(19.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, outline.copy(alpha = 0.65f))
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(group.title, color = Color(0xFF2674E8), fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.05.sp)
            Text(group.subtitle, color = muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(bottom = 5.dp))
            group.links.forEachIndexed { index, link ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(outline.copy(alpha = 0.7f)))
                AboutActionRow(link.title, link.description, "OPEN ↗", { onOpenUrl(link.url) }, ink, muted)
            }
        }
    }
}

@Composable
private fun AboutActionRow(
    title: String, description: String, trailing: String, onClick: () -> Unit, ink: Color, muted: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(description, color = muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
        Text(trailing, color = Color(0xFF2674E8), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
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
