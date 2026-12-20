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
    soundEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onStart: () -> Unit,
    onHowToPlay: () -> Unit,
    onShare: () -> Unit,
    onRate: () -> Unit = {}
) {
    val homeActivity = androidx.activity.compose.LocalActivity.current as? MainActivity
    LaunchedEffect(competition) { competition?.refresh(); homeActivity?.reviewPrompt?.maybeRequest() }
    var mode by remember { mutableStateOf(progress.selectedMode.takeUnless { it == GameMode.SURVIVAL } ?: GameMode.CLASSIC) }
    LaunchedEffect(mode) { progress.selectedMode = mode }
    var style by remember { mutableStateOf(progress.frogStyle) }
    var previewStyle by remember { mutableStateOf(progress.frogStyle) }
    var unlockVersion by remember { mutableIntStateOf(0) }
    var unlockMessage by remember { mutableStateOf<String?>(null) }
    val reward = (androidx.activity.compose.LocalActivity.current as? MainActivity)?.rewardedContinue
    var showAppearance by remember { mutableStateOf(false) }
    var showScores by remember { mutableStateOf(false) }
    var showAccount by remember { mutableStateOf(false) }
    var showTasks by remember { mutableStateOf(false) }
    val best = progress.modeBest(mode)
    val today = progress.modeTodayBest(mode)
    val float = rememberInfiniteTransition(label = "frog float")
    val lift by float.animateFloat(0f, -10f,
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "lift")

    BoxWithConstraints(Modifier.fillMaxSize().background(Night)) {
        val compact = maxHeight < 650.dp
        Column(
            Modifier.align(Alignment.TopCenter).widthIn(max = 520.dp).fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = if (compact) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("TAP / TO / FLIP", color = Accent, fontWeight = FontWeight.Black,
                    fontSize = 12.sp, letterSpacing = 1.2.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (competition != null) {
                        TextButton(onClick = { showAccount = true }, modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)) {
                            Text(gameText("Hesap", "Account"), color = Muted, fontSize = 12.sp)
                        }
                    }
                    TextButton(onClick = { onToggleSound(!soundEnabled) },
                        modifier = Modifier.heightIn(min = 48.dp).semantics {
                            contentDescription = if (soundEnabled) gameText("Sesi kapat", "Turn sound off") else gameText("Sesi aç", "Turn sound on")
                        }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text(if (soundEnabled) gameText("Ses: Açık", "Sound: On") else gameText("Ses: Kapalı", "Sound: Off"),
                            color = if (soundEnabled) Accent else Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF214B3B), Color(0xFF17352F), Color(0xFF132D29))))
            ) {
                Canvas(Modifier.matchParentSize()) {
                    val origin = Offset(size.width * .80f, size.height * .74f)
                    repeat(4) { i ->
                        val w = size.width * (.12f + i * .087f)
                        val h = size.height * (.065f + i * .036f)
                        drawOval(Accent.copy(alpha = .20f - i * .035f), Offset(origin.x - w, origin.y - h),
                            Size(w * 2f, h * 2f), style = Stroke(width = 1.dp.toPx()))
                    }
                    val glow = Offset(size.width * .83f, size.height * .35f)
                    drawCircle(Brush.radialGradient(listOf(Accent.copy(alpha = .16f), Color.Transparent), glow, size.height * .76f),
                        size.height * .76f, glow)
                    repeat(8) { i ->
                        val pt = Offset(size.width * (.55f + (i * 17 % 42) / 100f), size.height * (.12f + (i * 23 % 68) / 100f))
                        drawCircle(Accent.copy(alpha = .4f), (1 + i % 2).dp.toPx(), pt)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(gameText("TEK DOKUNUŞ", "ONE-TAP ARCADE"), color = Accent, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("TapToFlip", color = Color(0xFFF1F9E9), fontSize = if (compact) 30.sp else 36.sp,
                            lineHeight = if (compact) 31.sp else 37.sp, fontWeight = FontWeight.Black)
                        Text(gameText("Zıpla, sıyrıl, rekorunu kır.", "Hop, dodge, beat your best."),
                            color = Muted, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                    Image(styledFrogBitmap(frog, style), null,
                        Modifier.weight(.95f).height(if (compact) 70.dp else 94.dp).graphicsLayer { translationY = lift * .5f },
                        contentScale = ContentScale.Fit, colorFilter = style.filter())
                }
            }
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(GameMode.CLASSIC, GameMode.TIME_ATTACK).forEach { item ->
                    val active = mode == item
                    val shape = RoundedCornerShape(15.dp)
                    val endless = item == GameMode.CLASSIC
                    val tint = if (endless) Accent else Color(0xFFFFCE87)
                    Column(Modifier.weight(1f).clip(shape)
                        .background(if (active) tint.copy(alpha = .13f) else Panel)
                        .border(1.dp, if (active) tint else Color(0xFF35524A), shape)
                        .selectable(active, role = Role.RadioButton, onClick = {
                            mode = item; progress.selectedMode = item; Telemetry.emit("game_mode_selected", "mode" to item)
                        }).heightIn(min = 52.dp).padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center) {
                        Text(if (endless) gameText("Sonsuz koşu", "Endless run") else gameText("60 saniye yarış", "60-second race"),
                            fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(if (endless) gameText("Süre sınırı yok", "No time limit") else gameText("Süreye karşı", "Against the clock"),
                            fontSize = 11.sp, color = if (active) tint else Muted)
                    }
                }
            }
            Surface(onClick = onStart, shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).testTag("home-play"), color = Accent) {
                Row(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Accent, Color(0xFFB4E9A3))))
                    .padding(horizontal = 17.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(gameText("OYNA", "LET'S PLAY"), color = Night, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text(if (competition?.enabled == true && competition.authenticated && competition.readyFor(mode))
                            gameText("Sıralamalı tura başla", "Start a ranked run")
                            else gameText("Misafir olarak hemen başla", "Start immediately as a guest"),
                            color = Night.copy(alpha = .82f), fontSize = 12.sp)
                    }
                    Text("→", color = Night, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HomeStat(gameText("KİŞİSEL REKOR", "PERSONAL BEST"), best, Modifier.weight(1f), Accent)
                HomeStat(gameText("BUGÜNÜN REKORU", "TODAY'S BEST"), today, Modifier.weight(1f), Color.White)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (competition != null) HomeSecondary(gameText("SIRALAMA", "RANKINGS"), Modifier.weight(1f)) { showAccount = true }
                HomeSecondary(gameText("REKORLARIM", "MY RECORDS"), Modifier.weight(1f)) { showScores = true }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                HomeSecondary(gameText("Nasıl oynanır", "How to play"), Modifier.weight(1f), onHowToPlay)
                HomeSecondary(gameText("Görevler", "Tasks") + " • ${progress.rewardStars} ★", Modifier.weight(1f)) { showTasks = true }
                HomeSecondary(gameText("Kurbağa rengi", "Frog color"), Modifier.weight(1f)) { showAppearance = true }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = onRate) { Text(gameText("Değerlendir", "Rate TapToFlip"), color = Muted, fontSize = 12.sp) }
                TextButton(onClick = onShare) { Text(gameText("Arkadaşınla paylaş", "Share with a friend"), color = Muted, fontSize = 12.sp) }
            }
        }
    }
            if (showAccount && competition != null) {
                AlertDialog(onDismissRequest = { showAccount = false }, containerColor = Panel,
                    title = { Text(gameText("Hesap ve sıralama", "Account & rankings")) },
                    confirmButton = { TextButton(onClick = { showAccount = false }) { Text(gameText("KAPAT", "CLOSE")) } },
                    text = {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(gameText("DÜNYA SIRALAMASI", "WORLD RANKINGS"), color = Accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(if (competition.enabled && competition.authenticated) competition.playerName
                            else gameText("Misafir olarak hemen oynayabilir veya rekabete katılabilirsin.", "Play immediately as a guest or join the competition."), color = Color.White, fontSize = 12.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayGamesIcon(Modifier.size(32.dp))
                            Text("Google Play Games", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Text(gameText("Google hesabınla giriş yap; oyuncu adınla dünya sıralamasında yarış. Misafir olarak da oynayabilirsin.",
                            "Sign in with your Google account and compete using your player name. You can also play as a guest."), color = Muted, fontSize = 12.sp)
                        Button(onClick = { competition.join() }, enabled = !competition.busy && !(competition.enabled && competition.authenticated),
                            modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            PlayGamesIcon(Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(when {
                                competition.enabled && competition.authenticated -> gameText("BAĞLANDI ✓", "CONNECTED ✓")
                                competition.busy -> gameText("GİRİŞ YAPILIYOR…", "SIGNING IN…")
                                else -> gameText("GOOGLE HESABIMLA GİRİŞ YAP", "SIGN IN WITH GOOGLE")
                            }, fontSize = 11.sp)
                        }
                        OutlinedButton(onClick = { competition.guest() }, enabled = !competition.busy,
                            modifier = Modifier.fillMaxWidth()) {
                            Text(if (competition.enabled) gameText("BAĞLANTIYI KES • MİSAFİR OL", "DISCONNECT • PLAY AS GUEST")
                                else gameText("MİSAFİR OLARAK DEVAM ET", "CONTINUE AS GUEST"), fontSize = 10.sp, color = Muted)
                        }
                        if (!competition.configured) Text(gameText("Çevrim içi rekabet yakında. Şimdilik misafir olarak oynayabilirsin.", "Online competition is coming soon. Play as a guest for now."), color = Muted, fontSize = 11.sp)
                        Text(gameText("Seçili modun sıralaması", "Rankings for the selected mode"), color = Muted, fontSize = 11.sp)
                        OutlinedButton(onClick = { competition.openLeaderboard(mode) }, enabled = !competition.busy, modifier = Modifier.fillMaxWidth()) {
                            Text(gameText("SKOR TABLOSUNU AÇ", "OPEN LEADERBOARD"), color = Accent, fontSize = 12.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                gameText("Günlük", "Daily") to com.google.android.gms.games.leaderboard.LeaderboardVariant.TIME_SPAN_DAILY,
                                gameText("Haftalık", "Weekly") to com.google.android.gms.games.leaderboard.LeaderboardVariant.TIME_SPAN_WEEKLY,
                                gameText("Tümü", "All time") to com.google.android.gms.games.leaderboard.LeaderboardVariant.TIME_SPAN_ALL_TIME
                            ).forEach { (label, span) ->
                                TextButton(onClick = { competition.openLeaderboard(mode, span) }, enabled = !competition.busy, modifier = Modifier.weight(1f)) { Text(label, color = Accent, fontSize = 11.sp) }
                            }
                        }
                        if (competition.enabled && competition.authenticated && competition.readyFor(mode))
                            Text(gameText("Rekabet turları aynı zorlukla başlar. Reklamla devam edilen skorlar kişisel kalır.", "Ranked runs use standard difficulty. Scores continued with an ad stay personal."), color = Muted, fontSize = 10.sp)
                        competition.message?.let { Text(it, color = Accent, fontSize = 11.sp) }
                    }
                })
            }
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
                    Text(gameText("Her modun kişisel rekoru", "Personal best by mode"), color = Muted, fontSize = 12.sp)
                    GameMode.entries.forEach { item -> Text("${item.name}: ${progress.modeBest(item)}", color = Color.White) }
                    Text(gameText("Klasik • en iyi 5", "Classic • top 5"), color = Muted, fontSize = 12.sp)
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

@Composable
private fun HomeStat(label: String, value: Int, modifier: Modifier, valueColor: Color) {
    Column(modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 9.dp)) {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
        Text(value.toString(), color = valueColor, fontSize = 25.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun HomeSecondary(text: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick, modifier.heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp), shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Generic controller pictogram, rather than an unofficial Google logo. */
@Composable
private fun PlayGamesIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        drawRoundRect(Accent, androidx.compose.ui.geometry.Offset(0f, h*.2f), androidx.compose.ui.geometry.Size(w,h*.6f), androidx.compose.ui.geometry.CornerRadius(w*.18f))
        drawLine(Night, androidx.compose.ui.geometry.Offset(w*.17f,h*.5f), androidx.compose.ui.geometry.Offset(w*.43f,h*.5f), w*.07f)
        drawLine(Night, androidx.compose.ui.geometry.Offset(w*.3f,h*.37f), androidx.compose.ui.geometry.Offset(w*.3f,h*.63f), w*.07f)
        drawCircle(Night,w*.055f,androidx.compose.ui.geometry.Offset(w*.72f,h*.42f))
        drawCircle(Night,w*.055f,androidx.compose.ui.geometry.Offset(w*.83f,h*.58f))
    }
}
@Composable
private fun AccountIcon(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawCircle(Accent,size.width*.17f,androidx.compose.ui.geometry.Offset(size.width*.5f,size.height*.28f))
        drawRoundRect(Accent,androidx.compose.ui.geometry.Offset(size.width*.2f,size.height*.54f),androidx.compose.ui.geometry.Size(size.width*.6f,size.height*.35f),androidx.compose.ui.geometry.CornerRadius(size.width*.16f))
    }
}
