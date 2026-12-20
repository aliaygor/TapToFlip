package com.aliaygor.taptoflip

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.IntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import com.aliaygor.taptoflip.ui.theme.TapToFlipTheme
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val SkyTop = Color(0xFF183E44)
private val SkyBottom = Color(0xFF456D62)
private val DeepGreen = Color(0xFF174B43)
private val GrassGreen = Color(0xFF81B36D)
private val Lime = Color(0xFFDDF487)
private val Earth = Color(0xFF285447)
private val Cream = Color(0xFFF1F9E9)
private val Ink = Color(0xFF102725)
private const val ADMOB_BANNER_AD_UNIT_ID = "ca-app-pub-5287725227601079/1395452429"
private const val ADMOB_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-5287725227601079/3135360764"

class MainActivity : ComponentActivity() {
    internal val reviewPrompt by lazy { ReviewPrompt(this) }
    internal val competition by lazy { PlayGamesCompetition(this) }
    internal val rewardedContinue by lazy {
        RewardedContinue(this) { adPolicy.shown(android.os.SystemClock.elapsedRealtime()) }
    }
    private var interstitialAd: InterstitialAd? = null
    private val adPolicy = InterstitialPolicy()
    private var adLoading = false
    private var adFailures = 0
    private var adLoadedAt = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        competition.refresh()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TapToFlipTheme {
                GameApp()
            }
        }
        lifecycleScope.launch {
            delay(1_600)
            MobileAds.initialize(this@MainActivity) {
                runOnUiThread { loadInterstitial(); rewardedContinue.load() }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        GameReminders(this).visit()
        competition.refresh()
    }

    override fun onPause() {
        getSharedPreferences("tap_to_flip", Context.MODE_PRIVATE).edit()
            .putLong("last_active", System.currentTimeMillis()).apply()
        super.onPause()
    }

    private fun loadInterstitial() {
        if (adLoading || interstitialAd != null || isDestroyed) return
        adLoading = true
        InterstitialAd.load(
            this,
            if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0)
                "ca-app-pub-3940256099942544/1033173712" else ADMOB_INTERSTITIAL_AD_UNIT_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    android.util.Log.i("TapToFlipAds", "Interstitial ready")
                    adLoading = false
                    adFailures = 0
                    adLoadedAt = android.os.SystemClock.elapsedRealtime()
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoading = false
                    interstitialAd = null
                    android.util.Log.w("TapToFlipAds", "Interstitial load failed: ${error.code} ${error.message}")
                    val retryDelay = (30_000L * (1L shl adFailures.coerceAtMost(3))).coerceAtMost(240_000L)
                    adFailures++
                    lifecycleScope.launch { delay(retryDelay); loadInterstitial() }
                }
            }
        )
    }

    fun showInterstitial(roundSeconds: Float = 30f, onFinished: () -> Unit = {}) {
        if (roundSeconds < 20f) { onFinished(); return }
        adPolicy.roundCompleted()
        val now = android.os.SystemClock.elapsedRealtime()
        if (!adPolicy.canShow(now)) {
            android.util.Log.i("TapToFlipAds", "Game over: waiting for 3 rounds or 45-second cooldown")
            onFinished()
            return
        }
        if (interstitialAd == null || now - adLoadedAt > 3_600_000L) {
            android.util.Log.i("TapToFlipAds", "Game over: ad not ready; preparing for a later round")
            interstitialAd = null
            loadInterstitial()
            onFinished()
            return
        }
        interstitialAd?.apply {
            fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() { interstitialAd = null; loadInterstitial(); onFinished() }
                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    android.util.Log.w("TapToFlipAds", "Interstitial show failed: ${error.code} ${error.message}")
                    interstitialAd = null
                    loadInterstitial()
                    onFinished()
                }
                override fun onAdShowedFullScreenContent() {
                    android.util.Log.i("TapToFlipAds", "Interstitial displayed")
                    adPolicy.shown(android.os.SystemClock.elapsedRealtime())
                    interstitialAd = null
                }
            }
            show(this@MainActivity)
        }
    }
}

private enum class AppScreen { MENU, HOW_TO_PLAY, GAME }

private class GameAudio {
    private val tones = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 38)
    }.getOrNull()

    fun jump() {
        runCatching { tones?.startTone(ToneGenerator.TONE_PROP_BEEP, 45) }
    }

    fun gameOver() {
        runCatching { tones?.startTone(ToneGenerator.TONE_PROP_NACK, 180) }
    }

    fun release() {
        runCatching { tones?.release() }
    }
}

@Composable
private fun GameApp() {
    val activity = LocalActivity.current as? MainActivity
    var screen by remember { mutableStateOf(AppScreen.MENU) }
    val context = LocalContext.current
    val progress = remember { PlayerProgress(context) }
    var soundEnabled by remember { mutableStateOf(progress.soundEnabled) }
    val reminders = remember { GameReminders(context) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
        reminders.visit()
    }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && reminders.shouldRequestPermission()) {
            reminders.markPermissionRequested()
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    BackHandler(screen == AppScreen.HOW_TO_PLAY) { screen = AppScreen.MENU }

    Surface(modifier = Modifier.fillMaxSize().background(Color(0xFF0B1721)).safeDrawingPadding(), color = Ink) {
        when (screen) {
            AppScreen.MENU -> HomeScreen(
                frog = rememberFrogBitmap(),
                soundEnabled = soundEnabled,
                progress = progress,
                competition = activity?.competition,
                onToggleSound = { soundEnabled = it; progress.soundEnabled = it },
                onStart = { screen = AppScreen.GAME },
                onHowToPlay = { screen = AppScreen.HOW_TO_PLAY },
                onRate = { activity?.reviewPrompt?.openStore() },
                onShare = { shareChallenge(context, progress.modeBest(progress.selectedMode), progress.selectedMode) }
            )

            AppScreen.HOW_TO_PLAY -> HowToPlayScreen(
                onPlay = { screen = AppScreen.GAME },
                onBack = { screen = AppScreen.MENU }
            )

            AppScreen.GAME -> GameScreen(
                soundEnabled = soundEnabled,
                onExitToMenu = { screen = AppScreen.MENU }
            )
        }
    }
}

private fun shareChallenge(context: Context, score: Int, mode: GameMode) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, challengeShareText(score, mode, java.util.Locale.getDefault().language == "tr"))
    }
    context.startActivity(Intent.createChooser(intent, gameText("Arkadaşına meydan oku", "Challenge a friend")))
}

