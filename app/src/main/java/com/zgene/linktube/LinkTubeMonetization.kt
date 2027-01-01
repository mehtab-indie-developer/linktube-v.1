package com.zgene.linktube

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
        "overview" to "Overview",
        "content" to "Content",
        "ads" to "Ad formats",
        "earnings" to "Earnings",
        "rates" to "Rates",
        "payouts" to "Payouts",
        "history" to "History"
    ) + if (adminMarket != null) listOf("market" to "Ad Market") else emptyList()

    Column(Modifier.fillMaxSize().background(MonetizationCanvas)) {
        Surface(color = Color.White) {
            Column {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = MonetizationInk)
                    }
                    Spacer(Modifier.width(5.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text("LinkTube Studio", color = MonetizationInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("Monetization", color = MonetizationMuted, fontSize = 10.sp)
                    }
                    IconButton(onClick = { scope.launch { load() } }, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh data", tint = MonetizationInk)
                    }
                }
                HorizontalDivider(color = MonetizationLine)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        .padding(start = 10.dp, end = 10.dp, top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    pages.forEach { (key, label) ->
                        val selected = page == key
                        Column(
                            Modifier.clickable { page = key }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Text(
                                label,
                                color = if (selected) MonetizationInk else MonetizationMuted,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                            Box(
                                Modifier.width(if (selected) 28.dp else 12.dp)
                                    .height(2.dp)
                                    .background(
                                        if (selected) MonetizationBlue else Color.Transparent,
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }

        if (loading && data == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(color = MonetizationBlue, strokeWidth = 2.dp)
                    Text("Loading monetization", color = MonetizationMuted, fontSize = 12.sp)
                }
            }
        } else if (data == null) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MonetizationMuted, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(10.dp))
                Text("Monetization unavailable", color = MonetizationInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(loadError.orEmpty(), color = MonetizationMuted, fontSize = 11.sp)
                TextButton(onClick = { scope.launch { load() } }) { Text("Try again", color = MonetizationBlue) }
            }
        } else {
            val loaded = data!!
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 17.dp),
                verticalArrangement = Arrangement.spacedBy(17.dp)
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
                    if (loading) "Updating…" else "Data from LinkTube monetization records",
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 7.dp),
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
    StudioPageHeading("Overview", "Your monetization performance and revenue.")
    EligibilityNotice(data)

    val formatRows = adSummary?.array("estimated_formats")?.mapNotNull { it as? JsonObject }.orEmpty()
    val pricedRows = formatRows.filter { it.decimal("estimated_creator_share_7d") != null }
    val estimateCurrency = pricedRows.firstOrNull()?.str("currency_code")?.ifBlank { "USD" } ?: "USD"
    val creatorEstimate = pricedRows.sumOf { it.decimal("estimated_creator_share_7d") ?: 0.0 }

    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("ESTIMATED CREATOR REVENUE", color = MonetizationMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.45.sp)
            val headline = when {
                data.eligibility != "eligible" -> "Not active yet"
                pricedRows.isNotEmpty() -> monetizationMoney(creatorEstimate, estimateCurrency)
                else -> "Waiting for AdMob"
            }
            Text(headline, color = MonetizationInk, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text(
                when {
                    data.eligibility != "eligible" -> "Estimates activate after your account is approved."
                    pricedRows.isNotEmpty() -> "Estimated creator share · Last 7 days · " + estimateCurrency
                    else -> "Daily format estimates appear after the AdMob reporting feed is configured."
                },
                color = MonetizationMuted, fontSize = 10.sp
            )
            HorizontalDivider(color = MonetizationLine, modifier = Modifier.padding(vertical = 5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("YOUR SHARE", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text((data.rate?.creatorShare ?: 71).toString() + "%", color = MonetizationInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("LINKTUBE SHARE", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text((data.rate?.platformShare ?: 29).toString() + "%", color = MonetizationInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("RATE VERSION", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(data.rate?.version?.toString() ?: "—", color = MonetizationInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            StudioRevenueSplitBar(data.rate?.creatorShare ?: 71, data.rate?.platformShare ?: 29)
        }
    }

    StudioSectionHeading("Channel performance", "Lifetime activity on your public content")
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        MetricCard(Modifier.weight(1f), "Tracked views", monetizationCount(data.views), Icons.Filled.ShowChart)
        MetricCard(Modifier.weight(1f), "Likes", monetizationCount(data.likes), Icons.Filled.CheckCircle)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        MetricCard(Modifier.weight(1f), "Videos", data.videos.toString(), Icons.Filled.Slideshow)
        MetricCard(Modifier.weight(1f), "Shorts", data.shorts.toString(), Icons.Filled.BarChart)
    }

    StudioSectionHeading("Reported advertising value", "Paid-event values are separate from estimates.")
    if (data.actual.isEmpty()) {
        StudioEmptyState("No paid ad value recorded", "AdMob paid-event values attributed to your public content will appear here.")
    } else data.actual.forEach {
        SimpleRow(
            "Creator share · " + it.currency,
            "Last 30 days " + monetizationMoney(it.last30DaysCreatorShare, it.currency),
            monetizationMoney(it.creatorShare, it.currency)
        )
    }
    StudioSectionHeading("Estimated revenue by format", "Based on the latest available network report.")
    AdFormatSummarySection(adSummary)
}

@Composable
private fun ContentPage(data: MonetizationData) {
    StudioPageHeading("Content", "Performance and estimated creator share for each published video and Short.")
    EligibilityNotice(data)
    if (data.content.isEmpty()) {
        StudioEmptyState("No published content yet", "Your public videos and Shorts will appear here after publishing.")
        return
    }

    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CONTENT", Modifier.weight(1.45f), color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                Text("VIEWS", Modifier.weight(0.62f), color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                Text("LIKES", Modifier.weight(0.55f), color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = MonetizationLine)
            data.content.forEachIndexed { index, item ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1.45f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title.ifBlank { "Untitled content" }, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            (if (item.type == "shot" || item.type == "short") "Short" else "Video") + " · " + item.category,
                            color = MonetizationMuted, fontSize = 8.sp, maxLines = 1
                        )
                        if (item.creatorMin != null && item.creatorMax != null) {
                            Text(
                                monetizationMoney(item.creatorMin, item.currency) + " – " + monetizationMoney(item.creatorMax, item.currency),
                                color = MonetizationGreen, fontSize = 9.sp, fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text("Estimate after approval", color = MonetizationMuted, fontSize = 8.sp)
                        }
                    }
                    Text(monetizationCount(item.views), Modifier.weight(0.62f), color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    Text(monetizationCount(item.likes), Modifier.weight(0.55f), color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
                if (index < data.content.lastIndex) HorizontalDivider(color = MonetizationLine)
            }
        }
    }
}

@Composable
private fun EarningsPage(data: MonetizationData, adSummary: JsonObject?) {
    StudioPageHeading("Earnings", "Actual reported revenue and estimated revenue are shown separately.")
    EligibilityNotice(data)

    StudioSectionHeading("Actual AdMob paid events", "Provisional SDK values until they are reconciled with Google.")
    if (data.actual.isEmpty()) {
        StudioEmptyState("No paid events recorded", "Actual values appear when AdMob paid-event callbacks are attributed to your published content.")
    } else data.actual.forEach {
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("GROSS REPORTED VALUE", Modifier.weight(1f), color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(monetizationCurrencyLabel(it.currency), color = MonetizationMuted, fontSize = 9.sp)
                }
                Text(monetizationMoney(it.gross, it.currency), color = MonetizationInk, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = MonetizationLine)
                SimpleRow("Creator share", "71% share snapshotted at event time", monetizationMoney(it.creatorShare, it.currency))
                SimpleRow("LinkTube share", "29% platform share", monetizationMoney(it.platformShare, it.currency))
                Text(it.paidEvents.toString() + " paid callbacks · Last 30 days creator share " + monetizationMoney(it.last30DaysCreatorShare, it.currency),
                    color = MonetizationMuted, fontSize = 9.sp)
            }
        }
    }

    StudioSectionHeading("Estimated shared advertising", "Network-based estimates are not payable balances.")
    AdFormatSummarySection(adSummary)
    Notice(
        "Estimates are not payable balances",
        "Ad-format estimates use LinkTube-attributed ad impressions and the latest available AdMob network eCPM. Reported SDK values remain provisional until reconciled with Google.",
        Tone.Warning
    )
}

@Composable
private fun RatesPage(adSummary: JsonObject?) {
    StudioPageHeading("Rate details", "Daily AdMob network reporting, separated by format and country.")
    DynamicAdRateInfo(adSummary)
}

@Composable
private fun PayoutsPage(data: MonetizationData) {
    StudioPageHeading("Payouts", "Track completed payments and how currency conversion is applied.")
    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("PAYOUT STATUS", color = MonetizationMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text("Payouts are not open yet", color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Withdrawable balance and payment setup will appear after LinkTube's payout provider, financial review and creator verification are active.",
                color = MonetizationMuted, fontSize = 10.sp, lineHeight = 15.sp)
            Surface(color = Color(0xFFF1F4F8), shape = RoundedCornerShape(6.dp)) {
                Text("SETUP NOT AVAILABLE", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
            }
        }
    }

    StudioSectionHeading("Currency and conversion", "The AdMob account currency is the original revenue currency.")
    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            SimpleRow("Revenue source", "AdMob network reporting currency", "Original")
            SimpleRow("Creator revenue", "71% of eligible shared revenue", "71%")
            SimpleRow("Conversion rate", "Actual rate from payout confirmation", "Not assumed")
            SimpleRow("Additional fees", "Provider, transfer or intermediary bank fees", "Recorded")
            HorizontalDivider(color = MonetizationLine)
            Text(
                "Any payout to a different currency can involve an exchange-rate spread, conversion fee, transfer charge or intermediary-bank fee. These costs are separate from LinkTube's 71/29 revenue split and are displayed only when actual payout data is recorded.",
                color = MonetizationMuted, fontSize = 9.sp, lineHeight = 14.sp
            )
        }
    }

    val paid = data.ledger.filter { it.type == "payout" && it.status == "paid" }
    StudioSectionHeading("Completed payouts", "Confirmed payment records only.")
    if (paid.isEmpty()) {
        StudioEmptyState("No completed payouts", "Completed payouts and actual conversion charges will appear here when payment processing is enabled.")
    } else paid.forEach {
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                SimpleRow(it.description.ifBlank { "Creator payout" }, it.date.take(10) + " · " + it.status, monetizationMoney(it.amount, it.currency))
                PayoutConversionDetails(it)
            }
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

    Column(Modifier.fillMaxWidth().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        HorizontalDivider(color = MonetizationLine)
        Text("ACTUAL CONVERSION DETAILS", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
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
                "Actual rate"
            )
        }
        if (entry.conversionFeeAmount != null) {
            val feeCurrency = entry.conversionFeeCurrency ?: entry.payoutCurrency ?: entry.currency
            SimpleRow("Conversion fee", "Provider-reported charge", monetizationMoney(entry.conversionFeeAmount, feeCurrency))
        } else if (entry.conversionFeeBps != null) {
            SimpleRow("Conversion fee", "Recorded percentage", String.format(Locale.US, "%.2f%%", entry.conversionFeeBps / 100.0))
        }
        if (entry.convertedNetAmount != null) {
            val netCurrency = entry.payoutCurrency ?: entry.currency
            SimpleRow("Net after conversion", "After recorded conversion charges", monetizationMoney(entry.convertedNetAmount, netCurrency))
        }
    }
}

@Composable
private fun HistoryPage(data: MonetizationData) {
    StudioPageHeading("History", "Your monetization ledger and completed payout records.")
    if (data.ledger.isEmpty()) {
        StudioEmptyState("No earnings history yet", "Verified revenue postings, approved adjustments and completed payouts will appear here when recorded.")
    } else {
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth()) {
                data.ledger.forEachIndexed { index, entry ->
                    Column(Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    entry.description.ifBlank { entry.type.replace('_', ' ').replaceFirstChar { ch -> ch.uppercase() } },
                                    color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    entry.status.replace('_', ' ') + " · " + entry.date.take(10) + " · " + entry.currency,
                                    color = MonetizationMuted, fontSize = 8.sp
                                )
                            }
                            Text(
                                monetizationMoney(entry.amount, entry.currency),
                                color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold
                            )
                        }
                        PayoutConversionDetails(entry)
                    }
                    if (index < data.ledger.lastIndex) HorizontalDivider(color = MonetizationLine)
                }
            }
        }
    }

    if (data.actual.isNotEmpty()) {
        StudioSectionHeading("Reported AdMob values", "SDK paid-event reports grouped by currency.")
        data.actual.forEach {
            SimpleRow(
                "Creator share · " + it.currency,
                "Last 30 days " + monetizationMoney(it.last30DaysCreatorShare, it.currency),
                monetizationMoney(it.creatorShare, it.currency)
            )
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
private fun AdFormatIcon(format: String, size: Int = 38) {
    val style = adFormatStyle(format)
    Surface(
        modifier = Modifier.size(size.dp),
        shape = RoundedCornerShape(9.dp),
        color = style.colors.first().copy(alpha = 0.16f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                style.icon,
                contentDescription = style.title,
                tint = style.colors.last(),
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
    StudioPageHeading("Ad formats", "Separate performance and revenue estimates for each advertising format.")
    val eligibility = summary?.str("eligibility_status") ?: "not_reviewed"
    val estimated = summary?.array("estimated_formats")?.mapNotNull { it as? JsonObject }.orEmpty()
    val reported = summary?.array("reported_paid_formats")?.mapNotNull { it as? JsonObject }.orEmpty()

    if (eligibility != "eligible") {
        Notice(
            "Eligibility review required",
            "Your ad-format reporting can be tracked. Estimated creator earnings activate only after LinkTube approves your account.",
            Tone.Info
        )
    }

    val formats = listOf("banner", "native", "interstitial", "rewarded", "rewarded_interstitial", "app_open")
    formats.forEach { format ->
        val estimate = estimated.firstOrNull { it.str("ad_format") == format }
        val actuals = reported.filter { it.str("ad_format") == format }
        val style = adFormatStyle(format)
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AdFormatIcon(format, 36)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(style.title, color = MonetizationInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (style.activeInCurrentApp) "Integrated in current app" else "Not active in current app build",
                            color = MonetizationMuted, fontSize = 8.sp
                        )
                    }
                    Text(
                        if (style.activeInCurrentApp) "ACTIVE" else "PENDING",
                        color = if (style.activeInCurrentApp) MonetizationGreen else MonetizationMuted,
                        fontSize = 8.sp, fontWeight = FontWeight.Bold
                    )
                }
                HorizontalDivider(color = MonetizationLine)
                if (estimate != null) {
                    val currency = estimate.str("currency_code").ifBlank { "USD" }
                    val creatorEstimate = estimate.decimal("estimated_creator_share_7d")
                    Text("ESTIMATED CREATOR SHARE · 7 DAYS", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(
                        creatorEstimate?.let { monetizationMoney(it, currency) } ?: "Waiting for eligibility",
                        color = MonetizationInk, fontSize = 21.sp, fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("NETWORK eCPM", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(
                                estimate.decimal("network_ecpm_7d")?.let { monetizationMoney(it, currency) } ?: "No report",
                                color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("REPORT CURRENCY", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(monetizationCurrencyLabel(currency), color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Text("Report through " + estimate.str("latest_report_date").ifBlank { "not available" },
                        color = MonetizationMuted, fontSize = 8.sp)
                } else {
                    Text("No network report available", color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("This format appears when AdMob supplies report data and LinkTube can attribute impressions to eligible content.",
                        color = MonetizationMuted, fontSize = 9.sp, lineHeight = 14.sp)
                }
                actuals.forEach { actual ->
                    val currency = actual.str("currency_code").ifBlank { "USD" }
                    SimpleRow(
                        "Reported creator share",
                        actual.long("paid_event_count_30d").toString() + " paid callbacks · last 30 days",
                        monetizationMoney(actual.decimal("creator_reported_30d") ?: 0.0, currency)
                    )
                }
            }
        }
    }
    Notice(
        "How estimates are calculated",
        "For each format, LinkTube uses the seven-day weighted AdMob impression RPM (eCPM) multiplied by LinkTube-attributed ad impressions, then applies the 71/29 split. Estimates are not payment balances and remain subject to AdMob reconciliation.",
        Tone.Info
    )
}

@Composable
private fun AdFormatSummarySection(summary: JsonObject?) {
    val rows = summary?.array("estimated_formats")?.mapNotNull { it as? JsonObject }.orEmpty()
    if (rows.isEmpty()) {
        StudioEmptyState("Ad-format data pending", "Daily AdMob reports and LinkTube-attributed ad impressions will populate the format estimates.")
        return
    }
    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth()) {
            rows.forEachIndexed { index, row ->
                val format = row.str("ad_format")
                val currency = row.str("currency_code").ifBlank { "USD" }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AdFormatIcon(format, 32)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(adFormatStyle(format).title, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(monetizationCurrencyLabel(currency) + " · 7-day estimate", color = MonetizationMuted, fontSize = 8.sp)
                    }
                    Text(
                        row.decimal("estimated_creator_share_7d")?.let { monetizationMoney(it, currency) } ?: "—",
                        color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.Bold
                    )
                }
                if (index < rows.lastIndex) HorizontalDivider(color = MonetizationLine)
            }
        }
    }
}

@Composable
private fun DynamicAdRateInfo(summary: JsonObject?) {
    Text(
        "LinkTube no longer uses the fixed ₹10–₹50 estimate. Daily AdMob reports calculate a separate weighted eCPM for each format and country.",
        color = MonetizationMuted, fontSize = 10.sp, lineHeight = 15.sp
    )
    StudioSectionHeading("Current format estimates", "Weighted eCPM is shown in the AdMob reporting currency.")
    AdFormatSummarySection(summary)
    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("CURRENCY CONVERSION", color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(
                "The AdMob source currency stays unchanged in reporting. If a creator payout uses another currency, the actual provider exchange rate and conversion, transfer or intermediary-bank charges are recorded separately. No fixed fee or assumed exchange rate is applied.",
                color = MonetizationMuted, fontSize = 9.sp, lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun AdMarketAdminPage(data: JsonObject?) {
    StudioPageHeading("Ad Market Intelligence", "Internal AdMob network reporting and format performance.")
    if (data == null) {
        StudioEmptyState("Administrator access required", "This market board is restricted to trusted LinkTube administrators.")
        return
    }

    val sync = data.obj("last_sync")
    val status = sync?.str("status").orEmpty()
    val accountCurrency = data.str("account_currency").ifBlank { sync?.str("account_currency").orEmpty() }

    StudioSurfaceCard {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("ADMOB NETWORK FEED", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (accountCurrency.isBlank()) "Account currency pending" else "Source currency · " + monetizationCurrencyLabel(accountCurrency),
                        color = MonetizationInk, fontSize = 14.sp, fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    color = if (status == "success") Color(0xFFE8F7F0) else Color(0xFFFFF4E2),
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Text(
                        if (status.isBlank()) "WAITING" else status.replace('_', ' ').uppercase(Locale.US),
                        color = if (status == "success") MonetizationGreen else Color(0xFF94620C),
                        fontSize = 8.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
            HorizontalDivider(color = MonetizationLine)
            SimpleRow(
                "Last successful sync",
                sync?.str("finished_at")?.replace("T", " ")?.take(16) ?: "No successful report yet",
                sync?.str("report_end_date") ?: "—"
            )
            sync?.str("error_message")?.takeIf { it.isNotBlank() }?.let {
                Text(it, color = Color(0xFF94620C), fontSize = 9.sp, lineHeight = 14.sp)
            }
        }
    }

    val formats = data.array("formats").mapNotNull { it as? JsonObject }
    StudioSectionHeading("Advertising formats", "Network eCPM and revenue, independently calculated by format.")
    if (formats.isEmpty()) {
        StudioEmptyState("Waiting for AdMob report data", "The daily sync is scheduled. Configure the production AdMob App ID and OAuth credentials in Supabase Vault to begin importing reports.")
    } else {
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth()) {
                formats.forEachIndexed { index, row ->
                    val format = row.str("ad_format")
                    val currency = row.str("currency_code").ifBlank { accountCurrency.ifBlank { "USD" } }
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AdFormatIcon(format, 34)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(adFormatStyle(format).title, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(monetizationCurrencyLabel(currency), color = MonetizationMuted, fontSize = 8.sp)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("7-DAY eCPM", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(row.decimal("ecpm_7d")?.let { monetizationMoney(it, currency) } ?: "—",
                                    color = MonetizationInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("7-DAY REVENUE", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(monetizationMoney(row.decimal("earnings_7d") ?: 0.0, currency), color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("IMPRESSIONS", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(monetizationCount(row.long("impressions_7d")), color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("30-DAY eCPM", color = MonetizationMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(row.decimal("ecpm_30d")?.let { monetizationMoney(it, currency) } ?: "—", color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Text("Latest report date · " + row.str("latest_report_date").ifBlank { "—" }, color = MonetizationMuted, fontSize = 8.sp)
                    }
                    if (index < formats.lastIndex) HorizontalDivider(color = MonetizationLine)
                }
            }
        }
    }

    val countries = data.array("countries").mapNotNull { it as? JsonObject }
    StudioSectionHeading("Country performance", "Seven-day figures by country and ad format.")
    if (countries.isEmpty()) {
        StudioEmptyState("Country data pending", "Country-level performance appears after the first successful AdMob report.")
    } else {
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp)) {
                countries.take(30).forEachIndexed { index, row ->
                    val currency = row.str("currency_code").ifBlank { accountCurrency.ifBlank { "USD" } }
                    SimpleRow(
                        row.str("country_code") + " · " + adFormatStyle(row.str("ad_format")).title,
                        monetizationCount(row.long("impressions_7d")) + " impressions · " + monetizationMoney(row.decimal("earnings_7d") ?: 0.0, currency),
                        row.decimal("ecpm_7d")?.let { monetizationMoney(it, currency) } ?: "—"
                    )
                    if (index < countries.take(30).lastIndex) HorizontalDivider(color = MonetizationLine)
                }
            }
        }
    }

    StudioSectionHeading("Currency conversion and fees", "Recorded independently from the creator revenue split.")
    val feeRules = data.array("conversion_rules").mapNotNull { it as? JsonObject }
    if (feeRules.isEmpty()) {
        StudioEmptyState("No conversion fee configured", "AdMob revenue remains in the account reporting currency. Record actual payout provider exchange rates and charges; do not apply an assumed fee.")
    } else feeRules.forEach { rule ->
        val fee = rule.decimal("conversion_fee_bps")
        StudioSurfaceCard {
            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                SimpleRow(
                    rule.str("source_currency") + " → " + rule.str("payout_currency"),
                    (rule.str("provider_name").ifBlank { "Payout provider" }) + " · fee bearer: " + rule.str("fee_bearer"),
                    fee?.let { String.format(Locale.US, "%.2f%%", it / 100.0) } ?: "Provider actual fee"
                )
            }
        }
    }
}

@Composable
private fun StudioPageHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = MonetizationInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MonetizationMuted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun StudioSectionHeading(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, color = MonetizationInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        if (subtitle != null) Text(subtitle, color = MonetizationMuted, fontSize = 9.sp)
    }
}

@Composable
private fun StudioSurfaceCard(content: @Composable () -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MonetizationLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
private fun StudioEmptyState(title: String, message: String) {
    StudioSurfaceCard {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Filled.Info, null, tint = MonetizationMuted, modifier = Modifier.size(22.dp))
            Text(title, color = MonetizationInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(message, color = MonetizationMuted, fontSize = 9.sp, lineHeight = 14.sp)
        }
    }
}

@Composable
private fun StudioRevenueSplitBar(creatorPercent: Int, platformPercent: Int) {
    val creatorWeight = creatorPercent.coerceAtLeast(1).toFloat()
    val platformWeight = platformPercent.coerceAtLeast(1).toFloat()
    Row(
        Modifier.fillMaxWidth().height(7.dp)
            .background(Color(0xFFE8EDF4), RoundedCornerShape(8.dp))
    ) {
        Box(
            Modifier.weight(creatorWeight).fillMaxSize()
                .background(MonetizationBlue, RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
        )
        Box(
            Modifier.weight(platformWeight).fillMaxSize()
                .background(Color(0xFF9AA7B7), RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp))
        )
    }
}

@Composable
private fun MetricCard(modifier: Modifier, label: String, value: String, icon: ImageVector) {
    Card(
        modifier,
        shape = RoundedCornerShape(11.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MonetizationLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Icon(icon, null, tint = MonetizationMuted, modifier = Modifier.size(16.dp))
            Text(value, color = MonetizationInk, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, color = MonetizationMuted, fontSize = 9.sp, lineHeight = 12.sp)
        }
    }
}

@Composable
private fun SimpleRow(title: String, subtitle: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MonetizationMuted, fontSize = 8.sp, lineHeight = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Text(value, color = MonetizationInk, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun EmptyCard(title: String, message: String) {
    StudioEmptyState(title, message)
}
