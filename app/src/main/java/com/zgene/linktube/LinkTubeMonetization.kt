package com.zgene.linktube

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

private val MonetizationInk = Color(0xFF15243A)
private val MonetizationMuted = Color(0xFF718096)
private val MonetizationBlue = Color(0xFF185ADB)
private val MonetizationGreen = Color(0xFF16845B)
private val MonetizationSurface = Color.White
private val MonetizationCanvas = Color(0xFFF4F7FB)
private val MonetizationLine = Color(0xFFE4EAF2)

private data class MonetizationRate(
    val currency: String, val baseViews: Int, val grossMin: Double, val grossMax: Double,
    val creatorShare: Int, val platformShare: Int, val version: Long, val name: String
)
private data class MonetizationContent(
    val id: String, val title: String, val type: String, val category: String,
    val views: Long, val likes: Long, val likesPerThousand: Double,
    val creatorMin: Double?, val creatorMax: Double?, val currency: String
)
private data class MonetizationActual(
    val currency: String, val gross: Double, val creatorShare: Double,
    val platformShare: Double, val last30DaysCreatorShare: Double, val paidEvents: Long
)
private data class MonetizationLedger(
    val id: String, val type: String, val amount: Double, val currency: String,
    val status: String, val description: String, val date: String
)
private data class MonetizationData(
    val eligibility: String, val reason: String?, val rate: MonetizationRate?,
    val published: Long, val videos: Long, val shorts: Long, val views: Long, val likes: Long,
    val estimateMin: Double?, val estimateMax: Double?,
    val content: List<MonetizationContent>, val actual: List<MonetizationActual>,
    val ledger: List<MonetizationLedger>
)

private fun JsonObject.obj(key: String) = this[key] as? JsonObject
private fun JsonObject.array(key: String) = this[key] as? JsonArray ?: JsonArray(emptyList())
private fun JsonObject.str(key: String) = this[key]?.jsonPrimitive?.contentOrNull.orEmpty()
private fun JsonObject.long(key: String): Long {
    val p = this[key]?.jsonPrimitive ?: return 0L
    return p.longOrNull ?: p.intOrNull?.toLong() ?: 0L
}
private fun JsonObject.decimal(key: String) = this[key]?.jsonPrimitive?.doubleOrNull

private fun JsonObject.toRate() = MonetizationRate(
    currency = str("currency_code").ifBlank { "INR" },
    baseViews = long("base_views_per_unit").toInt().coerceAtLeast(1),
    grossMin = decimal("base_gross_min_per_unit") ?: 0.0,
    grossMax = decimal("base_gross_max_per_unit") ?: 0.0,
    creatorShare = (long("creator_share_bps") / 100).toInt(),
    platformShare = (long("platform_share_bps") / 100).toInt(),
    version = long("version_number"),
    name = str("rate_name")
)
private fun JsonObject.toContent() = MonetizationContent(
    id = str("content_id"), title = str("title"), type = str("content_type"),
    category = str("category").ifBlank { "Other" }, views = long("view_count"),
    likes = long("like_count"), likesPerThousand = decimal("likes_per_1000_views") ?: 0.0,
    creatorMin = decimal("creator_estimate_min"), creatorMax = decimal("creator_estimate_max"),
    currency = str("currency_code").ifBlank { "INR" }
)
private fun JsonObject.toActual() = MonetizationActual(
    currency = str("currency_code").ifBlank { "USD" },
    gross = decimal("gross_reported_revenue") ?: 0.0,
    creatorShare = decimal("creator_share_revenue") ?: 0.0,
    platformShare = decimal("linktube_share_revenue") ?: 0.0,
    last30DaysCreatorShare = decimal("last_30_days_creator_share") ?: 0.0,
    paidEvents = long("paid_event_count")
)
private fun JsonObject.toLedger() = MonetizationLedger(
    id = str("id"), type = str("event_type"), amount = decimal("amount") ?: 0.0,
    currency = str("currency_code").ifBlank { "INR" }, status = str("status"),
    description = str("description"), date = str("occurred_at")
)
private fun JsonObject.toDashboard(): MonetizationData {
    val totals = obj("totals") ?: JsonObject(emptyMap())
    return MonetizationData(
        eligibility = str("eligibility_status").ifBlank { "not_reviewed" },
        reason = str("eligibility_reason").takeIf { it.isNotBlank() },
        rate = obj("rate")?.toRate(),
        published = totals.long("published_content_count"),
        videos = totals.long("video_count"), shorts = totals.long("short_count"),
        views = totals.long("view_count"), likes = totals.long("like_count"),
        estimateMin = totals.decimal("estimated_creator_min"),
        estimateMax = totals.decimal("estimated_creator_max"),
        content = array("content").mapNotNull { it as? JsonObject }.map { it.toContent() },
        actual = array("actual_ad_revenue").mapNotNull { it as? JsonObject }.map { it.toActual() },
        ledger = array("ledger").mapNotNull { it as? JsonObject }.map { it.toLedger() }
    )
}