@Composable
private fun HowToPlayScreen(onPlay: () -> Unit, onBack: () -> Unit) {
    ScenicBackground {
        Card(
            modifier = Modifier.align(Alignment.Center).widthIn(max = 460.dp).fillMaxWidth().padding(14.dp),
            colors = CardDefaults.cardColors(containerColor = Cream),
            shape = RoundedCornerShape(30.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    gameText("NASIL OYNANIR?", "HOW TO PLAY"),
                    color = DeepGreen,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.height(20.dp))
                Instruction("1", gameText("Kurbağayı yukarı zıplatmak için dokun.", "Tap to launch the frog upward."))
                Instruction("2", gameText("Platformlara ve uçan engellere çarpma.", "Avoid platforms and flying obstacles."))
                Instruction("3", gameText("Baloncukları topla; oyun hızlandıkça ritmini koru.", "Collect bubbles and keep your rhythm as the game speeds up."))
                Spacer(Modifier.height(22.dp))
                PrimaryButton(gameText("ZIPLAYALIM", "LET'S HOP"), onPlay)
                Spacer(Modifier.height(8.dp))
                SecondaryButton(gameText("GERİ", "BACK"), onBack)
            }
        }
    }
}

@Composable
private fun Instruction(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(42.dp).background(GrassGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(number, color = Color.White, fontWeight = FontWeight.Black)
        }
        Text(
            text,
            modifier = Modifier.padding(start = 14.dp),
            color = Ink,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun GameScreen(soundEnabled: Boolean, onExitToMenu: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current as? MainActivity
    val preferences = remember {
        context.getSharedPreferences("tap_to_flip", Context.MODE_PRIVATE)
    }
    val progress = remember { PlayerProgress(context) }
    val competition = activity?.competition
    var rankedOwner by remember { mutableStateOf(competition?.rankedOwner(progress.selectedMode)) }
    val engine = remember { GameEngine(mode = progress.selectedMode, earlyLosses = progress.earlyLosses, ranked = rankedOwner != null) }
    val audio = remember { GameAudio() }
    val haptic = LocalHapticFeedback.current
    val frog = rememberFrogBitmap()
    val frameClock = remember { mutableIntStateOf(0) }
    var frameVersion by frameClock
    var highScore by remember { mutableIntStateOf(progress.modeBest(engine.mode)) }
    var roundFinalized by remember { mutableStateOf(false) }
    var transitioning by remember { mutableStateOf(false) }
    var rewardAttempted by remember { mutableStateOf(false) }
    var starRunId by remember { mutableStateOf(java.util.UUID.randomUUID().toString()) }
    var starsDoubled by remember { mutableStateOf(false) }
    val runStars = if (engine.score > 0) (1 + engine.score / 100).coerceAtMost(5) else 0
    val reward = activity?.rewardedContinue
    var roundBest by remember { mutableIntStateOf(highScore) }
    val dailyTarget = remember { progress.dailyTarget }
    var countdown by remember { mutableIntStateOf(3) }
    var tutorial by remember { mutableStateOf(!progress.tutorialSeen) }
    LaunchedEffect(tutorial, roundFinalized, countdown > 0, engine.state) {
        if (tutorial || countdown <= 0 || engine.state != GameStatus.RUNNING) return@LaunchedEffect
        while (countdown > 0) { delay(1000); countdown-- }
        Telemetry.emit("game_start", "mode" to engine.mode)
    }
    fun finalizeRound() {
        if (roundFinalized) return
        progress.recordRun(engine)
        if (engine.state == GameStatus.GAME_OVER) progress.awardRunStars(starRunId, if (engine.score > 0) (1 + engine.score / 100).coerceAtMost(5) else 0)
        competition?.finishRun(engine, rankedOwner)
        roundFinalized = true
    }
    fun finishRound(next: () -> Unit) {
        if (transitioning || reward?.showing == true) return
        transitioning = true
        finalizeRound()
        if (engine.state == GameStatus.GAME_OVER && !rewardAttempted) {
            activity?.showInterstitial(engine.roundAge) { transitioning = false; next() }
                ?: run { transitioning = false; next() }
        } else { transitioning = false; next() }
    }
    BackHandler {
        if (reward?.showing != true && !transitioning) {
            if (engine.state == GameStatus.RUNNING) { engine.pause(); frameVersion++ }
            else finishRound(onExitToMenu)
        }
    }

    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                engine.pause()
                progress.saveBest(engine.mode, engine.score)

                frameVersion++
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose {
            activity?.lifecycle?.removeObserver(observer)

            finalizeRound()
            progress.saveBest(engine.mode, engine.score)
            audio.release()
        }
    }

    LaunchedEffect(engine.state, countdown, tutorial) {
        if (countdown > 0 || tutorial || engine.state != GameStatus.RUNNING) return@LaunchedEffect
        var lastFrame = 0L
        while (engine.state == GameStatus.RUNNING) {
            withFrameNanos { now ->
                if (lastFrame == 0L) lastFrame = now
                val dt = ((now - lastFrame) / 1_000_000_000f).coerceAtMost(0.25f)
                lastFrame = now
                val previousState = engine.state
                val previousMilestone = engine.score / 100
                val previousBonus = engine.bonusFeedback
                val previousBubbles = engine.collectedBubbles
                engine.update(dt)
                if (engine.score / 100 > previousMilestone) Telemetry.emit("score_reached", "score" to engine.score, "mode" to engine.mode)
                if (engine.collectedBubbles > previousBubbles) {
                    if (soundEnabled) audio.jump()
                    else haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } else if (engine.bonusFeedback > previousBonus && soundEnabled) audio.jump()

                if (engine.score > highScore) {
                    highScore = engine.score
                }
                if (previousState != GameStatus.GAME_OVER && engine.state == GameStatus.GAME_OVER) {
                    progress.saveBest(engine.mode, engine.score)
                    Telemetry.emit("game_over", "seconds" to engine.roundAge, "score" to engine.score,
                        "mode" to engine.mode, "under10" to (engine.roundAge < 10f),
                        "under30" to (engine.roundAge < 30f), "under60" to (engine.roundAge < 60f))
                    if (soundEnabled) audio.gameOver()
                }
                if (previousState == GameStatus.RUNNING) frameVersion++
            }
        }
    }

    // The HUD and goal text must refresh even when this run is below the saved best.
    frameVersion
    val timed = engine.mode == GameMode.TIME_ATTACK
    val remaining = kotlin.math.ceil(engine.remainingSeconds).toInt().coerceAtLeast(0)
    val hudStatus = when {
        engine.protectionSeconds > 0f -> gameText("Kalkan • ${kotlin.math.ceil(engine.protectionSeconds).toInt()} sn", "Shield • ${kotlin.math.ceil(engine.protectionSeconds).toInt()}s")
        engine.roundAge >= 20f && engine.roundAge < 25f -> gameText("Kenar desteği • ${kotlin.math.ceil(25f - engine.roundAge).toInt()} sn", "Edge support • ${kotlin.math.ceil(25f - engine.roundAge).toInt()}s")
        engine.combo.multiplier > 1 -> gameText("Kombo", "Combo") + " ×${engine.combo.multiplier}"
        else -> gameText("Baloncuk", "Bubbles") + " ${engine.bubbleStreak % 5}/5"
    }
    Column(modifier = Modifier.fillMaxSize().background(Ink)) {
        ScoreBar(engine.score, highScore, timed, remaining, (engine.score.toFloat() / maxOf(1, dailyTarget)).coerceIn(0f, 1f),
            engine.ranked && !engine.reviveUsed, hudStatus, { finishRound(onExitToMenu) }) {
            engine.pause()
            frameVersion++
        }
        val jumpIfPlayable: () -> Boolean = {
            if (engine.state == GameStatus.RUNNING && countdown == 0 && !tutorial) {
                engine.jump()
                if (soundEnabled) audio.jump() else haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                frameVersion++
                true
            } else false
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("gameplay-scene")
                .onSizeChanged {
                    engine.resize(it.width.toFloat(), it.height.toFloat())
                    frameVersion++
                }
                .semantics {
                    if (engine.state == GameStatus.RUNNING && countdown == 0 && !tutorial) {
                        onClick(label = gameText("Zıpla", "Hop"), action = jumpIfPlayable)
                    }
                }
                .pointerInput(engine.state, soundEnabled, countdown, tutorial) {
                    detectTapGestures { jumpIfPlayable() }
                }
        ) {
            frameVersion
            GameplayCanvas(engine, frameClock, progress.frogStyle)
            FrogSprite(engine, styledFrogBitmap(frog, progress.frogStyle), frameClock, progress.frogStyle.filter())
            if (engine.state == GameStatus.RUNNING && engine.roundAge < 2.2f) {
                TapHint(engine, frameClock)
            }

            if (tutorial) {
                CenterOverlay(gameText("Nasıl oynanır?", "How to play"), gameText("Dokunarak zıpla, engellerden kaç. Baloncuklar +10 puan!", "Tap to hop. Dodge obstacles. Bubbles give +10 points!")) {
                    Text(gameText("İlk 25 saniye ekran kenarları seni korur. Sonra kendi ritmini bul!", "Screen edges protect you for the first 25 seconds. Find your rhythm!"), color = Cream)
                    PrimaryButton(gameText("HAZIRIM", "READY"), { progress.tutorialSeen = true; tutorial = false })
                }
            } else if (countdown > 0 && engine.state == GameStatus.RUNNING) {
                Box(Modifier.align(Alignment.Center).size(108.dp).background(Ink.copy(alpha = .90f), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text(countdown.toString(), color = Lime, fontSize = 58.sp, fontWeight = FontWeight.Black)
                }
            }
            if (engine.bonusFeedback > 0f) {
                Text("+ ${5 * engine.combo.multiplier} • ${engine.combo.multiplier}x", Modifier.align(Alignment.TopCenter).padding(top = 40.dp)
                    .graphicsLayer { alpha = engine.bonusFeedback; translationY = -30f * (1f - engine.bonusFeedback) }, color = Lime, fontWeight = FontWeight.Black, fontSize = 24.sp)
            }
            if (engine.bubbleMilestoneFeedback > 0f) {
                Text(gameText("5 BALONCUK • BONUS +25", "5 BUBBLES • BONUS +25"),
                    Modifier.align(Alignment.TopCenter).padding(top = 72.dp).background(Color(0xFF183B43), RoundedCornerShape(16.dp)).padding(12.dp),
                    color = Color(0xFFFFE69C), fontWeight = FontWeight.Bold)
            }
            if (engine.bubbleFeedback > 0f) {
                Text(gameText("BALONCUK", "BUBBLE") + " +${GameplayRules.BUBBLE_POINTS}",
                    Modifier.align(Alignment.TopCenter).padding(top = 76.dp).graphicsLayer {
                        alpha = engine.bubbleFeedback
                        translationY = -24f * (1f - engine.bubbleFeedback)
                    }, color = Color(0xFFDCF9FF), fontSize = 18.sp, fontWeight = FontWeight.Black)
            }
            when (engine.state) {
                GameStatus.PAUSED -> PauseOverlay(
                    onResume = {
                        engine.resume()
                        frameVersion++
                    },
                    onMenu = { finishRound(onExitToMenu) }
                )

                GameStatus.GAME_OVER -> GameOverOverlay(
                    competitionSummary = if (engine.ranked && !engine.reviveUsed)
                        gameText("Bu tur bitince skorun dünya sıralamasına gönderilecek. Reklamla devam edersen kişisel rekor olarak kalır.", "Finishing this run submits your score to the world rankings. Continuing with an ad makes it a personal result.")
                        else gameText("Bu skor kişisel rekorlarında saklanır.", "This score is saved in your personal records."),
                    dailyTaskSummary = progress.tasks.advance(engine.score, engine.combo.events, true).let {
                        gameText("Günlük görevler", "Daily tasks") + " • ${it.completed.count { done -> done }}/3 ★"
                    },
                    runStars = runStars,
                    starsDoubled = starsDoubled,
                    starRewardReady = reward?.ready == true,
                    onDoubleStars = {
                        rewardAttempted = true
                        reward?.show(onEarned = {
                            finalizeRound()
                            starsDoubled = progress.awardRunStars(starRunId, runStars, doubled = true)
                        }) { frameVersion++ }
                    },
                    timedOut = engine.mode == GameMode.TIME_ATTACK && engine.remainingSeconds <= 0f,
                    score = engine.score,
                    highScore = highScore,
                    previousBest = roundBest,
                    dailyTarget = dailyTarget,
                    showContinue = (engine.mode != GameMode.TIME_ATTACK || engine.remainingSeconds > 0f) && !engine.reviveUsed && !roundFinalized && reward?.configured == true,
                    continueReady = reward?.ready == true,
                    busy = transitioning || reward?.showing == true,
                    continueMessage = reward?.message,
                    onContinue = {
                        if (engine.state == GameStatus.GAME_OVER && !engine.reviveUsed) {
                            rewardAttempted = true
                            reward?.show { earned ->
                                if (earned) engine.reviveAfterReward()
                                frameVersion++
                            }
                        }
                    },
                    onRestart = {
                        finishRound {
                            roundBest = highScore
                            Telemetry.emit("retry_clicked", "mode" to engine.mode)
                            rankedOwner = competition?.rankedOwner(engine.mode)
                            engine.ranked = rankedOwner != null
                            engine.earlyLosses = progress.earlyLosses
                            engine.reset()
                            countdown = 3
                            starRunId = java.util.UUID.randomUUID().toString()
                            starsDoubled = false
                            roundFinalized = false
                            rewardAttempted = false
                            frameVersion++
                        }
                    },
                    onMenu = { finishRound(onExitToMenu) },
                    onShare = if (engine.score > 0) {
                        { shareChallenge(context, engine.score, engine.mode) }
                    } else null
                )

                GameStatus.RUNNING -> Unit
            }
        }
        BannerPanel(activity)
    }
}

@Composable
private fun ScoreBar(
    score: Int, highScore: Int, timed: Boolean, remaining: Int,
    goalProgress: Float, ranked: Boolean, status: String,
    onMenu: () -> Unit, onPause: () -> Unit
) {
    val timeColor = if (remaining <= 10) Color(0xFFFFA980) else Color(0xFFFFD087)
    Column(Modifier.fillMaxWidth().background(Color(0xFF112B29))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)
                .semantics { contentDescription = gameText("Ana menü", "Main menu") }) {
                Box(Modifier.size(38.dp).background(Color.White.copy(alpha = .08f), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text("←", color = Cream, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                }
            }
            ScoreChip(gameText("PUAN", "SCORE"), score.toString(), Cream, Modifier.weight(1f))
            if (timed) ScoreChip(gameText("SÜRE", "TIME"), "${remaining}s", timeColor, Modifier.weight(1f))
            ScoreChip(gameText("REKOR", "BEST"), highScore.toString(), Lime, Modifier.weight(1f))
            IconButton(onClick = onPause, modifier = Modifier.size(48.dp)
                .semantics { contentDescription = gameText("Duraklat", "Pause") }) {
                Box(Modifier.size(38.dp).background(Color.White.copy(alpha = .08f), CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text("Ⅱ", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Black)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 15.dp, end = 15.dp, bottom = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (ranked) gameText("SIRALAMALI", "RANKED") else if (timed) gameText("60 SN YARIŞ", "60S RACE") else gameText("SONSUZ KOŞU", "ENDLESS"),
                modifier = Modifier.weight(1f), color = if (timed) timeColor else Lime,
                fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp)
            Text(status, modifier = Modifier.weight(1f), color = Cream.copy(alpha = .75f), fontSize = 11.sp, textAlign = TextAlign.End)
        }
        androidx.compose.material3.LinearProgressIndicator(
            progress = { if (timed) (remaining / 60f).coerceIn(0f, 1f) else goalProgress },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = if (timed) timeColor else Lime, trackColor = DeepGreen
        )
    }
}

@Composable
private fun ScoreChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Cream.copy(alpha = .72f), fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Black, maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}

@Composable
internal fun BoxScope.FrogSprite(engine: GameEngine, frog: ImageBitmap, frameClock: IntState, frogFilter: ColorFilter? = null) {
    // Plain mutable engine fields require an observable frame before taking a render snapshot.
    frameClock.intValue
    val position = IntOffset(engine.player.x.roundToInt(), engine.player.y.roundToInt())
    val visible = engine.state != GameStatus.GAME_OVER
    val density = LocalDensity.current
    val frogSize = with(density) { engine.player.size.toDp() }
    val stretch = 1f + engine.jumpFeedback * 0.12f
    val rotation = (engine.player.velocityY / 38f).coerceIn(-16f, 18f)
    Image(
        bitmap = frog,
        contentDescription = "Frog",
        colorFilter = frogFilter,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset {
                position
            }
            .size(frogSize)
            .graphicsLayer {
                alpha = if (visible) 1f else 0f
                scaleX = 1f / stretch
                scaleY = stretch
                rotationZ = rotation
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.82f)
            }
    )
}

@Composable
private fun BoxScope.TapHint(engine: GameEngine, frameClock: IntState) {
    frameClock.intValue
    val playerX = engine.player.x
    val playerY = engine.player.y
    val playerSize = engine.player.size
    val density = LocalDensity.current
    val widthPx = with(density) { 112.dp.toPx() }
    val heightPx = with(density) { 54.dp.toPx() }
    val pulse = (0.66f + sin(engine.roundAge * 9f) * 0.28f).coerceIn(0.35f, 1f)
    Column(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (playerX + playerSize / 2f - widthPx / 2f).roundToInt(),
                    y = max(8f, playerY - heightPx - 12f).roundToInt()
                )
            }
            .graphicsLayer {
                alpha = pulse
                scaleX = 0.96f + pulse * 0.04f
                scaleY = 0.96f + pulse * 0.04f
                shadowElevation = 10f
            }
            .background(Color.White.copy(alpha = 0.94f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(gameText("DOKUN", "TAP!"), color = DeepGreen, fontWeight = FontWeight.Black, fontSize = 18.sp)
        Text(gameText("ZIPLAMAK İÇİN", "TO JUMP"), color = Ink.copy(alpha = 0.68f), fontWeight = FontWeight.Bold, fontSize = 9.sp)
    }
}

@Composable
private fun GameplayCanvas(engine: GameEngine, frameClock: IntState, style: FrogStyle = FrogStyle.GREEN) {
    val bonusPaint = remember { android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE; textAlign = android.graphics.Paint.Align.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        setShadowLayer(3f, 0f, 1f, android.graphics.Color.DKGRAY)
    } }
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Observe in the draw phase so retained engine instances still redraw every frame.
        frameClock.intValue
        drawSky(engine.roundAge)
        drawHills()
        drawRect(Color(0xFF071626).copy(alpha = ((engine.roundAge - 45f) / 90f).coerceIn(0f,1f) * 0.5f))
        engine.platforms.forEach { obstacle ->
            when (obstacle.type) {
                ObstacleType.GRASS -> drawGrassPlatform(obstacle)
                ObstacleType.BIRD -> drawBirdObstacle(obstacle, engine.roundAge)
                ObstacleType.BEE -> drawBeeObstacle(obstacle, engine.roundAge)
                ObstacleType.BAT -> drawBatObstacle(obstacle, engine.roundAge)
                ObstacleType.FIREFLY -> drawFireflyObstacle(obstacle, engine.roundAge)
            }
        }
        engine.bubbles.forEach { bubble ->
            val center = Offset(bubble.x, bubble.y)
            val r = bubble.radius
            val shimmer = 0.6f + 0.2f * sin(engine.roundAge * 4f)
            drawCircle(Color(0xFFFFD866).copy(alpha = 0.16f * shimmer), r * 1.45f, center)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFB7F5FF), Color(0xFF46C5E5).copy(alpha = 0.6f)), center, r), r, center)
            drawCircle(Color(0xFFFFE69C), r, center, style = Stroke(width = r * 0.14f))
            val star = Path().apply {
                repeat(8) { i ->
                    val angle = i * Math.PI / 4 - Math.PI / 2
                    val length = r * if (i % 2 == 0) 0.6f else 0.26f
                    val x = center.x + (kotlin.math.cos(angle) * length).toFloat()
                    val y = center.y + (sin(angle) * length).toFloat()
                    if (i == 0) moveTo(x,y) else lineTo(x,y)
                }
                close()
            }
            drawPath(star, Color(0xFFFFF2B8))
            drawCircle(Color.White.copy(alpha = 0.95f), r * 0.14f, center + Offset(-r * 0.4f, -r * 0.4f))
            bonusPaint.textSize = r * 0.72f
            drawContext.canvas.nativeCanvas.drawText("+10", center.x, center.y - r * 1.2f, bonusPaint)
        }
        if (engine.bubbleFeedback > 0f) {
            val progress = 1f - engine.bubbleFeedback
            val center = Offset(engine.bubblePopX, engine.bubblePopY)
            drawCircle(Color(0xFFDCF9FF).copy(alpha = engine.bubbleFeedback),
                engine.player.size * (0.25f + progress * 0.5f), center, style = Stroke(width = 2f))
            repeat(6) { index ->
                val angle = index * Math.PI / 3.0
                val distance = engine.player.size * (0.25f + progress * 0.65f)
                drawCircle(Color.White.copy(alpha = engine.bubbleFeedback), engine.player.size * 0.045f,
                    center + Offset((kotlin.math.cos(angle) * distance).toFloat(), (sin(angle) * distance).toFloat()))
            }
        }
        drawFrogLimbs(engine, style)
        if (engine.protectionSeconds > 0f) {
            drawCircle(Color(0xFFCBF578), engine.player.size * 0.85f,
                Offset(engine.player.x + engine.player.size / 2f, engine.player.y + engine.player.size / 2f),
                style = Stroke(width = 4f))
        }

        if (engine.jumpFeedback > 0f) {
            val alpha = engine.jumpFeedback * 0.28f
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = engine.player.size * (1.1f - engine.jumpFeedback * 0.25f),
                center = Offset(
                    engine.player.x + engine.player.size / 2f,
                    engine.player.y + engine.player.size / 2f
                ),
                style = Stroke(width = 5f)
            )
        }
        if (engine.crashFeedback > 0f) {
            val center = Offset(
                engine.player.x + engine.player.size / 2f,
                engine.player.y + engine.player.size / 2f
            )
            repeat(8) { index ->
                val direction = index * (Math.PI * 2.0 / 8.0)
                val distance = engine.player.size * (1f - engine.crashFeedback) * 1.25f
                drawCircle(
                    color = if (index % 2 == 0) Color(0xFFFFD166) else Color(0xFFEF476F),
                    radius = 4f + engine.crashFeedback * 5f,
                    center = center + Offset(
                        x = (kotlin.math.cos(direction) * distance).toFloat(),
                        y = (kotlin.math.sin(direction) * distance).toFloat()
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawFrogLimbs(engine: GameEngine, style: FrogStyle) {
    if (engine.state == GameStatus.GAME_OVER) return
    val extension = (
        (-engine.player.velocityY / 690f).coerceIn(0f, 1f) * 0.7f +
            engine.jumpFeedback * 0.3f
        ).coerceIn(0f, 1f)
    if (extension < 0.04f) return

    val size = engine.player.size
    val left = engine.player.x
    val top = engine.player.y
    val limbColor = style.color(Color(0xFF69C934))
    val footColor = style.color(Color(0xFFD7F04B))
    val stroke = size * 0.12f
    val armSpread = size * (0.12f + extension * 0.32f)
    val legSpread = size * (0.12f + extension * 0.38f)

    val leftHand = Offset(left - armSpread, top + size * 0.48f)
    val rightHand = Offset(left + size + armSpread, top + size * 0.48f)
    val leftFoot = Offset(left + size * 0.23f - legSpread, top + size * 0.92f)
    val rightFoot = Offset(left + size * 0.77f + legSpread, top + size * 0.92f)
    drawLine(
        limbColor,
        Offset(left + size * 0.26f, top + size * 0.54f),
        leftHand,
        stroke,
        StrokeCap.Round
    )
    drawLine(
        limbColor,
        Offset(left + size * 0.74f, top + size * 0.54f),
        rightHand,
        stroke,
        StrokeCap.Round
    )
    drawLine(
        limbColor,
        Offset(left + size * 0.35f, top + size * 0.78f),
        leftFoot,
        stroke * 1.08f,
        StrokeCap.Round
    )
    drawLine(
        limbColor,
        Offset(left + size * 0.65f, top + size * 0.78f),
        rightFoot,
        stroke * 1.08f,
        StrokeCap.Round
    )
    listOf(leftHand, rightHand, leftFoot, rightFoot).forEach {
        drawCircle(footColor, size * 0.075f, it)
    }
}

private fun DrawScope.drawSky(age: Float = 0f) {
    val twilight = (age / 100f).coerceIn(0f, 1f)
    val top = lerp(SkyTop, Color(0xFF132641), twilight)
    val bottom = lerp(SkyBottom, Color(0xFF475D73), twilight)
    drawRect(Brush.verticalGradient(listOf(top, bottom, Color(0xFF37645F))))
    val moon = Offset(size.width * .77f, size.height * .20f)
    val radius = min(size.width, size.height) * .10f
    drawCircle(Brush.radialGradient(listOf(Color(0xFFD8ECA3).copy(alpha = .22f), Color.Transparent),
        moon, radius * 2.7f), radius * 2.7f, moon)
    drawCircle(Color(0xFFDCE6B1).copy(alpha = .68f), radius, moon)
    repeat(26) { i ->
        val x = ((i * 37 + 11) % 101) / 101f * size.width
        val y = ((i * 23 + 7) % 83) / 100f * size.height * .71f
        drawCircle(Color(0xFFE0F0B3).copy(alpha = .10f + i % 4 * .045f),
            (1 + i % 3 * .3f).dp.toPx(), Offset(x, y))
    }
}

private fun DrawScope.drawHills() {
    fun hill(level: Float, arc: Float, color: Color) {
        val h = size.height; val w = size.width
        val path = Path().apply {
            moveTo(0f, h * level)
            cubicTo(w * .16f, h * (level - arc), w * .32f, h * (level - arc), w * .56f, h * level)
            cubicTo(w * .72f, h * (level + arc * .2f), w * .86f, h * (level - arc * .6f), w, h * (level - arc * .25f))
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(path, color)
    }
    hill(.61f, .18f, Color(0xFF436E65))
    hill(.73f, .11f, Color(0xFF32605A))
    hill(.84f, .10f, Color(0xFF26524D))
    val water = size.height * .86f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF345F58), Color(0xFF163936)), startY = water, endY = size.height),
        Offset(0f, water), Size(size.width, size.height - water))
    repeat(15) { i ->
        val x = ((i * 27 + 9) % 100) / 100f * size.width
        val y = water + (i % 9) * size.height * .015f
        drawLine(Color(0xFFB3D9BF).copy(alpha = .16f), Offset(x, y), Offset(x + size.width * (.025f + i % 4 * .022f), y),
            strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
    }
    repeat(12) { i ->
        val x = size.width * (if (i < 6) i * .017f else .90f + (i - 6) * .018f)
        val base = size.height * (.92f + i % 3 * .025f)
        val sway = if (i < 6) 1 else -1
        val tip = Offset(x + sway * size.width * .037f, base - size.height * (.035f + i % 4 * .017f))
        drawLine(Color(0xFF173B35), Offset(x, base), tip, (1.2f + i % 3 * .7f).dp.toPx(), StrokeCap.Round)
        if (i % 3 == 0) drawCircle(Color(0xFF244B3F), 2.5.dp.toPx(), tip)
    }
}

private fun DrawScope.drawGrassPlatform(platform: PlatformState) {
    if (platform.x + platform.width < 0f || platform.x > size.width) return
    val x = platform.x; val y = platform.y
    val depth = platform.height
    val width = platform.width
    if (depth <= 0f || width <= 0f) return
    val lip = min(depth * .5f, 10.dp.toPx())
    val corner = CornerRadius(lip * .5f)
    drawRoundRect(Color(0xFF183933), Offset(x, y + 2.dp.toPx()), Size(width, depth), corner)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF41705B), Earth), y, y + depth),
        Offset(x, y), Size(width, depth), corner)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFD8E8A1), GrassGreen), y, y + lip),
        Offset(x, y), Size(width, lip), corner)
    val spacing = 18.dp.toPx()
    val start = ((-x) / spacing).toInt().coerceAtLeast(0)
    val end = min((width / spacing).toInt(), ((size.width - x) / spacing).toInt() + 1)
    for (i in start until end) {
        val notchX = x + (i + .5f) * spacing
        drawLine(Color(0xFF173F39).copy(alpha = .54f), Offset(notchX, y + lip * 1.13f),
            Offset(notchX + 2.dp.toPx(), y + min(depth, lip * 1.65f)), 1.dp.toPx(), StrokeCap.Round)
    }
}

