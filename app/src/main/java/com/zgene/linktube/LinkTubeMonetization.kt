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
import androidx.compose.ui.graphics.Brush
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
    val status: String, val description: String, val date: String,
    val sourceCurrency: String?, val payoutCurrency: String?, val fxRate: Double?,
    val conversionFeeAmount: Double?, val conversionFeeCurrency: String?,
    val conversionFeeBps: Int?, val convertedNetAmount: Double?, val conversionProvider: String?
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
    description = str("description"), date = str("occurred_at"),
    sourceCurrency = str("source_currency_code").takeIf { it.isNotBlank() },
    payoutCurrency = str("payout_currency_code").takeIf { it.isNotBlank() },
    fxRate = decimal("fx_rate"),
    conversionFeeAmount = decimal("conversion_fee_amount"),
    conversionFeeCurrency = str("conversion_fee_currency").takeIf { it.isNotBlank() },
    conversionFeeBps = if (this["conversion_fee_bps"] != null) long("conversion_fee_bps").toInt() else null,
    convertedNetAmount = decimal("converted_net_amount"),
    conversionProvider = str("conversion_provider").takeIf { it.isNotBlank() }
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
    NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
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
    var creatorAdSummary by remember { mutableStateOf<JsonObject?>(null) }
    var adminMarket by remember { mutableStateOf<JsonObject?>(null) }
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
        creatorAdSummary = runCatching {
            client.postgrest.rpc("get_my_linktube_creator_ad_format_summary")
                .decodeList<JsonObject>().firstOrNull()?.obj("summary")
        }.getOrNull()
        adminMarket = runCatching {
            client.postgrest.rpc("get_linktube_ad_market_admin_dashboard")
                .decodeList<JsonObject>().firstOrNull()?.obj("dashboard")
        }.getOrNull()
        if (adminMarket == null && page == "market") page = "overview"
        loading = false
    }

    LaunchedEffect(client) { load() }
    val pages = listOf(
        "overview" to "Overview", "content" to "Content", "ads" to "Ad formats",
        "earnings" to "Earnings", "rates" to "Rate details", "payouts" to "Payouts",
        "history" to "History"
    ) + if (adminMarket != null) listOf("market" to "Ad Market") else emptyList()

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
                    "overview" -> OverviewPage(loaded, creatorAdSummary)
                    "content" -> ContentPage(loaded)
                    "ads" -> AdFormatEarningsPage(creatorAdSummary)
                    "earnings" -> EarningsPage(loaded, creatorAdSummary)
                    "rates" -> RatesPage(creatorAdSummary)
                    "market" -> AdMarketAdminPage(adminMarket)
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
private fun OverviewPage(data: MonetizationData, adSummary: JsonObject?) {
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
                if (data.eligibility == "eligible") "ESTIMATED CREATOR EARNINGS · LAST 7 DAYS" else "CREATOR EARNINGS",
                color = Color.White.copy(alpha = 0.72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp
            )
            val formatRows = adSummary?.array("estimated_formats")?.mapNotNull { it as? JsonObject }.orEmpty()
            val pricedRows = formatRows.filter { it.decimal("estimated_creator_share_7d") != null }
            val estimateCurrency = pricedRows.firstOrNull()?.str("currency_code")?.ifBlank { "USD" } ?: "USD"
            val creatorEstimate = pricedRows.sumOf { it.decimal("estimated_creator_share_7d") ?: 0.0 }
            if (data.eligibility == "eligible" && pricedRows.isNotEmpty()) {
                Text(
                    monetizationMoney(creatorEstimate, estimateCurrency),
                    color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold
                )
                Text("Estimated creator share · Last 7 days · " + estimateCurrency, color = Color(0xFFC6D8F2), fontSize = 10.sp)
            } else if (data.eligibility == "eligible") {
                Text("Waiting for AdMob data", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                Text("Format-level estimates appear after the daily network report is connected.", color = Color(0xFFC6D8F2), fontSize = 10.sp)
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
    AdFormatSummarySection(adSummary)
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
private fun EarningsPage(data: MonetizationData, adSummary: JsonObject?) {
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
    Text("Estimated shared advertising by ad format", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    AdFormatSummarySection(adSummary)
    Notice(
        "Estimates are not payable balances",
        "Ad-format estimates use LinkTube-attributed ad impressions and the latest available AdMob network eCPM. Reported SDK values remain provisional until reconciled with Google.",
        Tone.Warning
    )
}

@Composable
private fun RatesPage(adSummary: JsonObject?) {
    Text("Rate details", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Daily AdMob reporting · separate rates by advertising format and country.", color = MonetizationMuted, fontSize = 11.sp)
    DynamicAdRateInfo(adSummary)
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
    Notice(
        "Source currency, conversion and fees",
        "AdMob earnings and the creator's 71% share are first recorded in the currency reported for LinkTube's AdMob publisher account. If a later creator payout uses another currency, the bank or payout provider may apply its actual exchange rate, currency-conversion fee, transfer fee or intermediary-bank charge. These costs are shown separately from the 71/29 revenue split using the actual payout confirmation. No exchange rate or fee is assumed in advance.",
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
        paid.forEach {
            SimpleRow(it.description.ifBlank { "Creator payout" }, it.status, monetizationMoney(it.amount, it.currency))
            PayoutConversionDetails(it)
        }
    }
}

@Composable
private fun PayoutConversionDetails(entry: MonetizationLedger) {
    val hasDetails = entry.sourceCurrency != null || entry.payoutCurrency != null ||
        entry.fxRate != null || entry.conversionFeeAmount != null ||
        entry.conversionFeeBps != null || entry.convertedNetAmount != null ||
        entry.conversionProvider != null
    if (!hasDetails) return

    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F8FC)),
        border = BorderStroke(1.dp, MonetizationLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("ACTUAL PAYOUT CONVERSION", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            if (entry.sourceCurrency != null || entry.payoutCurrency != null) {
                SimpleRow(
                    "Currency route",
                    (entry.sourceCurrency ?: entry.currency) + " → " + (entry.payoutCurrency ?: entry.currency),
                    entry.conversionProvider ?: "Recorded payout"
                )
            }
            if (entry.fxRate != null && entry.sourceCurrency != null && entry.payoutCurrency != null) {
                SimpleRow(
                    "Applied exchange rate",
                    "1 " + entry.sourceCurrency + " = " + String.format(Locale.US, "%.6f", entry.fxRate) + " " + entry.payoutCurrency,
                    "Actual transaction rate"
                )
            }
            if (entry.conversionFeeAmount != null) {
                val feeCurrency = entry.conversionFeeCurrency ?: entry.payoutCurrency ?: entry.currency
                SimpleRow("Conversion fee", "Provider-reported charge", monetizationMoney(entry.conversionFeeAmount, feeCurrency) + " " + feeCurrency)
            } else if (entry.conversionFeeBps != null) {
                SimpleRow("Conversion fee", "Recorded percentage", String.format(Locale.US, "%.2f%%", entry.conversionFeeBps / 100.0))
            }
            if (entry.convertedNetAmount != null) {
                val netCurrency = entry.payoutCurrency ?: entry.currency
                SimpleRow("Net after conversion", "After recorded conversion charges", monetizationMoney(entry.convertedNetAmount, netCurrency) + " " + netCurrency)
            }
        }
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
        PayoutConversionDetails(it)
    }
    if (data.actual.isNotEmpty()) {
        Text("SDK-reported ad value", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        data.actual.forEach {
            SimpleRow("Your reported ad share · ${it.currency}", "Last 30 days ${monetizationMoney(it.last30DaysCreatorShare, it.currency)}", monetizationMoney(it.creatorShare, it.currency))
        }
    }
}

private data class AdFormatStyle(
    val title: String,
    val icon: ImageVector,
    val colors: List<Color>,
    val activeInCurrentApp: Boolean
)

private fun adFormatStyle(format: String): AdFormatStyle = when (format.lowercase()) {
    "banner" -> AdFormatStyle("Banner", Icons.Filled.Slideshow, listOf(Color(0xFF62C7F4), Color(0xFF1555C8)), true)
    "native" -> AdFormatStyle("Native", Icons.Filled.BarChart, listOf(Color(0xFFB69BFF), Color(0xFF6040B5)), true)
    "interstitial" -> AdFormatStyle("Interstitial", Icons.Filled.ShowChart, listOf(Color(0xFFFFC36B), Color(0xFFB85B20)), true)
    "rewarded" -> AdFormatStyle("Rewarded", Icons.Filled.CheckCircle, listOf(Color(0xFF6BE0B3), Color(0xFF14795E)), true)
    "rewarded_interstitial" -> AdFormatStyle("Rewarded interstitial", Icons.Filled.CheckCircle, listOf(Color(0xFF6BCFCB), Color(0xFF176D78)), false)
    "app_open" -> AdFormatStyle("App Open", Icons.Filled.Slideshow, listOf(Color(0xFF90A8C8), Color(0xFF425B7C)), false)
    else -> AdFormatStyle("Other format", Icons.Filled.Info, listOf(Color(0xFF91A4B9), Color(0xFF53677D)), false)
}

@Composable
private fun AdFormatIcon(format: String, size: Int = 48) {
    val style = adFormatStyle(format)
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = Modifier.size(size.dp),
        shape = shape,
        color = style.colors.last(),
        shadowElevation = 13.dp,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.22f))
            )
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.linearGradient(
                    listOf(
                        style.colors.first().copy(alpha = 0.98f),
                        style.colors.first(),
                        style.colors.last(),
                        style.colors.last().copy(alpha = 0.98f)
                    )
                ),
                shape
            ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier.fillMaxWidth(0.78f).height((size * 0.18f).dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.66f), Color.White.copy(alpha = 0.16f), Color.Transparent)
                        ),
                        RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
                    )
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.26f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size * 0.25f, size * 0.12f),
                        radius = size * 1.15f
                    ),
                    shape
                )
            )
            Icon(
                style.icon,
                contentDescription = style.title,
                tint = Color.White,
                modifier = Modifier.size((size * 0.48f).dp)
            )
        }
    }
}

