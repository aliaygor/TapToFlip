package com.aliaygor.taptoflip

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import kotlinx.coroutines.delay
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.android.gms.games.leaderboard.LeaderboardVariant
import kotlin.math.cos
import kotlin.math.sin

private val Forest = Color(0xFF102923)
private val SurfaceDark = Color(0xFF17352F)
private val Mint = Color(0xFFDDF487)
private val Soft = Color(0xFFC0D4C9)

@Composable
internal fun HomeLanding(
    frog: ImageBitmap, style: FrogStyle, best: Int, sound: Boolean,
    challenge: FriendChallenge?, onDismissChallenge: () -> Unit,
    onPlay: () -> Unit, onAccount: () -> Unit, onRankings: () -> Unit,
    onRecords: () -> Unit, onHelp: () -> Unit, onTasks: () -> Unit,
    onAppearance: () -> Unit, onSound: () -> Unit, onShare: () -> Unit, onRate: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Forest)) {
        val activity = androidx.activity.compose.LocalActivity.current as? MainActivity
        val heroHeight = (maxHeight * .34f).coerceIn(150.dp, 290.dp)
        Image(painterResource(R.drawable.home_landscape), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0f to Forest.copy(alpha = .28f), .32f to Color.Transparent,
            .58f to Forest.copy(alpha = .78f), 1f to Forest)))
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = 500.dp).fillMaxSize()
            .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("TAP TO FLIP", Modifier.weight(1f), color = Color.White,
                    fontWeight = FontWeight.Black, fontSize = 13.sp, letterSpacing = 2.sp)
                IconButton(onClick = onSound, modifier = Modifier.semantics {
                    contentDescription = if (sound) gameText("Sesi kapat", "Mute sound") else gameText("Sesi aç", "Unmute sound")
                }) {
                    Box(Modifier.size(24.dp)) { SoundIcon(sound) }
                }
                IconButton(onClick = onAccount) {
                    Icon(Icons.Default.AccountCircle, gameText("Profil", "Profile"), tint = Color.White)
                }
            }
            Box(Modifier.fillMaxWidth().height(heroHeight), contentAlignment = Alignment.Center) {
                Image(styledFrogBitmap(frog, style), null, Modifier.size(heroHeight * .60f),
                    contentScale = ContentScale.Fit, colorFilter = style.filter())
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("TapToFlip", color = Color.White, fontSize = 43.sp, fontWeight = FontWeight.Black)
                Text(gameText("Dokun. Sıçra. Rekorunu kır.", "Tap. Hop. Beat your best."),
                    color = Soft, fontSize = 15.sp, textAlign = TextAlign.Center)
            }
            if (challenge != null) {
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SurfaceDark)
                    .padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(gameText("Arkadaşının hedefi", "Friend's target") + "  •  ${challenge.score}",
                        Modifier.weight(1f), color = Mint, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    TextButton(onClick = onDismissChallenge) { Text(gameText("Kapat", "Dismiss"), color = Soft) }
                }
            }
            Button(onClick = onPlay, modifier = Modifier.fillMaxWidth().height(60.dp).testTag("home-play"),
                shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Forest)) {
                Icon(Icons.Default.PlayArrow, null, Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(gameText("OYUNA BAŞLA", "LET'S PLAY"), fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LandingAction(gameText("Sıralama", "Rankings"), Modifier.weight(1f), onRankings)
                LandingAction(gameText("Rekorum", "My best") + "  $best", Modifier.weight(1f), onRecords)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onHelp) { Text(gameText("Nasıl oynanır", "How to play"), color = Soft, fontSize = 12.sp) }
                TextButton(onClick = onTasks) { Text(gameText("Görevler", "Tasks"), color = Soft, fontSize = 12.sp) }
                IconButton(onClick = onAppearance) { Icon(Icons.Default.Settings, gameText("Görünüm", "Appearance"), tint = Soft) }
                TextButton(onClick = onShare) {
                    Icon(Icons.Default.Share, null, Modifier.size(18.dp), tint = Soft)
                    Spacer(Modifier.width(4.dp))
                    Text(gameText("Davet et", "Invite"), color = Soft, fontSize = 12.sp)
                }
            }
            TextButton(onClick = onRate, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(gameText("TapToFlip’i değerlendir", "Rate TapToFlip"), color = Soft, fontSize = 12.sp)
            }
            if (activity != null) {
                var visible by remember { mutableStateOf(false) }
                var loadBanner by remember { mutableStateOf(false) }
                LaunchedEffect(visible) {
                    if (visible) { delay(2500); loadBanner = true }
                }
                Column(Modifier.fillMaxWidth().height(74.dp).onGloballyPositioned {
                    if (it.boundsInWindow().height > 0f) visible = true
                }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(gameText("Reklam", "Advertisement"), color = Soft, fontSize = 10.sp)
                    if (loadBanner) BannerPanel(activity)
                }
            }
        }
    }
}