private fun monetizationMoney(amount: Double, code: String): String = runCatching {
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        currency = Currency.getInstance(code)
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(amount)
}.getOrElse { String.format(Locale.US, "%s %.2f", code, amount) }

private fun monetizationCount(value: Long): String = when {
    value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 10_000 -> String.format(Locale.US, "%.0fK", value / 1_000.0)
    value >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> value.toString()
}

@Composable
internal fun LinkTubeCreatorEarningsDashboard(client: SupabaseClient, onBack: () -> Unit) {
    var data by remember { mutableStateOf<MonetizationData?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var page by remember { mutableStateOf("overview") }
    val scope = rememberCoroutineScope()

    suspend fun load() {
        loading = true
        loadError = null
        runCatching {
            val row = client.postgrest.rpc("get_my_linktube_monetization_dashboard")
                .decodeList<JsonObject>().firstOrNull()
                ?: error("The monetization service returned no data.")
            (row["dashboard"] as? JsonObject)
                ?.toDashboard()
                ?: error("The monetization response was incomplete.")
        }.onSuccess { data = it }
            .onFailure { loadError = it.message?.take(220) ?: "Could not load monetization data." }
        loading = false
    }

    LaunchedEffect(client) { load() }
    val pages = listOf(
        "overview" to "Overview", "content" to "Content", "earnings" to "Earnings",
        "rates" to "Rate details", "payouts" to "Payouts", "history" to "History"
    )

    Column(Modifier.fillMaxSize().background(MonetizationCanvas)) {
        Surface(color = MonetizationSurface, shadowElevation = 2.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = MonetizationInk)
                }
                Column(Modifier.weight(1f)) {
                    Text("Creator Monetization", color = MonetizationInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Earnings and performance centre", color = MonetizationMuted, fontSize = 10.sp)
                }
                IconButton(onClick = { scope.launch { load() } }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh data", tint = MonetizationBlue)
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().background(MonetizationSurface)
                .horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            pages.forEach { (key, label) ->
                FilterChip(
                    selected = page == key,
                    onClick = { page = key },
                    label = { Text(label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MonetizationBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (loading && data == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = MonetizationBlue)
                    Text("Loading your earnings data", color = MonetizationMuted, fontSize = 12.sp)
                }
            }
        } else if (data == null) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MonetizationBlue, modifier = Modifier.size(38.dp))
                Text("Monetization data unavailable", color = MonetizationInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(loadError.orEmpty(), color = MonetizationMuted, fontSize = 11.sp)
                Button(onClick = { scope.launch { load() } }, colors = ButtonDefaults.buttonColors(containerColor = MonetizationBlue)) {
                    Text("Retry")
                }
            }
        } else {
            val loaded = data!!
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (loadError != null) Notice("Refresh incomplete", loadError.orEmpty(), Tone.Warning)
                when (page) {
                    "overview" -> OverviewPage(loaded)
                    "content" -> ContentPage(loaded)
                    "earnings" -> EarningsPage(loaded)
                    "rates" -> RatesPage(loaded)
                    "payouts" -> PayoutsPage(loaded)
                    "history" -> HistoryPage(loaded)
                }
                Text(
                    if (loading) "Refreshing account data…" else "Synced from LinkTube monetization records",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    color = MonetizationMuted,
                    fontSize = 9.sp
                )
            }
        }
    }
}

private enum class Tone { Info, Success, Warning }