private fun monetizationCurrencyLabel(code: String): String {
    val symbol = runCatching { Currency.getInstance(code).getSymbol(Locale.getDefault()) }.getOrDefault(code)
    return symbol + "  " + code
}

@Composable
private fun AdFormatEarningsPage(summary: JsonObject?) {
    Text("Ad format earnings", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Each advertising format has its own network rate and calculation.", color = MonetizationMuted, fontSize = 11.sp)
    val eligibility = summary?.str("eligibility_status") ?: "not_reviewed"
    val estimated = summary?.array("estimated_formats")?.mapNotNull { it as? JsonObject }.orEmpty()
    val reported = summary?.array("reported_paid_formats")?.mapNotNull { it as? JsonObject }.orEmpty()

    if (eligibility != "eligible") {
        Notice(
            "Eligibility review required",
            "Your ad-format performance can be tracked, but estimated creator earnings activate only after LinkTube approves your account.",
            Tone.Info
        )
    }

    val formats = listOf("banner", "native", "interstitial", "rewarded", "rewarded_interstitial", "app_open")
    formats.forEach { format ->
        val estimate = estimated.firstOrNull { it.str("ad_format") == format }
        val actuals = reported.filter { it.str("ad_format") == format }
        val style = adFormatStyle(format)
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
            border = BorderStroke(1.dp, MonetizationLine)
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdFormatIcon(format, 46)
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(style.title, color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (style.activeInCurrentApp) "Integrated in current app build" else "Not confirmed as active in current app build",
                            color = MonetizationMuted,
                            fontSize = 9.sp
                        )
                    }
                    if (style.activeInCurrentApp) {
                        Surface(color = Color(0xFFE8F7F0), shape = RoundedCornerShape(20.dp)) {
                            Text("In app", color = MonetizationGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    } else {
                        Surface(color = Color(0xFFF0F3F7), shape = RoundedCornerShape(20.dp)) {
                            Text("Pending", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
                HorizontalDivider(color = MonetizationLine)
                if (estimate != null) {
                    val currency = estimate.str("currency_code").ifBlank { "USD" }
                    val creatorEstimate = estimate.decimal("estimated_creator_share_7d")
                    Text("ESTIMATED CREATOR SHARE · 7 DAYS", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(
                        creatorEstimate?.let { monetizationMoney(it, currency) } ?: "Waiting for eligibility",
                        color = MonetizationGreen, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("NETWORK eCPM", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(
                                estimate.decimal("network_ecpm_7d")?.let { monetizationMoney(it, currency) } ?: "No report",
                                color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("AdMob currency: " + monetizationCurrencyLabel(currency) + " · Report through " + estimate.str("latest_report_date").ifBlank { "not available" },
                        color = MonetizationMuted, fontSize = 8.sp)
                } else {
                    EmptyCard("Daily rate not available yet", "The format will appear here when AdMob supplies report data and LinkTube has attributed ad impressions.")
                }
                actuals.forEach { actual ->
                    val currency = actual.str("currency_code").ifBlank { "USD" }
                    SimpleRow(
                        "SDK-reported creator share · " + currency,
                        actual.long("paid_event_count_30d").toString() + " paid callbacks · last 30 days",
                        monetizationMoney(actual.decimal("creator_reported_30d") ?: 0.0, currency)
                    )
                }
            }
        }
    }
    Notice(
        "How the calculation works",
        "For each format, LinkTube uses the seven-day weighted AdMob impression RPM (eCPM) multiplied by LinkTube-attributed ad impressions, then applies the 71/29 split. These figures are estimates until reconciled with AdMob's finalized reports.",
        Tone.Info
    )
}

@Composable
private fun AdFormatSummarySection(summary: JsonObject?) {
    val rows = summary?.array("estimated_formats")?.mapNotNull { it as? JsonObject }.orEmpty()
    if (rows.isEmpty()) {
        EmptyCard("Ad-format market data pending", "Daily AdMob reports and LinkTube-attributed ad impressions will populate format-by-format estimates here.")
        return
    }
    Text("Estimated earnings by ad format", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    rows.forEach { row ->
        val format = row.str("ad_format")
        val currency = row.str("currency_code").ifBlank { "USD" }
        Row(verticalAlignment = Alignment.CenterVertically) {
            AdFormatIcon(format, 36)
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(adFormatStyle(format).title, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(monetizationCurrencyLabel(currency) + " · 7-day estimate", color = MonetizationMuted, fontSize = 8.sp)
            }
            Text(
                row.decimal("estimated_creator_share_7d")?.let { monetizationMoney(it, currency) } ?: "—",
                color = MonetizationGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DynamicAdRateInfo(summary: JsonObject?) {
    Text("Daily network-driven rates", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    Text(
        "The old fixed ₹10–₹50 per-view range has been retired. LinkTube now reads AdMob's report currency and calculates a separate weighted eCPM for every ad format and country.",
        color = MonetizationMuted, fontSize = 10.sp, lineHeight = 15.sp
    )
    AdFormatSummarySection(summary)
    Notice(
        "Currency and conversion costs",
        "The AdMob report currency is retained as the source currency. Any later payout conversion uses the payout provider's actual FX rate and separately recorded conversion charges; no assumed fee is deducted.",
        Tone.Info
    )
}

@Composable
private fun AdMarketAdminPage(data: JsonObject?) {
    Text("Ad Market Intelligence", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    Text("Internal network reporting · format and country analysis", color = MonetizationMuted, fontSize = 10.sp)
    if (data == null) {
        EmptyCard("Administrator access required", "This internal market board is visible only to accounts with the trusted LinkTube admin role.")
        return
    }

    val sync = data.obj("last_sync")
    val status = sync?.str("status").orEmpty()
    val accountCurrency = data.str("account_currency").ifBlank { sync?.str("account_currency").orEmpty() }
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF122B4D))
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ShowChart, null, tint = Color(0xFF9FD8FF), modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("DAILY ADMOB NETWORK FEED", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                if (accountCurrency.isBlank()) "Account currency awaiting first report" else "Source currency · " + monetizationCurrencyLabel(accountCurrency),
                color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold
            )
            Text(
                "Last sync: " + (sync?.str("finished_at")?.replace("T", " ")?.take(16) ?: "No successful report yet"),
                color = Color(0xFFC6D8F2), fontSize = 9.sp
            )
            Text(
                "Status: " + if (status.isBlank()) "Waiting for first run" else status.replace('_', ' '),
                color = if (status == "success") Color(0xFF8BE0BA) else Color(0xFFFFD18B),
                fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
            sync?.str("error_message")?.takeIf { it.isNotBlank() }?.let {
                Text(it, color = Color(0xFFFFD18B), fontSize = 9.sp, lineHeight = 13.sp)
            }
        }
    }

    val formats = data.array("formats").mapNotNull { it as? JsonObject }
    Text("Advertising formats", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    if (formats.isEmpty()) {
        EmptyCard("Waiting for AdMob report data", "The daily sync is scheduled. Add the AdMob OAuth credentials to Supabase Vault to start importing actual network reports.")
    } else formats.forEach { row ->
        val format = row.str("ad_format")
        val currency = row.str("currency_code").ifBlank { accountCurrency.ifBlank { "USD" } }
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(15.dp),
            colors = CardDefaults.cardColors(containerColor = MonetizationSurface),
            border = BorderStroke(1.dp, MonetizationLine)
        ) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdFormatIcon(format, 42)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(adFormatStyle(format).title, color = MonetizationInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(monetizationCurrencyLabel(currency), color = MonetizationMuted, fontSize = 9.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("7-DAY eCPM", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(row.decimal("ecpm_7d")?.let { monetizationMoney(it, currency) } ?: "—",
                            color = MonetizationBlue, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                HorizontalDivider(color = MonetizationLine)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("7-DAY REVENUE", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(monetizationMoney(row.decimal("earnings_7d") ?: 0.0, currency), color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("IMPRESSIONS", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(monetizationCount(row.long("impressions_7d")), color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("30-DAY eCPM", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text(row.decimal("ecpm_30d")?.let { monetizationMoney(it, currency) } ?: "—", color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("Latest report date: " + row.str("latest_report_date").ifBlank { "—" }, color = MonetizationMuted, fontSize = 8.sp)
            }
        }
    }

    val countries = data.array("countries").mapNotNull { it as? JsonObject }
    Text("Country performance · 7 days", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    if (countries.isEmpty()) {
        Text("Country breakdown will appear with the first AdMob report.", color = MonetizationMuted, fontSize = 9.sp)
    } else countries.take(30).forEach { row ->
        val currency = row.str("currency_code").ifBlank { accountCurrency.ifBlank { "USD" } }
        SimpleRow(
            row.str("country_code") + " · " + adFormatStyle(row.str("ad_format")).title,
            monetizationCount(row.long("impressions_7d")) + " impressions · " + monetizationMoney(row.decimal("earnings_7d") ?: 0.0, currency),
            row.decimal("ecpm_7d")?.let { monetizationMoney(it, currency) } ?: "—"
        )
    }

    Text("Currency conversion and fees", color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    val feeRules = data.array("conversion_rules").mapNotNull { it as? JsonObject }
    if (feeRules.isEmpty()) {
        Notice(
            "No conversion fee has been assumed",
            "AdMob earnings stay in the account's reporting currency. When creator payouts use another currency, record the payout provider's actual exchange rate, conversion fee and fee currency. Do not apply a made-up fixed percentage.",
            Tone.Info
        )
    } else feeRules.forEach { rule ->
        val fee = rule.decimal("conversion_fee_bps")
        SimpleRow(
            rule.str("source_currency") + " → " + rule.str("payout_currency"),
            (rule.str("provider_name").ifBlank { "Payout provider" }) + " · fee bearer: " + rule.str("fee_bearer"),
            fee?.let { String.format(Locale.US, "%.2f%%", it / 100.0) } ?: "Provider actual fee"
        )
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