@Composable
private fun SoundIcon(enabled: Boolean) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val speaker = Path().apply {
            moveTo(w * .12f, h * .38f); lineTo(w * .32f, h * .38f)
            lineTo(w * .57f, h * .16f); lineTo(w * .57f, h * .84f)
            lineTo(w * .32f, h * .62f); lineTo(w * .12f, h * .62f); close()
        }
        drawPath(speaker, Color.White)
        if (enabled) {
            drawArc(Color.White, -55f, 110f, false, Offset(w * .35f, h * .27f),
                androidx.compose.ui.geometry.Size(w * .42f, h * .46f), style = Stroke(w * .07f))
            drawArc(Color.White, -55f, 110f, false, Offset(w * .30f, h * .10f),
                androidx.compose.ui.geometry.Size(w * .68f, h * .80f), style = Stroke(w * .06f))
        } else {
            drawLine(Color.White, Offset(w * .68f, h * .35f), Offset(w * .94f, h * .65f), w * .07f)
            drawLine(Color.White, Offset(w * .94f, h * .35f), Offset(w * .68f, h * .65f), w * .07f)
        }
    }
}

@Composable
private fun LandingAction(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick, modifier.height(48.dp), shape = RoundedCornerShape(15.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceDark.copy(alpha = .8f), contentColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Soft.copy(alpha = .35f))) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
internal fun ProfileDialog(competition: PlayGamesCompetition, onDismiss: () -> Unit) {
    val connected = competition.enabled && competition.authenticated
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(26.dp), color = SurfaceDark) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ProfileLandscapeHeader(
                    if (connected) competition.playerName else gameText("Oyuncu profili", "Player profile"),
                    if (connected) gameText("Play Games bağlı", "Play Games connected")
                    else gameText("Misafir", "Guest")
                )
                Text(if (connected) gameText("Yeni skorlarını sıralamada görebilirsin.",
                    "Your new scores can appear in the rankings.")
                    else gameText("Skorlarını sıralamada görmek için bir hesapla giriş yap.",
                        "Sign in to save scores and join the rankings."),
                    color = Soft, fontSize = 14.sp, lineHeight = 21.sp)
                competition.message?.let { Text(it, color = Mint, fontSize = 12.sp) }
                if (connected) {
                    OutlinedButton(onClick = { competition.guest() }, modifier = Modifier.fillMaxWidth(), enabled = !competition.busy) {
                        Text(gameText("Misafir olarak oyna", "Play as guest"), color = Color.White)
                    }
                } else {
                    Button(onClick = { competition.join() }, modifier = Modifier.fillMaxWidth(),
                        enabled = !competition.busy && competition.configured,
                        colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Forest)) {
                        if (competition.busy) CircularProgressIndicator(Modifier.size(18.dp), color = Forest, strokeWidth = 2.dp)
                        else Text(gameText("Play Games ile devam et", "Continue with Play Games"), fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text(gameText("Kapat", "Close"), color = Soft)
                }
            }
        }
    }
}

