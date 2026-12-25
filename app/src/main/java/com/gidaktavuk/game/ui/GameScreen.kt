package com.gidaktavuk.game.ui

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gidaktavuk.game.audio.ChickenSoundManager
import com.gidaktavuk.game.model.AchievementId
import com.gidaktavuk.game.model.BonusItemKind
import com.gidaktavuk.game.model.GameEngine
import com.gidaktavuk.game.model.GameSoundEvent
import com.gidaktavuk.game.model.GameState
import com.gidaktavuk.game.model.UpgradeId
import com.gidaktavuk.game.ui.theme.BarnRed
import com.gidaktavuk.game.ui.theme.FarmAmberDark
import com.gidaktavuk.game.ui.theme.WoodBrown
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingText(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val color: Color,
    val fontSize: Int
)

private enum class OpenSheet { NONE, SHOP, WARDROBE, ACHIEVEMENTS, SETTINGS }

@Composable
fun GameScreen(
    state: GameState,
    onStateChange: (GameState) -> Unit,
    onResetProgress: () -> Unit,
    soundManager: ChickenSoundManager
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun triggerHaptic(strong: Boolean = false) {
        if (!state.hapticsEnabled) return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(if (strong) 45L else 18L, if (strong) 180 else 90)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(if (strong) 45L else 18L)
            }
        }
    }

    var timeSec by remember { mutableFloatStateOf(0f) }
    var lastFrameNanos by remember { mutableLongStateOf(0L) }
    var idleTickAccumMs by remember { mutableLongStateOf(0L) }
    var canvasWidthPx by remember { mutableFloatStateOf(1080f) }
    var canvasHeightPx by remember { mutableFloatStateOf(1920f) }

    val squash = remember { Animatable(1f) }
    val wingFlap = remember { Animatable(0f) }
    val beakOpen = remember { Animatable(0f) }
    var excitedUntilSec by remember { mutableFloatStateOf(0f) }
    var nextBlinkSec by remember { mutableFloatStateOf(2.4f) }
    var blinkUntilSec by remember { mutableFloatStateOf(0f) }

    var bubbleText by remember { mutableStateOf("") }
    var bubbleVisibleUntilSec by remember { mutableFloatStateOf(0f) }
    var achievementBanner by remember { mutableStateOf<AchievementId?>(null) }
    var openSheet by remember { mutableStateOf(OpenSheet.NONE) }

    val particles = remember { mutableStateListOf<Particle>() }
    val floatingTexts = remember { mutableStateListOf<FloatingText>() }

    // Keep latest state reference inside frame loop
    var currentState by remember { mutableStateOf(state) }
    currentState = state

    fun enqueueAchievements(ids: List<AchievementId>) {
        if (ids.isEmpty()) return
        scope.launch {
            ids.forEach { ach ->
                achievementBanner = ach
                delay(2800)
            }
            achievementBanner = null
        }
    }

    fun spawnTapParticles(originX: Float, originY: Float, isGolden: Boolean, isFever: Boolean, laidEgg: Boolean) {
        val featherBase = Color(currentState.equippedSkin.bodyColorHex)
        val count = if (isFever) 10 else 6
        repeat(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val speed = 130f + Random.nextFloat() * 260f
            val kind = when {
                isFever && Random.nextFloat() < 0.45f -> ParticleKind.CONFETTI
                (isGolden || isFever) && Random.nextFloat() < 0.4f -> ParticleKind.SPARKLE
                else -> ParticleKind.FEATHER
            }
            val color = when (kind) {
                ParticleKind.CONFETTI -> Color.hsv(Random.nextFloat() * 360f, 0.85f, 1f)
                ParticleKind.SPARKLE -> Color(0xFFFFEA00)
                else -> if (currentState.equippedSkin.isRainbow) {
                    Color.hsv(Random.nextFloat() * 360f, 0.65f, 1f)
                } else featherBase
            }
            particles.add(
                Particle(
                    x = originX + (Random.nextFloat() - 0.5f) * 60f,
                    y = originY + (Random.nextFloat() - 0.5f) * 40f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 180f,
                    life = 0.75f + Random.nextFloat() * 0.45f,
                    maxLife = 1.2f,
                    rotation = Random.nextFloat() * 360f,
                    vRot = (Random.nextFloat() - 0.5f) * 380f,
                    size = if (kind == ParticleKind.SPARKLE) 16f else 18f,
                    color = color,
                    kind = kind
                )
            )
        }
        if (laidEgg) {
            particles.add(
                Particle(
                    x = originX,
                    y = originY + 55f,
                    vx = (Random.nextFloat() - 0.5f) * 140f,
                    vy = -380f,
                    life = 0.85f,
                    maxLife = 0.85f,
                    rotation = 0f,
                    vRot = (Random.nextFloat() - 0.5f) * 240f,
                    size = 24f,
                    color = if (isGolden) Color(0xFFFFD54F) else Color(0xFFFFF8E7),
                    kind = ParticleKind.EGG_FLY
                )
            )
        }
        if (particles.size > 90) {
            particles.removeRange(0, particles.size - 90)
        }
    }

    // 60fps animation & idle economy tick loop
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { nanos ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = nanos
                    return@withFrameNanos
                }
                val dtSec = ((nanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastFrameNanos = nanos
                timeSec += dtSec

                // Blinking
                if (timeSec >= nextBlinkSec) {
                    blinkUntilSec = timeSec + 0.14f
                    nextBlinkSec = timeSec + 2.5f + Random.nextFloat() * 2.5f
                }

                // Update particles
                val pIter = particles.listIterator()
                while (pIter.hasNext()) {
                    val p = pIter.next()
                    val nextLife = p.life - dtSec
                    if (nextLife <= 0f) {
                        pIter.remove()
                    } else {
                        val gravity = if (p.kind == ParticleKind.FEATHER) 180f else 620f
                        val drag = if (p.kind == ParticleKind.FEATHER) 0.96f else 0.99f
                        pIter.set(
                            p.copy(
                                x = p.x + p.vx * dtSec,
                                y = p.y + p.vy * dtSec,
                                vx = p.vx * drag,
                                vy = p.vy + gravity * dtSec,
                                rotation = p.rotation + p.vRot * dtSec,
                                life = nextLife
                            )
                        )
                    }
                }

                // Update floating texts
                val tIter = floatingTexts.listIterator()
                while (tIter.hasNext()) {
                    val f = tIter.next()
                    val nextLife = f.life - dtSec
                    if (nextLife <= 0f) {
                        tIter.remove()
                    } else {
                        tIter.set(f.copy(y = f.y + f.vy * dtSec, life = nextLife))
                    }
                }

                // Tick game engine every ~50ms
                idleTickAccumMs += (dtSec * 1000f).roundToInt()
                if (idleTickAccumMs >= 50L) {
                    val delta = idleTickAccumMs
                    idleTickAccumMs = 0L
                    val (ticked, unlocked) = GameEngine.tick(currentState, delta)
                    if (ticked != currentState) {
                        onStateChange(ticked)
                    }
                    if (unlocked.isNotEmpty()) {
                        soundManager.play(GameSoundEvent.ACHIEVEMENT)
                        enqueueAchievements(unlocked)
                    }
                }
            }
        }
    }

    fun handleChickenTap() {
        val result = GameEngine.onChickenTap(currentState)
        onStateChange(result.state)
        soundManager.playAll(result.soundEvents, result.state.comboMultiplier)
        triggerHaptic(strong = result.startedFever || result.laidGoldenEgg)

        bubbleText = result.bubbleText
        bubbleVisibleUntilSec = timeSec + if (result.startedFever) 1.8f else 1.05f
        excitedUntilSec = timeSec + 0.35f

        val cx = canvasWidthPx * 0.5f
        val cy = canvasHeightPx * 0.51f
        spawnTapParticles(cx, cy, result.laidGoldenEgg, result.state.isFeverActive, result.laidEgg)

        val gainLabel = "+${GameEngine.formatCount(result.eggsGained)}"
        floatingTexts.add(
            FloatingText(
                id = System.nanoTime(),
                text = if (result.laidGoldenEgg) "✨ $gainLabel" else gainLabel,
                x = cx + (Random.nextFloat() - 0.5f) * 140f,
                y = cy - 90f,
                vy = -170f,
                life = 0.85f,
                maxLife = 0.85f,
                color = if (result.laidGoldenEgg || result.state.isFeverActive) Color(0xFFFFEA00) else Color.White,
                fontSize = if (result.laidGoldenEgg || result.state.isFeverActive) 28 else 22
            )
        )
        if (floatingTexts.size > 16) floatingTexts.removeAt(0)

        enqueueAchievements(result.newlyUnlocked)

        // Snappy squash, flap, and beak-open animations
        scope.launch {
            squash.snapTo(0.82f)
            squash.animateTo(1.10f, animationSpec = spring(stiffness = Spring.StiffnessHigh, dampingRatio = 0.45f))
            squash.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.55f))
        }
        scope.launch {
            wingFlap.snapTo(-46f)
            wingFlap.animateTo(26f, animationSpec = tween(100))
            wingFlap.animateTo(0f, animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.45f))
        }
        scope.launch {
            beakOpen.snapTo(1f)
            beakOpen.animateTo(0f, animationSpec = tween(220))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        canvasWidthPx = with(density) { maxWidth.toPx() }
        canvasHeightPx = with(density) { maxHeight.toPx() }

        // Full-screen animated farm & chicken canvas
        FarmSceneCanvas(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { handleChickenTap() },
            timeSec = timeSec,
            dayTheme = state.dayTheme,
            isFeverActive = state.isFeverActive,
            skin = state.equippedSkin,
            hat = state.equippedHat,
            squashFactor = squash.value,
            wingFlapAngle = wingFlap.value,
            beakOpen = beakOpen.value,
            isExcited = timeSec < excitedUntilSec,
            isBlinking = timeSec < blinkUntilSec,
            nestEggsCount = state.nestEggsCount,
            chickCount = GameEngine.upgradeLevel(state, UpgradeId.TINY_CHICK),
            particles = particles
        )

        // Floating +X texts
        floatingTexts.forEach { ft ->
            val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
            Text(
                text = ft.text,
                fontSize = ft.fontSize.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ft.color.copy(alpha = alpha),
                modifier = Modifier.offset { IntOffset(ft.x.roundToInt() - 40, ft.y.roundToInt()) }
            )
        }

        // Falling tappable bonus item (Altın Yumurta / Altın Mısır)
        state.activeBonusItem?.let { item ->
            val swayPx = sin(timeSec * 3.5f + item.driftPhase) * 28f
            val bx = canvasWidthPx * item.xFraction + swayPx
            val by = canvasHeightPx * item.yFraction
            Surface(
                shape = CircleShape,
                color = Color(0xCCFFF8E1),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .offset { IntOffset((bx - 64f).roundToInt(), (by - 64f).roundToInt()) }
                    .size(64.dp)
                    .border(2.5.dp, Color(0xFFFFB300), CircleShape)
                    .clickable {
                        val res = GameEngine.onBonusItemTap(currentState)
                        if (res != null) {
                            onStateChange(res.state)
                            soundManager.playAll(res.soundEvents, res.state.comboMultiplier)
                            triggerHaptic(strong = true)
                            bubbleText = res.label
                            bubbleVisibleUntilSec = timeSec + 1.5f
                            spawnTapParticles(bx, by, isGolden = true, isFever = true, laidEgg = false)
                            enqueueAchievements(res.newlyUnlocked)
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (item.kind == BonusItemKind.GOLDEN_EGG) "🥚" else "🌽",
                        fontSize = 34.sp
                    )
                }
            }
        }

        // Comic speech bubble above chicken
        AnimatedVisibility(
            visible = timeSec < bubbleVisibleUntilSec && bubbleText.isNotEmpty(),
            enter = scaleIn(spring(stiffness = Spring.StiffnessHigh)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 34.dp, y = (-148).dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (state.isFeverActive) Color(0xFFFFEB3B) else Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.border(
                    width = 2.5.dp,
                    color = if (state.isFeverActive) BarnRed else WoodBrown,
                    shape = RoundedCornerShape(22.dp)
                )
            ) {
                Text(
                    text = bubbleText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = if (state.isFeverActive) BarnRed else WoodBrown,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Tap hint when brand new
        if (state.totalClucks == 0L) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xD9FFFFFF),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-138).dp)
            ) {
                Text(
                    text = "👆 Tavuğa dokun, gıdaklasın!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = WoodBrown,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        // Top HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Egg counter pill
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xEAFFFDF7),
                    shadowElevation = 5.dp,
                    modifier = Modifier.border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(22.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🥚", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = GameEngine.formatCount(state.eggs),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = WoodBrown
                            )
                            Text(
                                text = "${GameEngine.formatRate(GameEngine.eggsPerSecond(state))}  •  ${state.totalClucks} gıdak",
                                fontSize = 11.sp,
                                color = Color(0xFF7D5A4B)
                            )
                        }
                    }
                }

                // Quick Mute + Settings
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xEAFFFDF7),
                        shadowElevation = 4.dp
                    ) {
                        IconButton(onClick = {
                            val next = !state.soundEnabled
                            soundManager.enabled = next
                            onStateChange(state.copy(soundEnabled = next))
                        }) {
                            Icon(
                                imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Sesi aç/kapat",
                                tint = if (state.soundEnabled) FarmAmberDark else Color.Gray
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xEAFFFDF7),
                        shadowElevation = 4.dp
                    ) {
                        IconButton(onClick = { openSheet = OpenSheet.SETTINGS }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Ayarlar",
                                tint = WoodBrown
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Fever bar & Combo pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCCFFFFFF),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (state.isFeverActive) "🔥 GIDAK ATEŞİ (3x)" else "🔥 Gıdak Ateşi",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (state.isFeverActive) BarnRed else WoodBrown
                            )
                            Text(
                                text = "${state.tapProgressToEgg}/${state.tapsPerEgg} 🥚",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = FarmAmberDark
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { state.feverMeter.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (state.isFeverActive) BarnRed else Color(0xFFFFA000),
                            trackColor = Color(0x335D4037),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }

                AnimatedVisibility(visible = state.comboMultiplier > 1) {
                    val pulse = 1f + sin(timeSec * 14f) * 0.06f
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BarnRed,
                        shadowElevation = 4.dp,
                        modifier = Modifier.scale(pulse)
                    ) {
                        Text(
                            text = "x${state.comboMultiplier}!",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Achievement Toast Banner
        AnimatedVisibility(
            visible = achievementBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 112.dp)
        ) {
            achievementBanner?.let { ach ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF2E7D32),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ach.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Başarım Açıldı!", fontSize = 11.sp, color = Color(0xFFFFF59D), fontWeight = FontWeight.Bold)
                            Text("${ach.title}  (+${ach.rewardEggs} 🥚)", fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Bottom dock buttons
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0x44000000))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val canBuyAny = UpgradeId.entries.any { state.eggs >= GameEngine.upgradeCost(state, it) }
                DockButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Storefront,
                    label = "Kümes",
                    badge = canBuyAny,
                    onClick = { openSheet = OpenSheet.SHOP }
                )
                DockButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.Checkroom,
                    label = "Gardırop",
                    badge = false,
                    onClick = { openSheet = OpenSheet.WARDROBE }
                )
                DockButton(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Başarım",
                    badge = false,
                    onClick = { openSheet = OpenSheet.ACHIEVEMENTS }
                )
            }
        }
    }

    // Modal Bottom Sheets
    when (openSheet) {
        OpenSheet.SHOP -> ShopSheet(
            state = state,
            onBuy = { id ->
                GameEngine.buyUpgrade(currentState, id)?.let { (next, unlocked) ->
                    onStateChange(next)
                    soundManager.play(GameSoundEvent.BUY_UPGRADE)
                    triggerHaptic()
                    if (unlocked.isNotEmpty()) {
                        soundManager.play(GameSoundEvent.ACHIEVEMENT)
                        enqueueAchievements(unlocked)
                    }
                }
            },
            onDismiss = { openSheet = OpenSheet.NONE }
        )
        OpenSheet.WARDROBE -> WardrobeSheet(
            state = state,
            onSelectSkin = { skin ->
                GameEngine.selectOrBuySkin(currentState, skin)?.let { (next, unlocked) ->
                    onStateChange(next)
                    soundManager.play(GameSoundEvent.BUY_UPGRADE)
                    triggerHaptic()
                    if (unlocked.isNotEmpty()) {
                        soundManager.play(GameSoundEvent.ACHIEVEMENT)
                        enqueueAchievements(unlocked)
                    }
                }
            },
            onSelectHat = { hat ->
                GameEngine.selectOrBuyHat(currentState, hat)?.let { (next, unlocked) ->
                    onStateChange(next)
                    soundManager.play(GameSoundEvent.BUY_UPGRADE)
                    triggerHaptic()
                    if (unlocked.isNotEmpty()) {
                        soundManager.play(GameSoundEvent.ACHIEVEMENT)
                        enqueueAchievements(unlocked)
                    }
                }
            },
            onDismiss = { openSheet = OpenSheet.NONE }
        )
        OpenSheet.ACHIEVEMENTS -> AchievementsSheet(
            state = state,
            onDismiss = { openSheet = OpenSheet.NONE }
        )
        OpenSheet.SETTINGS -> SettingsSheet(
            state = state,
            onToggleSound = { enabled ->
                soundManager.enabled = enabled
                onStateChange(currentState.copy(soundEnabled = enabled))
            },
            onToggleHaptics = { enabled ->
                onStateChange(currentState.copy(hapticsEnabled = enabled))
            },
            onChangeTheme = { theme ->
                onStateChange(currentState.copy(dayTheme = theme))
            },
            onResetProgress = onResetProgress,
            onDismiss = { openSheet = OpenSheet.NONE }
        )
        OpenSheet.NONE -> Unit
    }
}

@Composable
private fun DockButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    badge: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xF2FFFDF7),
        shadowElevation = 6.dp,
        modifier = modifier
            .border(2.dp, Color(0xFFFFD54F), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.padding(vertical = 11.dp, horizontal = 8.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = label, tint = FarmAmberDark, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.height(2.dp))
                Text(label, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = WoodBrown)
            }
            if (badge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-4).dp, y = (-2).dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(BarnRed)
                        .border(1.5.dp, Color.White, CircleShape)
                )
            }
        }
    }
}
