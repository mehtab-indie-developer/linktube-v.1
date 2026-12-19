package com.zgene.linktube

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import java.util.concurrent.atomic.AtomicBoolean
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

private const val LINKTUBE_TEST_BANNER_ID = "ca-app-pub-3940256099942544/9214589741"
private const val LINKTUBE_TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
private const val LINKTUBE_TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"
private const val LINKTUBE_TEST_NATIVE_ID = "ca-app-pub-3940256099942544/2247696110"

private val LinkTubeAdBlue = android.graphics.Color.rgb(7, 92, 229)
private val LinkTubeAdInk = android.graphics.Color.rgb(17, 24, 39)
private val LinkTubeAdMuted = android.graphics.Color.rgb(104, 115, 134)

/**
 * AdMob test integration for LinkTube.
 *
 * These are Google's demo app/ad unit IDs. Replace them with LinkTube's
 * registered AdMob IDs only after account and consent configuration is ready.
 */
internal object LinkTubeAds {
    var isInitialized by mutableStateOf(false)
        private set

    var isRewardedAdReady by mutableStateOf(false)
        private set

    private var initializationStarted = false
    private var interstitialLoading = false
    private var rewardedLoading = false
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var videoTransitionCount = 0
    private var interstitialRetryAfterMs = 0L
    private val mainHandler = Handler(Looper.getMainLooper())

    // Show interstitials occasionally, not on every Reel transition.
    // The next interval is selected again after each scheduled ad opportunity.
    private val reelInterstitialIntervals = listOf(10, 15, 30, 55)
    private var reelTransitionsSinceAdOpportunity = 0
    private var nextReelInterstitialInterval = reelInterstitialIntervals.random()

    @Synchronized
    fun initialize(context: Context) {
        if (initializationStarted) return
        initializationStarted = true

        MobileAds.initialize(context.applicationContext) {
            isInitialized = true
            loadInterstitial(context.applicationContext)
            loadRewarded(context.applicationContext)
        }
    }

