package com.zgene.linktube

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import java.util.Locale

private val AnalyticsInk = Color(0xFF17263D)
private val AnalyticsMuted = Color(0xFF78869A)
private val AnalyticsBlue = Color(0xFF3978E8)
private val AnalyticsCanvas = Color(0xFFF3F6FB)
private val AnalyticsLine = Color(0xFFE3EAF3)
private val AnalyticsGreen = Color(0xFF16865C)

private data class LinkTubeAnalyticsDay(val date: String, val views: Long)
private data class LinkTubeAnalyticsContent(
    val id: String,
    val title: String,
    val type: String,
    val category: String,
    val createdAt: String,
    val views: Long,
    val likes: Long,
    val downloads: Long,
    val dailyViews: List<LinkTubeAnalyticsDay>
)
private data class LinkTubeAnalyticsSummary(
    val allTimeViews: Long,
    val allTimeLikes: Long,
    val downloads: Long,
    val videos: Long,
    val shorts: Long,
    val subscribers: Long
)
private data class LinkTubeAnalyticsData(
    val summary: LinkTubeAnalyticsSummary,
    val dailyViews: List<LinkTubeAnalyticsDay>,
    val content: List<LinkTubeAnalyticsContent>,
    val trackingNote: String
)

private fun JsonObject.analyticsString(key: String): String =
    this[key]?.jsonPrimitive?.contentOrNull.orEmpty()

private fun JsonObject.analyticsLong(key: String): Long =
    this[key]?.jsonPrimitive?.longOrNull ?: 0L

private fun JsonObject.analyticsArray(key: String): JsonArray =
    this[key] as? JsonArray ?: JsonArray(emptyList())

private fun JsonObject.analyticsDays(): List<LinkTubeAnalyticsDay> =
    analyticsArray("daily_views").mapNotNull { item ->
        val row = item as? JsonObject ?: return@mapNotNull null
        LinkTubeAnalyticsDay(
            date = row.analyticsString("date"),
            views = row.analyticsLong("views")
        )
    }

private fun JsonObject.toLinkTubeAnalyticsContent() = LinkTubeAnalyticsContent(
    id = analyticsString("id"),
    title = analyticsString("title").ifBlank { "Untitled content" },
    type = analyticsString("content_type"),
    category = analyticsString("category").ifBlank { "Other" },
    createdAt = analyticsString("created_at"),
    views = analyticsLong("views"),
    likes = analyticsLong("likes"),
    downloads = analyticsLong("downloads"),
    dailyViews = analyticsDays()
)

private fun JsonObject.toLinkTubeAnalytics(): LinkTubeAnalyticsData {
    val summaryJson = this["summary"] as? JsonObject ?: JsonObject(emptyMap())
    val daily = analyticsDays()
    val contentRows = analyticsArray("content").mapNotNull { it as? JsonObject }
        .map { it.toLinkTubeAnalyticsContent() }
    return LinkTubeAnalyticsData(
        summary = LinkTubeAnalyticsSummary(
            allTimeViews = summaryJson.analyticsLong("all_time_views"),
            allTimeLikes = summaryJson.analyticsLong("all_time_likes"),
            downloads = summaryJson.analyticsLong("completed_downloads"),
            videos = summaryJson.analyticsLong("published_videos"),
            shorts = summaryJson.analyticsLong("published_shorts"),
            subscribers = summaryJson.analyticsLong("subscribers")
        ),
        dailyViews = daily,
        content = contentRows,
        trackingNote = analyticsString("tracking_note")
    )
}

private fun analyticsCount(value: Long): String = when {
    value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 10_000 -> String.format(Locale.US, "%.0fK", value / 1_000.0)
    value >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> value.toString()
}