private fun DrawScope.drawBirdObstacle(bird: PlatformState, roundAge: Float) {
    if (bird.x + bird.width < 0f || bird.x > size.width) {
        return
    }
    val flap = sin(roundAge * 12f + bird.id) * bird.height * 0.23f
    val center = Offset(bird.x + bird.width / 2f, bird.y + bird.height / 2f)
    val bodyColor = Color(0xFF5B4BC4)
    val wingColor = Color(0xFF8B7DE5)
    drawOval(
        color = bodyColor,
        topLeft = Offset(bird.x + bird.width * 0.18f, bird.y + bird.height * 0.18f),
        size = Size(bird.width * 0.66f, bird.height * 0.64f)
    )
    val leftWing = Path().apply {
        moveTo(center.x - bird.width * 0.08f, center.y)
        quadraticTo(
            bird.x + bird.width * 0.08f,
            bird.y - flap,
            bird.x + bird.width * 0.04f,
            bird.y + bird.height * 0.12f
        )
        quadraticTo(
            bird.x + bird.width * 0.25f,
            bird.y + bird.height * 0.35f,
            center.x - bird.width * 0.08f,
            center.y
        )
        close()
    }
    val rightWing = Path().apply {
        moveTo(center.x + bird.width * 0.08f, center.y)
        quadraticTo(
            bird.x + bird.width * 0.92f,
            bird.y + flap,
            bird.x + bird.width * 0.96f,
            bird.y + bird.height * 0.12f
        )
        quadraticTo(
            bird.x + bird.width * 0.75f,
            bird.y + bird.height * 0.35f,
            center.x + bird.width * 0.08f,
            center.y
        )
        close()
    }
    drawPath(leftWing, wingColor)
    drawPath(rightWing, wingColor)
    drawCircle(Color.White, bird.height * 0.12f, center + Offset(bird.width * 0.18f, -bird.height * 0.12f))
    drawCircle(Ink, bird.height * 0.055f, center + Offset(bird.width * 0.2f, -bird.height * 0.12f))
    val beak = Path().apply {
        moveTo(bird.x + bird.width * 0.84f, center.y)
        lineTo(bird.x + bird.width, center.y + bird.height * 0.1f)
        lineTo(bird.x + bird.width * 0.84f, center.y + bird.height * 0.18f)
        close()
    }
    drawPath(beak, Color(0xFFFFC857))
}