    @Synchronized
    fun loadInterstitial(context: Context) {
        val now = SystemClock.elapsedRealtime()
        if (
            !isInitialized ||
            interstitialLoading ||
            interstitialAd != null ||
            now < interstitialRetryAfterMs
        ) return
        interstitialLoading = true
        Log.i("LinkTubeAds", "Requesting Google test interstitial.")

        InterstitialAd.load(
            context,
            LINKTUBE_TEST_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    synchronized(this@LinkTubeAds) {
                        interstitialAd = ad
                        interstitialLoading = false
                        interstitialRetryAfterMs = 0L
                    }
                    Log.i("LinkTubeAds", "Google test interstitial loaded and ready.")
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    synchronized(this@LinkTubeAds) {
                        interstitialAd = null
                        interstitialLoading = false
                        interstitialRetryAfterMs = SystemClock.elapsedRealtime() + 1_500L
                    }
                    Log.w(
                        "LinkTubeAds",
                        "Test interstitial load failed: code=${error.code}, domain=${error.domain}, message=${error.message}"
                    )
                }
            }
        )
    }

    @Synchronized
    fun loadRewarded(context: Context) {
        if (!isInitialized || rewardedLoading || rewardedAd != null) return
        rewardedLoading = true
        isRewardedAdReady = false

        RewardedAd.load(
            context,
            LINKTUBE_TEST_REWARDED_ID,
            AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    rewardedLoading = false
                    isRewardedAdReady = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                    rewardedLoading = false
                    isRewardedAdReady = false
                }
            }
        )
    }

    /**
     * Interstitials are inserted at a natural video-to-video transition,
     * with a conservative cap of one ad per three transitions.
     * If no ad is ready, playback/navigation continues without blocking.
     */
    /** Shows a test interstitial before opening the signed-in user's profile. */
    fun showInterstitialForProfile(activity: Activity, onContinue: () -> Unit) {
        val ad = interstitialAd
        if (ad == null) {
            loadInterstitial(activity.applicationContext)
            onContinue()
            return
        }

        interstitialAd = null
        var continued = false
        val continueOnce = {
            if (!continued) {
                continued = true
                onContinue()
            }
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                continueOnce()
                loadInterstitial(activity.applicationContext)
            }
            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                continueOnce()
                loadInterstitial(activity.applicationContext)
            }
        }
        runCatching { ad.show(activity) }.onFailure {
            continueOnce()
            loadInterstitial(activity.applicationContext)
        }
    }

    /**
     * Show a Google test interstitial between settled Shorts.
     *
     * If an ad is still loading, wait briefly instead of silently skipping it.
     * If the request fails or takes too long, always release the next Reel so
     * playback cannot become stuck behind an unavailable ad.
     */
    fun showInterstitialBetweenReels(activity: Activity, onContinue: () -> Unit) {
        val intervalDecision = synchronized(this) {
            reelTransitionsSinceAdOpportunity += 1
            val remaining = nextReelInterstitialInterval - reelTransitionsSinceAdOpportunity
            if (remaining <= 0) {
                val reachedInterval = nextReelInterstitialInterval
                reelTransitionsSinceAdOpportunity = 0
                nextReelInterstitialInterval = reelInterstitialIntervals.random()
                true to reachedInterval
            } else {
                false to remaining
            }
        }

        if (!intervalDecision.first) {
            Log.d(
                "LinkTubeAds",
                "No interstitial on this Reel. Next ad opportunity in ${intervalDecision.second} transitions."
            )
            onContinue()
            return
        }

        Log.i(
            "LinkTubeAds",
            "Random Shorts interstitial interval reached after ${intervalDecision.second} Reel transitions."
        )

        val applicationContext = activity.applicationContext
        val completed = AtomicBoolean(false)
        val waitStartedAt = SystemClock.elapsedRealtime()
        val waitDeadline = waitStartedAt + 4_000L

        var adPoller: Runnable? = null

        val continueOnce: (String) -> Unit = { reason ->
            if (completed.compareAndSet(false, true)) {
                adPoller?.let { mainHandler.removeCallbacks(it) }
                Log.i("LinkTubeAds", "Shorts transition released: $reason")
                mainHandler.post { onContinue() }
            }
        }

        val poller = object : Runnable {
            override fun run() {
                if (completed.get()) return

                if (activity.isFinishing || activity.isDestroyed) {
                    continueOnce("host activity is no longer available")
                    return
                }

                val readyAd = synchronized(this@LinkTubeAds) {
                    val loaded = interstitialAd
                    if (loaded != null) interstitialAd = null
                    loaded
                }

                if (readyAd != null) {
                    Log.i("LinkTubeAds", "Showing test interstitial between Shorts.")
                    readyAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdShowedFullScreenContent() {
                            Log.i("LinkTubeAds", "Shorts interstitial is now visible.")
                        }

                        override fun onAdImpression() {
                            Log.i("LinkTubeAds", "Shorts interstitial impression recorded.")
                        }

                        override fun onAdDismissedFullScreenContent() {
                            Log.i("LinkTubeAds", "Shorts interstitial dismissed.")
                            continueOnce("interstitial dismissed")
                            loadInterstitial(applicationContext)
                        }

                        override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                            Log.w("LinkTubeAds", "Shorts interstitial failed to show: ${error.message}")
                            continueOnce("interstitial failed to show")
                            loadInterstitial(applicationContext)
                        }
                    }

                    runCatching { readyAd.show(activity) }
                        .onFailure { error ->
                            Log.e("LinkTubeAds", "Could not show Shorts interstitial.", error)
                            continueOnce("interstitial show threw an exception")
                            loadInterstitial(applicationContext)
                        }
                    return
                }

                loadInterstitial(applicationContext)
                if (SystemClock.elapsedRealtime() >= waitDeadline) {
                    Log.w(
                        "LinkTubeAds",
                        "No test interstitial became ready within 4 seconds; continuing to the next Short."
                    )
                    continueOnce("interstitial unavailable after bounded wait")
                } else {
                    mainHandler.postDelayed(this, 120L)
                }
            }
        }
        adPoller = poller

        if (Looper.myLooper() == Looper.getMainLooper()) {
            poller.run()
        } else {
            mainHandler.post(poller)
        }
    }
    fun showInterstitialBetweenVideos(activity: Activity, onContinue: () -> Unit) {
        videoTransitionCount += 1
        val shouldShow = videoTransitionCount >= 3
        if (!shouldShow) {
            onContinue()
            return
        }
        videoTransitionCount = 0

        val ad = interstitialAd
        if (ad == null) {
            loadInterstitial(activity.applicationContext)
            onContinue()
            return
        }

        interstitialAd = null
        var continued = false
        val continueOnce = {
            if (!continued) {
                continued = true
                onContinue()
            }
        }

        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                continueOnce()
                loadInterstitial(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                continueOnce()
                loadInterstitial(activity.applicationContext)
            }
        }

        runCatching { ad.show(activity) }
            .onFailure {
                continueOnce()
                loadInterstitial(activity.applicationContext)
            }
    }

    fun showRewarded(
        activity: Activity,
        onRewardEarned: (Int, String) -> Unit,
        onDismissedWithoutReward: () -> Unit = {}
    ): Boolean {
        val ad = rewardedAd
        if (ad == null) {
            loadRewarded(activity.applicationContext)
            Toast.makeText(activity, "Rewarded ad is still loading. Please try again.", Toast.LENGTH_SHORT).show()
            return false
        }

        rewardedAd = null
        isRewardedAdReady = false
        var rewardEarned = false
        var failureNotified = false
        val notifyUnrewardedOnce = {
            if (!rewardEarned && !failureNotified) {
                failureNotified = true
                onDismissedWithoutReward()
            }
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                notifyUnrewardedOnce()
                loadRewarded(activity.applicationContext)
            }

            override fun onAdFailedToShowFullScreenContent(error: com.google.android.gms.ads.AdError) {
                notifyUnrewardedOnce()
                loadRewarded(activity.applicationContext)
            }
        }

        val showResult = runCatching {
            ad.show(activity) { rewardItem ->
                if (!rewardEarned) {
                    rewardEarned = true
                    onRewardEarned(rewardItem.amount, rewardItem.type)
                }
            }
        }
        showResult.onFailure {
            notifyUnrewardedOnce()
            loadRewarded(activity.applicationContext)
        }
        return showResult.isSuccess
    }
}