@Composable
internal fun LinkTubeVideoAnalyticsDashboard(
    client: SupabaseClient,
    onBack: () -> Unit
) {
    var data by remember { mutableStateOf<LinkTubeAnalyticsData?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var selectedDays by remember { mutableStateOf(28) }
    var selectedContentId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun loadAnalytics() {
        loading = true
        loadError = null
        runCatching {
            val row = client.postgrest.rpc("get_my_linktube_video_analytics")
                .decodeList<JsonObject>()
                .firstOrNull()
                ?: error("The analytics service returned no data.")
            (row["analytics"] as? JsonObject)?.toLinkTubeAnalytics()
                ?: error("The analytics response was incomplete.")
        }.onSuccess {
            data = it
        }.onFailure {
            loadError = it.message?.take(220) ?: "Could not load analytics."
        }
        loading = false
    }

    LaunchedEffect(client) { loadAnalytics() }

    Column(
        Modifier.fillMaxSize().background(AnalyticsCanvas)
    ) {
        Surface(color = Color.White, shadowElevation = 2.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = AnalyticsInk)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("Analytics", color = AnalyticsInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Creator Studio · LinkTube performance", color = AnalyticsMuted, fontSize = 10.sp)
                }
                IconButton(onClick = { scope.launch { loadAnalytics() } }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Refresh analytics", tint = AnalyticsBlue)
                }
            }
        }

        if (loading && data == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = AnalyticsBlue)
                    Text("Loading your channel analytics…", color = AnalyticsMuted, fontSize = 12.sp)
                }
            }
        } else if (data == null) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Filled.Info, null, tint = AnalyticsBlue, modifier = Modifier.size(38.dp))
                Text("Analytics unavailable", color = AnalyticsInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(loadError.orEmpty(), color = AnalyticsMuted, fontSize = 11.sp)
                TextButton(onClick = { scope.launch { loadAnalytics() } }) { Text("Try again") }
            }
        } else {
            val analytics = data!!
            val visibleDays = analytics.dailyViews.takeLast(selectedDays)
            val rangeViews = visibleDays.sumOf { it.views }
            val selectedContent = analytics.content.firstOrNull { it.id == selectedContentId }

            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                if (loadError != null) {
                    AnalyticsNotice("Refresh incomplete", loadError.orEmpty())
                }

                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            if (selectedContent == null) "Channel overview" else "Video analytics",
                            color = AnalyticsInk, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            if (selectedContent == null) "Track how your LinkTube content is performing."
                            else selectedContent.title,
                            color = AnalyticsMuted, fontSize = 10.sp, maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (selectedContent != null) {
                        TextButton(onClick = { selectedContentId = null }) { Text("Overview") }
                    }
                }

                if (selectedContent == null) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        listOf(7, 28, 90).forEach { days ->
                            FilterChip(
                                selected = selectedDays == days,
                                onClick = { selectedDays = days },
                                label = { Text("Last $days days", fontSize = 10.sp) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        AnalyticsMetricCard(
                            Modifier.weight(1f),
                            "Views",
                            analyticsCount(rangeViews),
                            "Selected period",
                            Icons.Filled.ShowChart,
                            Color(0xFF2867D8)
                        )
                        AnalyticsMetricCard(
                            Modifier.weight(1f),
                            "All-time views",
                            analyticsCount(analytics.summary.allTimeViews),
                            "First tracked view per content",
                            Icons.Filled.BarChart,
                            Color(0xFF6952C8)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        AnalyticsMetricCard(
                            Modifier.weight(1f),
                            "Likes",
                            analyticsCount(analytics.summary.allTimeLikes),
                            "All-time",
                            Icons.Filled.CheckCircle,
                            Color(0xFF16865C)
                        )
                        AnalyticsMetricCard(
                            Modifier.weight(1f),
                            "Downloads",
                            analyticsCount(analytics.summary.downloads),
                            "Completed video downloads",
                            Icons.Filled.Slideshow,
                            Color(0xFFB56A22)
                        )
                    }

                    AnalyticsChartCard(visibleDays)

                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AnalyticsLine)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Published content", color = AnalyticsInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AnalyticsSmallStat("Videos", analytics.summary.videos.toString(), Modifier.weight(1f))
                                AnalyticsSmallStat("Shorts", analytics.summary.shorts.toString(), Modifier.weight(1f))
                                AnalyticsSmallStat("Subscribers", analytics.summary.subscribers.toString(), Modifier.weight(1f))
                            }
                        }
                    }

                    Text("Top content", color = AnalyticsInk, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    if (analytics.content.isEmpty()) {
                        AnalyticsEmptyCard(
                            "Your content will appear here",
                            "Publish a video or Short to start building your performance report."
                        )
                    } else {
                        analytics.content.take(30).forEachIndexed { index, item ->
                            AnalyticsContentRow(index + 1, item) { selectedContentId = item.id }
                        }
                    }
                    AnalyticsNotTrackedSection()
                } else {
                    val item = selectedContent
                    if (item != null) {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            listOf(7, 28, 90).forEach { days ->
                                FilterChip(
                                    selected = selectedDays == days,
                                    onClick = { selectedDays = days },
                                    label = { Text("Last $days days", fontSize = 10.sp) }
                                )
                            }
                        }
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF142D50))
                        ) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(
                                    if (item.type == "shot" || item.type == "short") "SHORT PERFORMANCE" else "VIDEO PERFORMANCE",
                                    color = Color(0xFFBFD6F4), fontSize = 9.sp, fontWeight = FontWeight.Bold
                                )
                                Text(item.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    item.category + " · " + item.createdAt.take(10),
                                    color = Color(0xFFBFD6F4), fontSize = 10.sp
                                )
                                HorizontalDivider(color = Color.White.copy(alpha = 0.18f))
                                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text("VIEWS", color = Color(0xFFBFD6F4), fontSize = 8.sp)
                                        Text(analyticsCount(item.views), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text("LIKES", color = Color(0xFFBFD6F4), fontSize = 8.sp)
                                        Text(analyticsCount(item.likes), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text("DOWNLOADS", color = Color(0xFFBFD6F4), fontSize = 8.sp)
                                        Text(analyticsCount(item.downloads), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                        AnalyticsNotice(
                            "What these views mean",
                            "Each view is counted once per signed-in LinkTube viewer for this published item. Reopening the same content does not add another view."
                        )
                        AnalyticsMetricCard(
                            Modifier.fillMaxWidth(),
                            "Views in selected period",
                            analyticsCount(item.dailyViews.takeLast(selectedDays).sumOf { it.views }),
                            "First-time tracked views",
                            Icons.Filled.ShowChart,
                            Color(0xFF2867D8)
                        )
                        AnalyticsChartCard(item.dailyViews.takeLast(selectedDays), "This video over time")
                        AnalyticsNotTrackedSection()
                    }
                }

                AnalyticsNotice("View-count method", analytics.trackingNote)
                Text(
                    if (loading) "Refreshing…" else "Synced from LinkTube creator records",
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    color = AnalyticsMuted,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
private fun AnalyticsMetricCard(
    modifier: Modifier,
    label: String,
    value: String,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color
) {
    Card(
        modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, AnalyticsLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(color = accent.copy(alpha = 0.11f), shape = RoundedCornerShape(10.dp)) {
                Icon(icon, null, tint = accent, modifier = Modifier.padding(7.dp).size(18.dp))
            }
            Text(label, color = AnalyticsMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = AnalyticsInk, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(detail, color = AnalyticsMuted, fontSize = 8.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AnalyticsChartCard(
    days: List<LinkTubeAnalyticsDay>,
    chartTitle: String = "Views over time"
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, AnalyticsLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(chartTitle, color = AnalyticsInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Daily first-time tracked views", color = AnalyticsMuted, fontSize = 9.sp)
                }
                Icon(Icons.Filled.BarChart, null, tint = AnalyticsBlue, modifier = Modifier.size(22.dp))
            }
            if (days.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(130.dp), contentAlignment = Alignment.Center) {
                    Text("No daily history available yet.", color = AnalyticsMuted, fontSize = 10.sp)
                }
            } else {
                Canvas(Modifier.fillMaxWidth().height(136.dp)) {
                    val horizontalInset = 5.dp.toPx()
                    val verticalInset = 9.dp.toPx()
                    val plotWidth = (size.width - horizontalInset * 2).coerceAtLeast(1f)
                    val plotHeight = (size.height - verticalInset * 2).coerceAtLeast(1f)
                    val maxViews = (days.maxOfOrNull { it.views } ?: 0L).coerceAtLeast(1L).toFloat()
                    val path = Path()
                    days.forEachIndexed { index, day ->
                        val x = if (days.size == 1) horizontalInset else horizontalInset + plotWidth * index / (days.size - 1)
                        val y = verticalInset + plotHeight - (day.views.toFloat() / maxViews) * plotHeight
                        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawLine(
                        color = AnalyticsLine,
                        start = Offset(horizontalInset, size.height - verticalInset),
                        end = Offset(size.width - horizontalInset, size.height - verticalInset),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawPath(path, color = AnalyticsBlue, style = Stroke(width = 3.dp.toPx()))
                    val last = days.last()
                    val lastY = verticalInset + plotHeight - (last.views.toFloat() / maxViews) * plotHeight
                    drawCircle(color = AnalyticsBlue.copy(alpha = 0.14f), radius = 8.dp.toPx(), center = Offset(size.width - horizontalInset, lastY))
                    drawCircle(color = AnalyticsBlue, radius = 4.dp.toPx(), center = Offset(size.width - horizontalInset, lastY))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(days.first().date.take(10), color = AnalyticsMuted, fontSize = 8.sp)
                    Text(days.last().date.take(10), color = AnalyticsMuted, fontSize = 8.sp)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsSmallStat(label: String, value: String, modifier: Modifier) {
    Column(modifier.padding(vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(value, color = AnalyticsInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = AnalyticsMuted, fontSize = 9.sp)
    }
}

@Composable
private fun AnalyticsContentRow(
    rank: Int,
    item: LinkTubeAnalyticsContent,
    onClick: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, AnalyticsLine)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(rank.toString().padStart(2, '0'), color = AnalyticsMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Surface(
                color = if (item.type == "shot" || item.type == "short") Color(0xFFEAF3FF) else Color(0xFFE9F7F1),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    if (item.type == "shot" || item.type == "short") Icons.Filled.Slideshow else Icons.Filled.ShowChart,
                    null,
                    tint = if (item.type == "shot" || item.type == "short") AnalyticsBlue else AnalyticsGreen,
                    modifier = Modifier.padding(8.dp).size(20.dp)
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(item.title, color = AnalyticsInk, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    (if (item.type == "shot" || item.type == "short") "Short" else "Video") + " · " + item.category,
                    color = AnalyticsMuted, fontSize = 8.sp
                )
                Text(
                    analyticsCount(item.views) + " views · " + analyticsCount(item.likes) + " likes",
                    color = AnalyticsMuted, fontSize = 9.sp
                )
            }
            Text("Details", color = AnalyticsBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AnalyticsNotice(title: String, message: String) {
    Surface(color = Color(0xFFEAF1FD), shape = RoundedCornerShape(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Info, null, tint = AnalyticsBlue, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = AnalyticsInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(message, color = AnalyticsMuted, fontSize = 9.sp, lineHeight = 13.sp)
            }
        }
    }
}

@Composable
private fun AnalyticsEmptyCard(title: String, message: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, AnalyticsLine)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.BarChart, null, tint = AnalyticsMuted, modifier = Modifier.size(28.dp))
            Text(title, color = AnalyticsInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(message, color = AnalyticsMuted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun AnalyticsNotTrackedSection() {
    Text("Advanced analytics", color = AnalyticsInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    val items = listOf(
        "Watch time" to "Playback-duration events are not stored yet.",
        "Audience retention" to "No per-second or percentage retention history exists yet.",
        "Traffic sources" to "External and internal discovery attribution is not tracked yet.",
        "Impressions and click-through rate" to "Creator content impression events are not available yet."
    )
    items.forEach { (title, description) ->
        Row(
            Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, AnalyticsLine, RoundedCornerShape(12.dp)).padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(Icons.Filled.Info, null, tint = AnalyticsMuted, modifier = Modifier.size(18.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = AnalyticsInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(description, color = AnalyticsMuted, fontSize = 8.sp)
            }
            Text("Pending", color = AnalyticsMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}
