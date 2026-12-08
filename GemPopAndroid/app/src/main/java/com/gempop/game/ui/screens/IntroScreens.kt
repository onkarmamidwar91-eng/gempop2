package com.gempop.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gempop.game.data.PlayerPreferences
import com.gempop.game.engine.BoardCell
import com.gempop.game.engine.Gem
import com.gempop.game.engine.GemType
import com.gempop.game.engine.Position
import com.gempop.game.engine.SpecialGemType
import com.gempop.game.ui.components.CoinBadge
import com.gempop.game.ui.components.GemCellCanvas
import com.gempop.game.ui.components.GemPopBackground
import com.gempop.game.ui.components.GlossyPrimaryButton
import com.gempop.game.ui.theme.AmethystMain
import com.gempop.game.ui.theme.EmeraldMain
import com.gempop.game.ui.theme.GoldCoin
import com.gempop.game.ui.theme.MidnightCard
import com.gempop.game.ui.theme.MintGlow
import com.gempop.game.ui.theme.NightIndigo
import com.gempop.game.ui.theme.RubyMain
import com.gempop.game.ui.theme.SapphireMain
import com.gempop.game.ui.theme.SkyCrystal
import com.gempop.game.ui.theme.SoftLavender
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private data class StudioParticle(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val speed: Float,
    val phase: Float,
    val color: Color
)

private val studioParticles = listOf(
    StudioParticle(0.14f, 0.22f, 2.5f, 0.7f, 0.2f, Color(0xFF38E8FF)),
    StudioParticle(0.28f, 0.76f, 2.0f, 0.9f, 1.1f, Color(0xFFD946EF)),
    StudioParticle(0.76f, 0.19f, 3.0f, 0.6f, 2.0f, Color(0xFF38E8FF)),
    StudioParticle(0.84f, 0.68f, 2.2f, 0.8f, 0.9f, Color(0xFFFFD166)),
    StudioParticle(0.20f, 0.48f, 1.8f, 1.0f, 1.7f, Color(0xFF38E8FF)),
    StudioParticle(0.80f, 0.42f, 2.4f, 0.75f, 2.7f, Color(0xFFD946EF)),
    StudioParticle(0.45f, 0.16f, 2.0f, 0.85f, 0.5f, Color(0xFFFFD166)),
    StudioParticle(0.58f, 0.82f, 2.6f, 0.65f, 1.4f, Color(0xFF38E8FF)),
    StudioParticle(0.36f, 0.31f, 1.6f, 1.1f, 2.4f, Color(0xFFFFFFFF)),
    StudioParticle(0.66f, 0.61f, 1.8f, 0.95f, 0.8f, Color(0xFFD946EF)),
    StudioParticle(0.11f, 0.84f, 2.1f, 0.7f, 1.9f, Color(0xFFFFD166)),
    StudioParticle(0.89f, 0.27f, 1.9f, 0.85f, 3.0f, Color(0xFF38E8FF)),
    StudioParticle(0.50f, 0.88f, 1.7f, 0.8f, 2.2f, Color(0xFFD946EF)),
    StudioParticle(0.62f, 0.25f, 2.2f, 0.7f, 1.2f, Color(0xFFFFFFFF)),
    StudioParticle(0.32f, 0.64f, 2.0f, 0.9f, 2.9f, Color(0xFF38E8FF)),
    StudioParticle(0.72f, 0.78f, 2.3f, 0.6f, 0.4f, Color(0xFFFFD166))
)