private fun DrawScope.drawBeeObstacle(bee: PlatformState, roundAge: Float) {
    if (bee.x + bee.width < 0f || bee.x > size.width) return
    val bob = sin(roundAge * 9f + bee.id) * bee.height * 0.08f
    val center = Offset(bee.x + bee.width / 2f, bee.y + bee.height / 2f + bob)
    val wingLift = sin(roundAge * 22f + bee.id) * bee.height * 0.12f
    drawOval(
        Color.White.copy(alpha = 0.78f),
        center - Offset(bee.width * 0.28f, bee.height * 0.48f + wingLift),
        Size(bee.width * 0.32f, bee.height * 0.46f)
    )
    drawOval(
        Color.White.copy(alpha = 0.78f),
        center + Offset(bee.width * 0.02f, -bee.height * 0.48f - wingLift),
        Size(bee.width * 0.32f, bee.height * 0.46f)
    )
    drawOval(
        Color(0xFFFFC928),
        center - Offset(bee.width * 0.34f, bee.height * 0.24f),
        Size(bee.width * 0.68f, bee.height * 0.48f)
    )
    repeat(3) { stripe ->
        drawLine(
            Ink,
            Offset(center.x - bee.width * 0.14f + stripe * bee.width * 0.14f, center.y - bee.height * 0.2f),
            Offset(center.x - bee.width * 0.14f + stripe * bee.width * 0.14f, center.y + bee.height * 0.2f),
            bee.width * 0.06f,
            StrokeCap.Round
        )
    }
    drawCircle(Ink, bee.height * 0.055f, center + Offset(bee.width * 0.22f, -bee.height * 0.07f))
}