@Composable
fun LinkTubeBannerAd(modifier: Modifier = Modifier) {
    if (!LinkTubeAds.isInitialized) return

    val context = LocalContext.current
    val widthDp = LocalConfiguration.current.screenWidthDp.coerceAtLeast(320)
    val adView = remember(context, widthDp) {
        AdView(context).apply {
            adUnitId = LINKTUBE_TEST_BANNER_ID
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp))
        }
    }

    LaunchedEffect(adView) {
        adView.loadAd(AdRequest.Builder().build())
    }
    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }

    AndroidView(
        factory = { adView },
        modifier = modifier.fillMaxWidth().wrapContentHeight()
    )
}

@Composable
fun LinkTubeNativeAdCard(modifier: Modifier = Modifier) {
    if (!LinkTubeAds.isInitialized) return

    val context = LocalContext.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }

    LaunchedEffect(context) {
        val loader = AdLoader.Builder(context, LINKTUBE_TEST_NATIVE_ID)
            .withNativeAdOptions(
                com.google.android.gms.ads.nativead.NativeAdOptions.Builder()
                    .setVideoOptions(VideoOptions.Builder().setStartMuted(true).build())
                    .build()
            )
            .forNativeAd { loadedAd ->
                nativeAd?.destroy()
                nativeAd = loadedAd
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    nativeAd = null
                }
            })
            .build()
        loader.loadAd(AdRequest.Builder().build())
    }

    DisposableEffect(nativeAd) {
        onDispose { nativeAd?.destroy() }
    }

    val ad = nativeAd ?: return
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        AndroidView(
            factory = { viewContext ->
                val adView = NativeAdView(viewContext)
                val content = LinearLayout(viewContext).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(viewContext.dp(12), viewContext.dp(10), viewContext.dp(12), viewContext.dp(12))
                    setBackgroundColor(android.graphics.Color.WHITE)
                }

                val adLabel = TextView(viewContext).apply {
                    text = "AD  ·  SPONSORED"
                    textSize = 9f
                    setTextColor(LinkTubeAdBlue)
                    typeface = Typeface.DEFAULT_BOLD
                    setPadding(0, 0, 0, viewContext.dp(7))
                }
                content.addView(adLabel, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ))

                val media = MediaView(viewContext).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        viewContext.dp(154)
                    )
                }
                content.addView(media)
                adView.mediaView = media

                val titleRow = LinearLayout(viewContext).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, viewContext.dp(9), 0, 0)
                }
                val icon = ImageView(viewContext).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    layoutParams = LinearLayout.LayoutParams(viewContext.dp(44), viewContext.dp(44)).apply {
                        marginEnd = viewContext.dp(9)
                    }
                    visibility = if (ad.icon?.drawable == null) View.GONE else View.VISIBLE
                    setImageDrawable(ad.icon?.drawable)
                }
                titleRow.addView(icon)

                val headline = TextView(viewContext).apply {
                    text = ad.headline.orEmpty()
                    textSize = 14f
                    setTextColor(LinkTubeAdInk)
                    typeface = Typeface.DEFAULT_BOLD
                    maxLines = 2
                }
                titleRow.addView(headline, LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f
                ))
                content.addView(titleRow)
                adView.iconView = icon
                adView.headlineView = headline

                val body = TextView(viewContext).apply {
                    text = ad.body.orEmpty()
                    textSize = 11f
                    setTextColor(LinkTubeAdMuted)
                    setPadding(0, viewContext.dp(7), 0, viewContext.dp(8))
                    visibility = if (ad.body.isNullOrBlank()) View.GONE else View.VISIBLE
                }
                content.addView(body)
                adView.bodyView = body

                val callToAction = TextView(viewContext).apply {
                    text = ad.callToAction.orEmpty()
                    textSize = 11f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(android.graphics.Color.WHITE)
                    background = GradientDrawable().apply {
                        cornerRadius = viewContext.dp(9).toFloat()
                        setColor(LinkTubeAdBlue)
                    }
                    setPadding(viewContext.dp(18), viewContext.dp(9), viewContext.dp(18), viewContext.dp(9))
                    visibility = if (ad.callToAction.isNullOrBlank()) View.GONE else View.VISIBLE
                }
                content.addView(callToAction, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ))
                adView.callToActionView = callToAction

                adView.addView(content, ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ))
                adView.setNativeAd(ad)
                adView
            },
            update = { view ->
                view.setNativeAd(ad)
            },
            modifier = Modifier.fillMaxWidth().wrapContentHeight()
        )
    }
}

