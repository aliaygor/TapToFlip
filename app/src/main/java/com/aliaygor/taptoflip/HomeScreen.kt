package com.aliaygor.taptoflip

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF0C2020)
private val Panel = Color(0xFF173531)
private val Accent = Color(0xFFDDF487)
private val Muted = Color(0xFFB6CDC3)

@Composable
internal fun HomeScreen(
    frog: ImageBitmap,
    progress: PlayerProgress,
    competition: PlayGamesCompetition? = null,
    challenge: FriendChallenge? = null,
    onDismissChallenge: () -> Unit = {},
    soundEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onStart: () -> Unit,
    onHowToPlay: () -> Unit,
    onShare: () -> Unit,
    onRate: () -> Unit = {}
) {
    val homeActivity = androidx.activity.compose.LocalActivity.current as? MainActivity
    LaunchedEffect(competition) { competition?.refresh(); homeActivity?.reviewPrompt?.maybeRequest() }
    var style by remember { mutableStateOf(progress.frogStyle) }
    var previewStyle by remember { mutableStateOf(progress.frogStyle) }
    var unlockVersion by remember { mutableIntStateOf(0) }
    var unlockMessage by remember { mutableStateOf<String?>(null) }
    val reward = homeActivity?.rewardedContinue
    var showAppearance by remember { mutableStateOf(false) }
    var showScores by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    var showRankings by remember { mutableStateOf(false) }
    var showTasks by remember { mutableStateOf(false) }
    HomeLanding(frog, style, progress.best, soundEnabled, challenge, onDismissChallenge,
        onPlay = onStart, onAccount = { showAccount = true }, onRankings = { showRankings = true },
        onRecords = { showScores = true }, onHelp = onHowToPlay, onTasks = { showTasks = true },
        onAppearance = { showAppearance = true }, onSound = { onToggleSound(!soundEnabled) }, onShare = onShare, onRate = onRate)
    if (showAccount && competition != null) ProfileDialog(competition) { showAccount = false }
    if (showRankings && competition != null) RankingsDialog(competition,
        onDismiss = { showRankings = false },
        onProfile = { showRankings = false; showAccount = true })
    if (showAppearance) {
        LaunchedEffect(Unit) { reward?.load() }
        AlertDialog(onDismissRequest = { showAppearance = false }, containerColor = Panel,
            title = { Text(gameText("Kurbağanı seç", "Choose your frog")) },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Image(styledFrogBitmap(frog, previewStyle), gameText("Kurbağa rengi önizlemesi", "Frog color preview"), Modifier.size(120.dp), colorFilter = previewStyle.filter())
                unlockVersion
                FrogStyle.entries.forEach { option ->
                    OutlinedButton(onClick = {
                        previewStyle = option
                        if (progress.frogUnlocked(option)) { style = option; progress.frogStyle = option }
                        unlockMessage = null
                    }, modifier = Modifier.fillMaxWidth(), enabled = reward?.showing != true) {
                        Text(gameText(option.tr, option.en) + if (!progress.frogUnlocked(option)) gameText(" • Kilitli", " • Locked") else if (style == option) " ✓" else "", color = option.color(Accent))
                    }
                }
                if (!progress.frogUnlocked(previewStyle)) {
                    OutlinedButton(onClick = {
                        if (progress.buyFrog(previewStyle)) {
                            progress.frogStyle = previewStyle; style = previewStyle; unlockVersion++
                        }
                    }, enabled = progress.rewardStars >= 20 && reward?.showing != true) {
                        Text(gameText("20 ★ ile aç", "Unlock for 20 ★") + " • ${progress.rewardStars} ★")
                    }
                    Button(onClick = {
                        val selected = previewStyle
                        reward?.show(onEarned = {
                            progress.unlockFrog(selected); progress.frogStyle = selected
                            style = selected; unlockVersion++
                        }) { earned ->
                            unlockMessage = if (earned) gameText("Renk kalıcı olarak açıldı!", "Color permanently unlocked!")
                                else gameText("Reklam tamamlanmadı veya hazır değil. Renk kilitli kaldı.", "Ad incomplete or unavailable. Color remains locked.")
                        }
                    }, enabled = reward?.ready == true && !reward.showing) {
                        Text(gameText("REKLAM İZLE • RENGİ AÇ", "WATCH AD • UNLOCK COLOR"), fontSize = 11.sp)
                    }
                    if (reward?.ready != true) Text(gameText("Reklam hazırlanıyor. Daha sonra tekrar deneyebilirsin.", "Ad is preparing. You can try again later."), color = Muted, fontSize = 11.sp)
                }
                unlockMessage?.let { Text(it, fontSize = 11.sp) }
                if (homeActivity?.privacyOptionsRequired == true) {
                    TextButton(onClick = { homeActivity.showPrivacyOptions() }) {
                        Text(gameText("Reklam gizlilik seçenekleri", "Ad privacy options"))
                    }
                }
                Text(gameText("Yeşil ücretsiz. Görünümleri reklamla veya 20 yıldızla kalıcı aç. Puan avantajı vermez.", "Green is free. Unlock appearances with a rewarded ad or 20 stars. No score advantage."), color = Muted, fontSize = 11.sp)
            } }, confirmButton = { TextButton(onClick = { showAppearance = false }) { Text(gameText("TAMAM", "DONE")) } })
    }
    if (showTasks) {
        AlertDialog(onDismissRequest = { showTasks = false }, containerColor = Panel,
            title = { Text(gameText("Günlük görevler", "Daily tasks")) },
            text = { val tasks = progress.tasks
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(gameText("Puan", "Points") + " ${tasks.points}/100")
                    Text(gameText("Oyun", "Games") + " ${tasks.games}/3")
                    Text(gameText("Kombo", "Combos") + " ${tasks.combos}/5")
                    Text("${progress.rewardStars} ★")
                }
            }, confirmButton = { TextButton(onClick = { showTasks = false }) { Text(gameText("KAPAT", "CLOSE")) } })
    }
    if (showScores) {
        AlertDialog(onDismissRequest = { showScores = false }, containerColor = Panel,
            title = { Text(gameText("En iyi zıplayışların", "Your best hops"), color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(gameText("Kişisel rekor", "Personal best"), color = Muted, fontSize = 12.sp)
                    Text(gameText("En iyi 5", "Top 5"), color = Muted, fontSize = 12.sp)
                    if (progress.topScores.isEmpty()) Text("No finished runs yet. Your next hop could be #1.", color = Color.White)
                    progress.topScores.forEachIndexed { index, score ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("#${index + 1}", color = Accent, fontWeight = FontWeight.Bold)
                            Text("$score points", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { showScores = false }) { Text(gameText("TAMAM", "GOT IT"), color = Accent) } })
    }
}