private fun DrawScope.drawBatObstacle(bat: PlatformState, roundAge: Float) {
    if (bat.x + bat.width < 0f || bat.x > size.width) return
    val center = Offset(bat.x + bat.width / 2f, bat.y + bat.height / 2f)
    val flap = sin(roundAge * 11f + bat.id) * bat.height * 0.28f
    val wingColor = Color(0xFF513A79)
    val leftWing = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
            bat.x + bat.width * 0.3f, bat.y + flap,
            bat.x + bat.width * 0.08f, bat.y + bat.height * 0.12f,
            bat.x, bat.y + bat.height * 0.55f
        )
        quadraticTo(bat.x + bat.width * 0.24f, bat.y + bat.height * 0.42f, center.x, center.y)
        close()
    }
    val rightWing = Path().apply {
        moveTo(center.x, center.y)
        cubicTo(
            bat.x + bat.width * 0.7f, bat.y - flap,
            bat.x + bat.width * 0.92f, bat.y + bat.height * 0.12f,
            bat.x + bat.width, bat.y + bat.height * 0.55f
        )
        quadraticTo(bat.x + bat.width * 0.76f, bat.y + bat.height * 0.42f, center.x, center.y)
        close()
    }
    drawPath(leftWing, wingColor)
    drawPath(rightWing, wingColor)
    drawOval(
        Color(0xFF34244F),
        center - Offset(bat.width * 0.14f, bat.height * 0.28f),
        Size(bat.width * 0.28f, bat.height * 0.56f)
    )
    drawCircle(Color(0xFFFFD166), bat.height * 0.045f, center + Offset(-bat.width * 0.05f, -bat.height * 0.08f))
    drawCircle(Color(0xFFFFD166), bat.height * 0.045f, center + Offset(bat.width * 0.05f, -bat.height * 0.08f))
}