@Composable
fun LinkTubeRewardedAdAction(
    @Suppress("UNUSED_PARAMETER") videoId: String,
    used: Boolean,
    onUsed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.linkTubeActivity() }
    val adReady = LinkTubeAds.isRewardedAdReady
    val pulse = rememberInfiniteTransition(label = "creatorSupportPulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "creatorSupportScale"
    )
    val glow by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "creatorSupportGlow"
    )

    Button(
        onClick = {
            activity?.let { host ->
                LinkTubeAds.showRewarded(
                    activity = host,
                    onRewardEarned = { amount, type ->
                        Toast.makeText(
                            host,
                            "Test reward received: " + amount + " " + type,
                            Toast.LENGTH_LONG
                        ).show()
                        onUsed()
                    },
                    onDismissedWithoutReward = {
                        Toast.makeText(
                            host,
                            "Watch the full ad to support this creator.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        },
        enabled = !used && adReady && activity != null,
        modifier = modifier
            .graphicsLayer {
                val animatedScale = if (used) 1f else scale
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF075CE5), Color(0xFFE53945))
                ),
                RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = if (used) 0.35f else glow),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color(0xFF9AA4B2)
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            when {
                used -> "✓  Thanks for supporting this creator"
                adReady -> "▶  Watch an ad to support this creator"
                else -> "Preparing support ad…"
            },
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}

internal tailrec fun Context.linkTubeActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.linkTubeActivity()
    else -> null
}

private fun Context.dp(value: Int): Int =
    (value * resources.displayMetrics.density).toInt()