@Composable
private fun ProfileLandscapeHeader(name: String, status: String) {
    val motionEnabled = remember {
        android.os.Build.VERSION.SDK_INT < 26 || android.animation.ValueAnimator.areAnimatorsEnabled()
    }
    val phase = if (motionEnabled) {
        val transition = rememberInfiniteTransition(label = "Landscape lights")
        transition.animateFloat(0f, 6.2831855f,
            infiniteRepeatable(tween(12000, easing = LinearEasing)), label = "Light movement")
    } else remember { mutableFloatStateOf(0f) }
    Box(Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(18.dp))) {
        Image(painterResource(R.drawable.home_landscape), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Forest.copy(alpha = .08f), Forest.copy(alpha = .32f), Forest.copy(alpha = .94f)))))
        Canvas(Modifier.fillMaxSize()) {
            val t = phase.value
            repeat(15) { i ->
                val x = ((i * 73 % 151) / 151f + sin(t + i * 1.7f) * .025f) * size.width
                val y = ((i * 37 % 89) / 110f + cos(t + i) * .04f) * size.height
                val alpha = (.36f + .22f * sin(t * 2 + i)).coerceIn(.12f, .65f)
                drawCircle(Mint.copy(alpha = alpha * .25f), 5.dp.toPx(), Offset(x, y))
                drawCircle(Mint.copy(alpha = alpha), 1.8.dp.toPx(), Offset(x, y))
            }
        }
        Row(Modifier.align(Alignment.BottomStart).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(Forest.copy(alpha = .85f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AccountCircle, null, Modifier.size(28.dp), tint = Mint)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp, maxLines = 1)
                Text(status, color = Soft, fontSize = 13.sp)
            }
        }
    }
}

@Composable
internal fun RankingsDialog(competition: PlayGamesCompetition, onDismiss: () -> Unit, onProfile: () -> Unit) {
    val connected = competition.enabled && competition.authenticated
    LaunchedEffect(connected) { if (connected) competition.loadDailyRanking(GameMode.CLASSIC) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(26.dp), color = SurfaceDark) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(gameText("Dünya sıralaması", "World rankings"), color = Color.White,
                    fontWeight = FontWeight.Black, fontSize = 22.sp)
                if (!connected) {
                    Text(gameText("Sıralamaya katılmak ve oyuncuları görmek için profilini bağla.",
                        "Connect your profile to see players and join the rankings."), color = Soft, fontSize = 14.sp)
                    Button(onClick = onProfile, modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Mint, contentColor = Forest)) {
                        Text(gameText("Profili bağla", "Connect profile"))
                    }
                } else {
                    Text(gameText("Bugün", "Today") + (competition.ownDailyRank?.let { "  ·  #$it" } ?: ""),
                        color = Mint, fontWeight = FontWeight.Bold)
                    when {
                        competition.dailyLoading -> CircularProgressIndicator(color = Mint)
                        competition.dailyError -> TextButton(onClick = { competition.loadDailyRanking(GameMode.CLASSIC) }) {
                            Text(gameText("Tekrar dene", "Retry"), color = Mint)
                        }
                        competition.dailyRanks.isEmpty() -> Text(gameText("Henüz skor yok.", "No scores yet."), color = Soft)
                        else -> competition.dailyRanks.forEach { entry ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("#${entry.rank}", color = Mint, fontWeight = FontWeight.Bold)
                                Text(entry.name, Modifier.weight(1f).padding(horizontal = 12.dp), color = Color.White, maxLines = 1)
                                Text(entry.score.toString(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedButton(onClick = { competition.openLeaderboard(GameMode.CLASSIC, LeaderboardVariant.TIME_SPAN_ALL_TIME) },
                        modifier = Modifier.fillMaxWidth(), enabled = !competition.busy) {
                        Text(gameText("Tüm zamanları aç", "View all time"), color = Mint)
                    }
                    competition.message?.let { Text(it, color = Mint, fontSize = 12.sp) }
                }
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text(gameText("Kapat", "Close"), color = Soft)
                }
            }
        }
    }
}