private fun DrawScope.drawFireflyObstacle(firefly: PlatformState, roundAge: Float) {
    if (firefly.x + firefly.width < 0f || firefly.x > size.width) return
    val pulse = 0.65f + sin(roundAge * 7f + firefly.id) * 0.25f
    val center = Offset(
        firefly.x + firefly.width / 2f,
        firefly.y + firefly.height / 2f + sin(roundAge * 5f + firefly.id) * firefly.height * 0.12f
    )
    drawCircle(Color(0xFFFFF176).copy(alpha = 0.12f * pulse), firefly.width * 0.7f, center)
    drawCircle(Color(0xFFFFE04B).copy(alpha = 0.3f * pulse), firefly.width * 0.45f, center)
    drawOval(
        Color(0xFF213A3A),
        center - Offset(firefly.width * 0.22f, firefly.height * 0.24f),
        Size(firefly.width * 0.44f, firefly.height * 0.48f)
    )
    drawOval(
        Color(0xFFFFF176),
        center + Offset(-firefly.width * 0.16f, firefly.height * 0.03f),
        Size(firefly.width * 0.32f, firefly.height * 0.23f)
    )
    val wing = Color(0xFFD8F8FF).copy(alpha = 0.72f)
    drawOval(wing, center + Offset(-firefly.width * 0.38f, -firefly.height * 0.28f), Size(firefly.width * 0.32f, firefly.height * 0.34f))
    drawOval(wing, center + Offset(firefly.width * 0.06f, -firefly.height * 0.28f), Size(firefly.width * 0.32f, firefly.height * 0.34f))
}