@Composable
private fun Notice(title: String, message: String, tone: Tone) {
    val accent = when (tone) {
        Tone.Info -> MonetizationBlue
        Tone.Success -> MonetizationGreen
        Tone.Warning -> Color(0xFF95640C)
    }
    val bg = when (tone) {
        Tone.Info -> Color(0xFFEAF1FF)
        Tone.Success -> Color(0xFFE8F7F0)
        Tone.Warning -> Color(0xFFFFF5E3)
    }
    Surface(color = bg, shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Info, null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(message, color = MonetizationInk, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
    }
}

@Composable
private fun EligibilityNotice(data: MonetizationData) {
    val (title, body, tone) = when (data.eligibility) {
        "eligible" -> Triple(
            "Monetization enabled",
            "Your account is approved. Eligible public videos and Shorts are included in the current market estimate.",
            Tone.Success
        )
        "paused" -> Triple("Monetization paused", data.reason ?: "Your account is temporarily not earning estimates. Contact LinkTube support for details.", Tone.Warning)
        "rejected" -> Triple("Not approved for monetization", data.reason ?: "Your account is not eligible at this time.", Tone.Warning)
        else -> Triple(
            "Eligibility review required",
            data.reason ?: "Your account has not yet been approved. Performance remains visible; estimated creator earnings activate only after LinkTube approves your account.",
            Tone.Info
        )
    }
    Notice(title, body, tone)
}

@Composable
private fun OverviewPage(data: MonetizationData) {
    Text("Overview", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Your creator performance and earnings at a glance.", color = MonetizationMuted, fontSize = 11.sp)
    EligibilityNotice(data)
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF122B4D))
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(
                if (data.eligibility == "eligible") "ESTIMATED CREATOR EARNINGS · LIFETIME" else "CREATOR EARNINGS",
                color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp
            )
            if (data.eligibility == "eligible" && data.estimateMin != null && data.estimateMax != null && data.rate != null) {
                Text(
                    "${monetizationMoney(data.estimateMin, data.rate.currency)} – ${monetizationMoney(data.estimateMax, data.rate.currency)}",
                    color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold
                )
                Text("Estimated creator share · Subject to market adjustments", color = Color(0xFFC6D8F2), fontSize = 10.sp)
            } else {
                Text("Not active yet", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
                Text("Estimated earnings appear after eligibility approval.", color = Color(0xFFC6D8F2), fontSize = 10.sp)
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                Column {
                    Text("CREATOR SHARE", color = Color(0xFFC6D8F2), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("${data.rate?.creatorShare ?: 71}%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("LINKTUBE SHARE", color = Color(0xFFC6D8F2), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("${data.rate?.platformShare ?: 29}%", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        MetricCard(Modifier.weight(1f), "Tracked video views", monetizationCount(data.views), Icons.Filled.ShowChart)
        MetricCard(Modifier.weight(1f), "Likes", monetizationCount(data.likes), Icons.Filled.CheckCircle)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        MetricCard(Modifier.weight(1f), "Published videos", data.videos.toString(), Icons.Filled.Slideshow)
        MetricCard(Modifier.weight(1f), "Published Shorts", data.shorts.toString(), Icons.Filled.BarChart)
    }
    Text("Reported advertising value", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    if (data.actual.isEmpty()) {
        EmptyCard("No SDK-reported ad value yet", "AdMob paid-event values attributed to your public content will appear here.")
    } else data.actual.forEach {
        SimpleRow("Your reported ad share · ${it.currency}", "${it.paidEvents} SDK paid events · Last 30 days ${monetizationMoney(it.last30DaysCreatorShare, it.currency)}", monetizationMoney(it.creatorShare, it.currency))
    }
    data.rate?.let {
        SimpleRow(
            "Current market estimate",
            "Gross range per ${monetizationCount(it.baseViews.toLong())} eligible views",
            "${monetizationMoney(it.grossMin, it.currency)} – ${monetizationMoney(it.grossMax, it.currency)}"
        )
    }
}

@Composable
private fun ContentPage(data: MonetizationData) {
    Text("Content earnings", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Performance and estimated creator share for each public video and Short.", color = MonetizationMuted, fontSize = 11.sp)
    EligibilityNotice(data)
    if (data.content.isEmpty()) {
        EmptyCard("No published content found", "Your public LinkTube videos and Shorts will appear here after publishing.")
    } else data.content.forEach { item ->
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
            border = BorderStroke(1.dp, MonetizationLine)
        ) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (item.type == "shot") Color(0xFFFFF0F0) else Color(0xFFEAF1FF),
                        shape = RoundedCornerShape(7.dp)
                    ) {
                        Text(
                            if (item.type == "shot") "SHORT" else "VIDEO",
                            color = if (item.type == "shot") Color(0xFFB72C43) else MonetizationBlue,
                            fontSize = 8.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(item.category, color = MonetizationMuted, fontSize = 9.sp)
                    Spacer(Modifier.weight(1f))
                    Text("Public", color = MonetizationGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Text(item.title, color = MonetizationInk, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("${monetizationCount(item.views)} views", color = MonetizationMuted, fontSize = 10.sp)
                    Text("${monetizationCount(item.likes)} likes", color = MonetizationMuted, fontSize = 10.sp)
                }
                HorizontalDivider(color = MonetizationLine)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("ESTIMATED CREATOR SHARE", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        val amount = if (item.creatorMin != null && item.creatorMax != null) {
                            "${monetizationMoney(item.creatorMin, item.currency)} – ${monetizationMoney(item.creatorMax, item.currency)}"
                        } else "Available after approval"
                        Text(amount, color = if (item.creatorMin != null) MonetizationGreen else MonetizationMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Filled.ChevronRight, null, tint = MonetizationMuted)
                }
            }
        }
    }
}

@Composable
private fun EarningsPage(data: MonetizationData) {
    Text("Earnings details", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Actual SDK-reported ad value and estimated shared advertising are kept separate.", color = MonetizationMuted, fontSize = 11.sp)
    EligibilityNotice(data)
    Text("Actual reported ad value", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    if (data.actual.isEmpty()) {
        EmptyCard("No paid ad events recorded", "This section is populated from AdMob paid-event values, not calculated from video views.")
    } else data.actual.forEach {
        SimpleRow("Gross ad value · ${it.currency}", "${it.paidEvents} SDK paid events", monetizationMoney(it.gross, it.currency))
        SimpleRow("Creator share", "Based on the split snapshotted when each paid event was recorded", monetizationMoney(it.creatorShare, it.currency))
        SimpleRow("LinkTube share", "Platform portion of those paid events", monetizationMoney(it.platformShare, it.currency))
    }
    Text("Estimated shared advertising", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    if (data.eligibility != "eligible" || data.estimateMin == null || data.estimateMax == null || data.rate == null) {
        EmptyCard("Estimate not activated", "Estimated banner, interstitial and native revenue is available only to approved creators.")
    } else {
        SimpleRow("Creator estimate", "Your ${data.rate.creatorShare}% share of gross market estimate", "${monetizationMoney(data.estimateMin, data.rate.currency)} – ${monetizationMoney(data.estimateMax, data.rate.currency)}")
        SimpleRow("LinkTube share", "${data.rate.platformShare}% of gross estimate", "${monetizationMoney(data.estimateMin * data.rate.platformShare / data.rate.creatorShare, data.rate.currency)} – ${monetizationMoney(data.estimateMax * data.rate.platformShare / data.rate.creatorShare, data.rate.currency)}")
    }
    Notice(
        "Estimates are not payable balances",
        "Market estimates can change when LinkTube updates its rate schedule. Final accounting may include invalid-activity checks and adjustments.",
        Tone.Warning
    )
}

@Composable
private fun RatesPage(data: MonetizationData) {
    Text("Rate details", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("The active market estimate used for eligible content.", color = MonetizationMuted, fontSize = 11.sp)
    val rate = data.rate
    if (rate == null) {
        EmptyCard("Market rate not configured", "LinkTube has not published an active rate schedule.")
        return
    }
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
        border = BorderStroke(1.dp, MonetizationLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("CURRENT GROSS MARKET RANGE", color = MonetizationMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("${monetizationMoney(rate.grossMin, rate.currency)} – ${monetizationMoney(rate.grossMax, rate.currency)}", color = MonetizationInk, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Per ${monetizationCount(rate.baseViews.toLong())} eligible views", color = MonetizationMuted, fontSize = 10.sp)
            HorizontalDivider(color = MonetizationLine)
            SimpleRow("Creator share", "Share of eligible gross estimate", "${rate.creatorShare}%")
            SimpleRow("LinkTube share", "Platform share of gross estimate", "${rate.platformShare}%")
            HorizontalDivider(color = MonetizationLine)
            Text("YOUR ESTIMATED SHARE PER ${monetizationCount(rate.baseViews.toLong())} VIEWS", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(
                "${monetizationMoney(rate.grossMin * rate.creatorShare / 100.0, rate.currency)} – ${monetizationMoney(rate.grossMax * rate.creatorShare / 100.0, rate.currency)}",
                color = MonetizationGreen, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold
            )
            Text("Rate schedule: ${rate.name} · Version ${rate.version}", color = MonetizationMuted, fontSize = 9.sp)
        }
    }
    Notice(
        "How estimates are calculated",
        "The current schedule uses the global market range for all topics. Topic-specific rates and like-engagement bonuses activate only when their thresholds are configured in an active rate version. Ad impression counts are used internally and are not shown here.",
        Tone.Info
    )
}

@Composable
private fun PayoutsPage(data: MonetizationData) {
    Text("Payouts", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Withdrawable funds are separate from estimated and reported ad values.", color = MonetizationMuted, fontSize = 11.sp)
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF122B4D))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("AVAILABLE TO WITHDRAW", color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("Not available yet", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text("Verified payout balance will appear after LinkTube's financial review and payout integration are active.", color = Color(0xFFC6D8F2), fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
    Notice(
        "Payout setup is not open yet",
        "No bank, wallet or tax details are collected here. Payment setup and withdrawals will be enabled after the secure provider and creator verification flow are connected.",
        Tone.Info
    )
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
        border = BorderStroke(1.dp, MonetizationLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CreditCard, null, tint = MonetizationBlue)
                Spacer(Modifier.width(8.dp))
                Text("Payment method", color = MonetizationInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Text("No payment method connected", color = MonetizationMuted, fontSize = 11.sp)
            OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                Text("Payment setup unavailable")
            }
        }
    }
    val paid = data.ledger.filter { it.type == "payout" && it.status == "paid" }
    if (paid.isNotEmpty()) {
        Text("Recorded payouts", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        paid.forEach { SimpleRow(it.description.ifBlank { "Creator payout" }, it.status, monetizationMoney(it.amount, it.currency)) }
    }
}

@Composable
private fun HistoryPage(data: MonetizationData) {
    Text("Earnings history", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Financial ledger entries and completed payout records.", color = MonetizationMuted, fontSize = 11.sp)
    if (data.ledger.isEmpty()) {
        EmptyCard("No ledger entries yet", "Verified revenue postings, approved adjustments and completed payouts will appear here when recorded.")
    } else data.ledger.forEach {
        SimpleRow(
            it.description.ifBlank { it.type.replace('_', ' ').replaceFirstChar { ch -> ch.uppercase() } },
            "${it.status.replace('_', ' ')} · ${it.date.take(10)}",
            monetizationMoney(it.amount, it.currency)
        )
    }
    if (data.actual.isNotEmpty()) {
        Text("SDK-reported ad value", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        data.actual.forEach {
            SimpleRow("Your reported ad share · ${it.currency}", "Last 30 days ${monetizationMoney(it.last30DaysCreatorShare, it.currency)}", monetizationMoney(it.creatorShare, it.currency))
        }
    }
}

@Composable
private fun MetricCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Card(
        modifier, shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
        border = BorderStroke(1.dp, MonetizationLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, null, tint = MonetizationBlue, modifier = Modifier.size(18.dp))
            Text(value, color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = MonetizationMuted, fontSize = 9.sp, lineHeight = 12.sp)
        }
    }
}

@Composable
private fun SimpleRow(title: String, subtitle: String, value: String) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
        border = BorderStroke(1.dp, MonetizationLine)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = MonetizationMuted, fontSize = 9.sp)
            }
            Spacer(Modifier.width(8.dp))
            Text(value, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyCard(title: String, message: String) {
    Card(
        Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
        border = BorderStroke(1.dp, MonetizationLine)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.Shield, null, tint = MonetizationBlue, modifier = Modifier.size(25.dp))
            Text(title, color = MonetizationInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(message, color = MonetizationMuted, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}