@Composable
fun StudioIntroScreen(
    onFinished: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isForeground by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isForeground = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var skipRequested by remember { mutableStateOf(false) }
    var navigated by remember { mutableStateOf(false) }

    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.84f) }
    val glowAlpha = remember { Animatable(0f) }
    val taglineAlpha = remember { Animatable(0f) }
    val containerAlpha = remember { Animatable(1f) }
    val glintProgress = remember { Animatable(-0.4f) }
    val particleClock = remember { Animatable(0f) }

    // Lightweight continuous particle drift while foregrounded
    LaunchedEffect(isForeground, navigated) {
        if (isForeground && !navigated) {
            particleClock.animateTo(
                targetValue = particleClock.value + 6.283f,
                animationSpec = tween(durationMillis = 4000, easing = LinearEasing)
            )
        }
    }

    // Core ~3.5s intro timeline, pauses cleanly if backgrounded and handles tap-to-skip
    LaunchedEffect(isForeground) {
        if (!isForeground || navigated) return@LaunchedEffect

        if (logoAlpha.value < 1f) {
            delay(180L)
            launch { glowAlpha.animateTo(1f, tween(950, easing = FastOutSlowInEasing)) }
            launch { logoAlpha.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
            launch { logoScale.animateTo(1f, tween(950, easing = FastOutSlowInEasing)) }
            delay(500L)
            launch { glintProgress.animateTo(1.4f, tween(850, easing = FastOutSlowInEasing)) }
            delay(380L)
            taglineAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
            delay(1150L)
        } else {
            delay(400L)
        }

        if (!navigated && isForeground && !skipRequested) {
            navigated = true
            containerAlpha.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    LaunchedEffect(skipRequested) {
        if (skipRequested && !navigated) {
            navigated = true
            containerAlpha.animateTo(0f, tween(180, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    val neonCyan = Color(0xFF38E8FF)
    val neonMagenta = Color(0xFFD946EF)
    val neonGold = Color(0xFFFFD166)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF04020B), Color(0xFF0B061D), Color(0xFF05030F))
                )
            )
            .alpha(containerAlpha.value)
            .semantics { contentDescription = "KBM Studios Intro. Tap anywhere to skip." }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                skipRequested = true
            },
        contentAlignment = Alignment.Center
    ) {
        // Ambient radial neon glow + lightweight floating particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.44f)
            val glowRadius = size.minDimension * 0.56f
            if (glowAlpha.value > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            neonCyan.copy(alpha = 0.16f * glowAlpha.value),
                            neonMagenta.copy(alpha = 0.10f * glowAlpha.value),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }

            val t = particleClock.value
            val pAlpha = glowAlpha.value
            if (pAlpha > 0.02f) {
                for (p in studioParticles) {
                    val px = size.width * p.xFrac + sin(t * p.speed + p.phase) * 14f
                    val py = size.height * p.yFrac + cos(t * p.speed + p.phase) * 16f
                    val twinkle = (0.45f + 0.55f * (0.5f + 0.5f * sin(t * 1.4f + p.phase))) * pAlpha
                    drawCircle(
                        color = p.color.copy(alpha = twinkle * 0.72f),
                        radius = p.radiusDp.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(24.dp))

            // Centered Logo Emblem + KBM STUDIOS + Tagline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                // Sleek animated geometric studio emblem
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.44f

                        // Outer neon ring
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(neonCyan, neonMagenta, neonGold, neonCyan)
                            ),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.5.dp.toPx())
                        )

                        // Inner faceted diamond emblem
                        val diamond = Path().apply {
                            moveTo(cx, cy - r * 0.72f)
                            lineTo(cx + r * 0.68f, cy)
                            lineTo(cx, cy + r * 0.72f)
                            lineTo(cx - r * 0.68f, cy)
                            close()
                        }
                        drawPath(
                            path = diamond,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF17103C), Color(0xFF2B1760))
                            )
                        )
                        drawPath(
                            path = diamond,
                            color = neonCyan.copy(alpha = 0.85f),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Sweeping diagonal light glint
                        val gp = glintProgress.value
                        if (gp in -0.35f..1.35f) {
                            val startX = cx - r + gp * r * 2f
                            drawLine(
                                color = Color.White.copy(alpha = 0.55f),
                                start = Offset(startX - 18f, cy - r * 0.6f),
                                end = Offset(startX + 18f, cy + r * 0.6f),
                                strokeWidth = 4.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Text(
                        text = "KBM",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp
                    )
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "KBM STUDIOS",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    letterSpacing = 5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                // Thin neon divider bar
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(listOf(neonCyan, neonMagenta, neonGold))
                        )
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "CREATING EXPERIENCES. POWERING IMAGINATION.",
                    color = neonCyan.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(taglineAlpha.value)
                )
            }

            // Subtle skip hint
            Text(
                text = "Tap anywhere to skip",
                color = SoftLavender.copy(alpha = 0.45f * taglineAlpha.value),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "splash")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val loadProgress = remember { Animatable(0f) }
    var navigated by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        loadProgress.animateTo(1f, animationSpec = tween(durationMillis = 1350, easing = FastOutSlowInEasing))
        if (!navigated) {
            navigated = true
            onFinished()
        }
    }

    GemPopBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .scale(pulse)
            ) {
                GemCellCanvas(
                    cell = BoardCell(
                        Position(0, 0),
                        gem = Gem(1L, GemType.RUBY, SpecialGemType.RAINBOW)
                    ),
                    isSelected = false,
                    isHinted = false
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "GEM POP",
                style = MaterialTheme.typography.displaySmall,
                color = GoldCoin,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Match • Sparkle • Conquer",
                style = MaterialTheme.typography.titleMedium,
                color = SoftLavender
            )
            Spacer(Modifier.height(28.dp))
            LinearProgressIndicator(
                progress = { loadProgress.value },
                color = GoldCoin,
                trackColor = MidnightCard,
                modifier = Modifier
                    .width(200.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Loading...",
                color = SoftLavender.copy(alpha = 0.75f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onStartPlaying: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    GemPopBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(GemType.RUBY, GemType.SAPPHIRE, GemType.EMERALD, GemType.TOPAZ, GemType.AMETHYST).forEachIndexed { idx, type ->
                        Box(modifier = Modifier.size(52.dp)) {
                            GemCellCanvas(
                                cell = BoardCell(Position(0, idx), Gem(idx.toLong(), type)),
                                isSelected = false,
                                isHinted = false
                            )
                        }
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    text = "Welcome to\nGEM POP",
                    style = MaterialTheme.typography.displaySmall,
                    color = GoldCoin,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Explore 300 challenging puzzle levels across 10 magical zones, forge dazzling 4-gem & 5-gem specials, and play completely offline!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SoftLavender,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlossyPrimaryButton(
                    text = "Let's Play!",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onStartPlaying,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onOpenTutorial,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = SkyCrystal)
                    Spacer(Modifier.width(8.dp))
                    Text("How to Play", color = SkyCrystal, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MainMenuScreen(
    preferences: PlayerPreferences,
    totalStars: Int,
    todayKey: String,
    onContinueLevel: (Int) -> Unit,
    onOpenLevelMap: () -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val hasDailyRewardAvailable = preferences.lastLoginDay != todayKey || preferences.lastDailyBoosterDay != todayKey

    GemPopBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top wallet & stars bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MidnightCard)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("$totalStars / 900", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                CoinBadge(coins = preferences.coins)
            }

            Spacer(Modifier.height(24.dp))

            // Hero Crest
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(AmethystMain.copy(alpha = 0.55f), MidnightCard))
                    )
                    .border(2.5.dp, GoldCoin, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.size(76.dp)) {
                    GemCellCanvas(
                        cell = BoardCell(Position(0, 0), Gem(99L, GemType.DIAMOND, SpecialGemType.COLOR_BLAST)),
                        isSelected = false,
                        isHinted = false
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "GEM POP",
                style = MaterialTheme.typography.displaySmall,
                color = GoldCoin,
                letterSpacing = 2.sp
            )
            Text(
                text = "Lv.${preferences.playerLevel} ${preferences.playerName}",
                style = MaterialTheme.typography.bodyLarge,
                color = SoftLavender
            )

            Spacer(Modifier.height(26.dp))

            // Continue / Play Hero Buttons
            GlossyPrimaryButton(
                text = "Continue • Level ${preferences.highestUnlockedLevel}",
                icon = Icons.Rounded.PlayArrow,
                onClick = { onContinueLevel(preferences.highestUnlockedLevel) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onOpenLevelMap,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyCrystal, contentColor = NightIndigo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.Map, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Play • Journey Map (300 Levels)", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(20.dp))

            // Menu Feature Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "Daily Rewards",
                    subtitle = if (hasDailyRewardAvailable) "Ready!" else "${preferences.streakDays}d streak",
                    icon = Icons.Rounded.CardGiftcard,
                    accent = if (hasDailyRewardAvailable) MintGlow else GoldCoin,
                    onClick = onOpenDailyRewards,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    title = "Booster Shop",
                    subtitle = "Coins & Bundles",
                    icon = Icons.Rounded.ShoppingBag,
                    accent = RubyMain,
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "Profile",
                    subtitle = "XP & Stats",
                    icon = Icons.Rounded.Person,
                    accent = SapphireMain,
                    onClick = onOpenProfile,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    title = "Achievements",
                    subtitle = "Trophies & Coins",
                    icon = Icons.Rounded.EmojiEvents,
                    accent = EmeraldMain,
                    onClick = onOpenAchievements,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "Tutorial",
                    subtitle = "Combos & Rules",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = AmethystMain,
                    onClick = onOpenTutorial,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    title = "Settings",
                    subtitle = "Audio & Alerts",
                    icon = Icons.Rounded.Settings,
                    accent = SoftLavender,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MidnightCard,
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(28.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