@Composable
private fun PauseOverlay(onResume: () -> Unit, onMenu: () -> Unit) {
    CenterOverlay(gameText("DURAKLATILDI", "PAUSED"), gameText("Sıradaki zıplayış seni bekliyor.", "Your hop is waiting.")) { compact ->
        if (compact) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(gameText("DEVAM ET", "RESUME"), onResume, compact = true, modifier = Modifier.weight(1f))
                SecondaryButton(gameText("ANA MENÜ", "MAIN MENU"), onMenu, compact = true, modifier = Modifier.weight(1f), dark = true)
            }
        } else {
            PrimaryButton(gameText("DEVAM ET", "RESUME"), onResume)
            Spacer(Modifier.height(8.dp))
            SecondaryButton(gameText("ANA MENÜ", "MAIN MENU"), onMenu, dark = true)
        }
    }
}

@Composable
private fun GameOverOverlay(
    competitionSummary: String = "",
    dailyTaskSummary: String = "",
    runStars: Int = 0,
    starsDoubled: Boolean = false,
    starRewardReady: Boolean = false,
    onDoubleStars: () -> Unit = {},
    timedOut: Boolean = false,
    score: Int,
    highScore: Int,
    previousBest: Int,
    dailyTarget: Int,
    showContinue: Boolean,
    continueReady: Boolean,
    busy: Boolean,
    continueMessage: String?,
    onContinue: () -> Unit,
    onRestart: () -> Unit,
    onMenu: () -> Unit,
    onShare: (() -> Unit)? = null
) {
    var actionsReady by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(650); actionsReady = true }
    val headline = when {
        score > previousBest -> gameText("Yeni rekor!", "New personal best!")
        timedOut -> gameText("Süre tamamlandı", "Time complete")
        else -> gameText("Tur tamamlandı", "Run complete")
    }
    CenterOverlay(headline, gameText("HER ZIPLAYIŞ SAYILIR", "EVERY HOP COUNTS")) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF24433B), RoundedCornerShape(16.dp)).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly) {
            ScoreChip(gameText("TUR PUANI", "RUN SCORE"), score.toString(), Cream, Modifier.weight(1f))
            ScoreChip(gameText("REKOR", "BEST"), highScore.toString(), Lime, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Text(if (score >= dailyTarget) gameText("Günlük hedef tamamlandı!", "Daily goal reached!")
            else gameText("Günlük hedef: $dailyTarget puan", "Daily goal: $dailyTarget points"),
            color = Cream, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(9.dp))
        PrimaryButton(gameText("TEKRAR OYNA", "ONE MORE TRY"), onRestart, enabled = !busy && actionsReady)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = onMenu, enabled = !busy && actionsReady) {
                Text(gameText("ANA MENÜ", "MAIN MENU"), color = Cream)
            }
            if (onShare != null) {
                TextButton(onClick = onShare, enabled = !busy && actionsReady) {
                    Text(gameText("SKORU PAYLAŞ", "SHARE SCORE"), color = Lime)
                }
            }
        }
        if (showContinue) {
            Spacer(Modifier.height(8.dp))
            SecondaryButton(
                if (continueReady) gameText("REKLAM İZLE • DEVAM ET", "WATCH AD • CONTINUE ONCE")
                else gameText("DEVAM REKLAMI HAZIRLANIYOR…", "PREPARING CONTINUE AD…"),
                onContinue, enabled = continueReady && !busy && actionsReady, dark = true)
            Text(gameText("Puanı koru • 3 saniye kalkan • Turda bir kez", "Keep score • 3-second shield • Once per run"),
                color = Cream.copy(alpha = .75f), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 4.dp))
            continueMessage?.let { Text(it, color = Cream, fontSize = 11.sp, textAlign = TextAlign.Center) }
        }
        if (runStars > 0) {
            Spacer(Modifier.height(8.dp))
            Text(gameText("Tur ödülü", "Run reward") + " • ${runStars * if (starsDoubled) 2 else 1} ★", color = Lime)
            if (!starsDoubled) {
                SecondaryButton(gameText("REKLAM İZLE • ${runStars * 2} ★ AL", "WATCH AD • GET ${runStars * 2} ★"),
                    onDoubleStars, enabled = starRewardReady && !busy && actionsReady, dark = true)
                Text(gameText("Bu turu bitirir; puanın değişmez.", "Finishes the run; score stays the same."),
                    color = Cream.copy(alpha = .72f), fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(dailyTaskSummary, color = Lime, fontSize = 11.sp, textAlign = TextAlign.Center)
        Text(competitionSummary, color = Cream.copy(alpha = .72f), fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun CenterOverlay(
    title: String,
    subtitle: String,
    actions: @Composable ColumnScope.(Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Ink.copy(alpha = 0.66f)),
        contentAlignment = Alignment.Center
    ) {
        val compact = maxHeight < 300.dp
        Card(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth().padding(if (compact) 8.dp else 28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF112D29)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFF47685A)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(if (compact) 12.dp else 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    title,
                    color = Cream,
                    fontSize = if (compact) 22.sp else 31.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Text(subtitle, color = Lime.copy(alpha = .84f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 14.sp)
                Spacer(Modifier.height(if (compact) 10.dp else 22.dp))
                actions(compact)
            }
        }
    }
}

@Composable
private fun ScenicBackground(content: @Composable BoxScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawSky()
            drawHills()
            drawGrassPlatform(
                PlatformState(
                    id = 0,
                    x = -20f,
                    y = size.height * 0.91f,
                    width = size.width + 40f,
                    height = size.height * 0.12f
                )
            )
        }
        content()
    }
}

@Composable
private fun rememberFrogBitmap(): ImageBitmap {
    val resources = LocalResources.current
    return remember {
        val options = BitmapFactory.Options().apply {
            inScaled = false
        }
        (BitmapFactory.decodeResource(resources, R.drawable.player, options)
            ?: Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)).asImageBitmap()
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, compact: Boolean = false, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 48.dp else 55.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
        shape = RoundedCornerShape(22.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 2.dp,
            pressedElevation = 2.dp,
            focusedElevation = 3.dp,
            hoveredElevation = 4.dp
        )
    ) {
        Text(text, fontSize = if (compact) 14.sp else 18.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun MenuTextButton(text: String, onClick: () -> Unit, color: Color = Ink) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, compact: Boolean = false, modifier: Modifier = Modifier, dark: Boolean = false) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = if (compact) 48.dp else 50.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = if (dark) Cream else Ink),
        border = BorderStroke(1.dp, (if (dark) Cream else Ink).copy(alpha = if (enabled) .36f else .16f))
    ) {
        Text(text, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = if (compact) 12.sp else 14.sp)
    }
}

@Composable
private fun SoundToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = 0.78f))
            .padding(start = 13.dp, end = 7.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(horizontalAlignment = Alignment.End) {
            Text("SOUND", color = Ink.copy(alpha = 0.62f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                if (checked) "ON" else "OFF",
                color = if (checked) DeepGreen else Color(0xFFC43C4D),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF2DAA61),
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD64B5F),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun BannerPanel(activity: MainActivity?) {
    if (activity == null) return
    Box(
        modifier = Modifier.fillMaxWidth().height(58.dp).background(Ink),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = if (context.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0)
                        "ca-app-pub-3940256099942544/6300978111" else ADMOB_BANNER_AD_UNIT_ID
                    loadAd(AdRequest.Builder().build())
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            onRelease = { adView -> adView.destroy() }
        )
    }
}
