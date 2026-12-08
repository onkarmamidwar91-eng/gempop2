package com.gempop.game.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gempop.game.data.LevelProgressEntity
import com.gempop.game.data.PlayerPreferences
import com.gempop.game.engine.DifficultyTier
import com.gempop.game.engine.LevelConfig
import com.gempop.game.engine.LevelRepository
import com.gempop.game.engine.LevelZone
import com.gempop.game.ui.components.GemPopBackground
import com.gempop.game.ui.components.GlossyPrimaryButton
import com.gempop.game.ui.components.ScreenTopBar
import com.gempop.game.ui.components.StarRow
import com.gempop.game.ui.components.formatLabel
import com.gempop.game.ui.theme.CoralAlert
import com.gempop.game.ui.theme.GoldCoin
import com.gempop.game.ui.theme.MidnightCard
import com.gempop.game.ui.theme.MintGlow
import com.gempop.game.ui.theme.NightIndigo
import com.gempop.game.ui.theme.SkyCrystal
import com.gempop.game.ui.theme.SoftLavender
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LevelMapScreen(
    preferences: PlayerPreferences,
    progressList: List<LevelProgressEntity>,
    todayKey: String,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onPlayDailyPuzzle: () -> Unit
) {
    val progressMap = remember(progressList) { progressList.associateBy { it.levelNumber } }
    val zones = LevelRepository.zones
    val currentZone = remember(preferences.highestUnlockedLevel) {
        LevelRepository.zoneForLevel(preferences.highestUnlockedLevel)
    }
    var selectedZoneIndex by remember(currentZone.zoneIndex) {
        mutableIntStateOf(currentZone.zoneIndex)
    }
    val activeZone = zones.firstOrNull { it.zoneIndex == selectedZoneIndex } ?: zones.first()
    val zoneLevels = remember(activeZone.zoneIndex) {
        LevelRepository.levels.filter { it.levelNumber in activeZone.levelRange }
    }
    val dailyDone = preferences.lastDailyPuzzleDay == todayKey

    val pulseTransition = rememberInfiniteTransition(label = "node_pulse")
    val currentPulse by pulseTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "current_pulse"
    )

    GemPopBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = "Journey Map",
                onBack = onBack,
                coins = preferences.coins
            )

            // 1. Horizontal 10-Zone Selector Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(zones, key = { it.zoneIndex }) { zone ->
                    val zoneUnlocked = preferences.highestUnlockedLevel >= zone.levelRange.first
                    val isSelected = zone.zoneIndex == activeZone.zoneIndex
                    val zoneAccent = Color(zone.accentHex)
                    val zoneStars = zone.levelRange.sumOf { lvl -> progressMap[lvl]?.stars ?: 0 }

                    Surface(
                        onClick = { selectedZoneIndex = zone.zoneIndex },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) zoneAccent.copy(alpha = 0.22f) else MidnightCard,
                        modifier = Modifier
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = when {
                                    isSelected -> zoneAccent
                                    zoneUnlocked -> zoneAccent.copy(alpha = 0.4f)
                                    else -> Color.White.copy(alpha = 0.14f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!zoneUnlocked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = SoftLavender.copy(alpha = 0.6f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = "Zone ${zone.zoneIndex}",
                                    color = if (isSelected) zoneAccent else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "${zone.levelRange.first}-${zone.levelRange.last}",
                                    color = SoftLavender,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = zone.name,
                                color = if (zoneUnlocked) Color.White else SoftLavender.copy(alpha = 0.65f),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "$zoneStars / 90 ★",
                                color = GoldCoin,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // 2. Winding S-Curve Journey Trail for Selected Zone (30 levels)
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Daily Puzzle Banner
                item(key = "daily_banner") {
                    Surface(
                        onClick = onPlayDailyPuzzle,
                        shape = RoundedCornerShape(18.dp),
                        color = MidnightCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, if (dailyDone) MintGlow else GoldCoin, RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (dailyDone) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (dailyDone) MintGlow else GoldCoin,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Daily Gem Puzzle",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = if (dailyDone) "Completed today! Replay anytime" else "Earn +175 Bonus Coins",
                                        color = SoftLavender,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Text(
                                text = "PLAY",
                                color = GoldCoin,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Active Zone Header Card
                item(key = "zone_header_${activeZone.zoneIndex}") {
                    ZoneOverviewCard(
                        zone = activeZone,
                        progressMap = progressMap,
                        highestUnlocked = preferences.highestUnlockedLevel,
                        onJumpCurrent = { onSelectLevel(preferences.highestUnlockedLevel) }
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // Winding Path Nodes
                itemsIndexed(zoneLevels, key = { _, lvl -> lvl.levelNumber }) { idx, lvl ->
                    val prog = progressMap[lvl.levelNumber]
                    val unlocked = lvl.levelNumber <= preferences.highestUnlockedLevel
                    val isCurrent = lvl.levelNumber == preferences.highestUnlockedLevel
                    val isZoneBoss = lvl.levelNumber % 30 == 0
                    val isMiniBoss = lvl.levelNumber % 10 == 0 && !isZoneBoss

                    val curFrac = pathFractionForIndex(idx)
                    val nextFrac = if (idx < zoneLevels.lastIndex) pathFractionForIndex(idx + 1) else curFrac
                    val hasNext = idx < zoneLevels.lastIndex
                    val accent = Color(activeZone.accentHex)

                    JourneyPathRow(
                        level = lvl,
                        progress = prog,
                        unlocked = unlocked,
                        isCurrent = isCurrent,
                        isBoss = isZoneBoss,
                        isMiniBoss = isMiniBoss,
                        currentFraction = curFrac,
                        nextFraction = nextFrac,
                        hasNext = hasNext,
                        zoneAccent = accent,
                        pulseScale = if (isCurrent) currentPulse else 1f,
                        onClick = { if (unlocked) onSelectLevel(lvl.levelNumber) }
                    )
                }

                item(key = "bottom_pad") {
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

private fun pathFractionForIndex(index: Int): Float {
    // Smooth winding S-curve from 0.22 -> 0.50 -> 0.78 -> 0.50 -> 0.22
    val phase = index * (PI.toFloat() / 3f)
    return 0.5f + 0.28f * sin(phase)
}

@Composable
private fun ZoneOverviewCard(
    zone: LevelZone,
    progressMap: Map<Int, LevelProgressEntity>,
    highestUnlocked: Int,
    onJumpCurrent: () -> Unit
) {
    val accent = Color(zone.accentHex)
    val completedCount = zone.levelRange.count { progressMap[it]?.completed == true }
    val starsEarned = zone.levelRange.sumOf { progressMap[it]?.stars ?: 0 }
    val zoneUnlocked = highestUnlocked >= zone.levelRange.first

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(zone.bgTopHex), Color(zone.bgBottomHex))
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ZONE ${zone.zoneIndex} • LEVELS ${zone.levelRange.first}–${zone.levelRange.last}",
                        color = accent,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = zone.name,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                    Text(
                        text = zone.subtitle,
                        color = SoftLavender,
                        fontSize = 12.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$starsEarned / 90 ★",
                        color = GoldCoin,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "$completedCount / 30 Cleared",
                        color = SoftLavender,
                        fontSize = 11.sp
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (completedCount / 30f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = Color.Black.copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
            )

            if (!zoneUnlocked) {
                Text(
                    text = "Locked — Reach Level ${zone.levelRange.first} to enter ${zone.name}",
                    color = GoldCoin,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            } else if (highestUnlocked !in zone.levelRange) {
                Text(
                    text = "Current Frontier: Level $highestUnlocked (Tap to Jump)",
                    color = MintGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onJumpCurrent() }
                )
            }
        }
    }
}

@Composable
private fun JourneyPathRow(
    level: LevelConfig,
    progress: LevelProgressEntity?,
    unlocked: Boolean,
    isCurrent: Boolean,
    isBoss: Boolean,
    isMiniBoss: Boolean,
    currentFraction: Float,
    nextFraction: Float,
    hasNext: Boolean,
    zoneAccent: Color,
    pulseScale: Float,
    onClick: () -> Unit
) {
    val nodeSizeDp = if (isBoss) 68.dp else if (isMiniBoss) 60.dp else 54.dp
    val rowHeight = 104.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val nodeCenterY = heightPx * 0.42f
        val curX = widthPx * currentFraction
        val nextX = widthPx * nextFraction

        // Winding curve path behind nodes
        if (hasNext) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(curX, nodeCenterY)
                    cubicTo(
                        curX,
                        nodeCenterY + heightPx * 0.48f,
                        nextX,
                        heightPx + nodeCenterY - heightPx * 0.48f,
                        nextX,
                        heightPx + nodeCenterY
                    )
                }
                val pathColor = when {
                    progress?.completed == true -> zoneAccent.copy(alpha = 0.8f)
                    unlocked -> GoldCoin.copy(alpha = 0.55f)
                    else -> Color.White.copy(alpha = 0.16f)
                }
                drawPath(
                    path = path,
                    color = pathColor,
                    style = Stroke(
                        width = if (unlocked) 7f else 5f,
                        cap = StrokeCap.Round,
                        pathEffect = if (progress?.completed == true) null else PathEffect.dashPathEffect(floatArrayOf(14f, 12f))
                    )
                )
            }
        }

        val nodeBg = when {
            isCurrent -> GoldCoin
            progress?.completed == true -> MidnightCard
            unlocked -> MidnightCard
            else -> Color(0xFF191334)
        }
        val nodeBorder = when {
            isCurrent -> Color.White
            isBoss && unlocked -> GoldCoin
            progress?.completed == true -> MintGlow
            unlocked -> zoneAccent
            else -> Color.White.copy(alpha = 0.14f)
        }

        val nodeXOffset = maxWidth * currentFraction - (nodeSizeDp / 2)

        // Level Node Circle
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(x = nodeXOffset, y = 8.dp)
                .size(nodeSizeDp)
                .scale(pulseScale)
                .clip(CircleShape)
                .background(nodeBg)
                .border(if (isCurrent || isBoss) 2.5.dp else 1.8.dp, nodeBorder, CircleShape)
                .clickable(enabled = unlocked, onClick = onClick)
        ) {
            if (unlocked) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isBoss) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "Zone Boss",
                            tint = if (isCurrent) NightIndigo else GoldCoin,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "${level.levelNumber}",
                        color = if (isCurrent) NightIndigo else Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isBoss) 18.sp else 16.sp
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = SoftLavender.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${level.levelNumber}",
                        color = SoftLavender.copy(alpha = 0.45f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Info card positioned on the opposite side of the node along the winding path
        val placeCardOnRight = currentFraction <= 0.54f
        val cardModifier = if (placeCardOnRight) {
            Modifier
                .align(Alignment.CenterEnd)
                .width(maxWidth * 0.48f)
        } else {
            Modifier
                .align(Alignment.CenterStart)
                .width(maxWidth * 0.48f)
        }

        Surface(
            onClick = onClick,
            enabled = unlocked,
            shape = RoundedCornerShape(14.dp),
            color = if (unlocked) MidnightCard.copy(alpha = 0.92f) else Color(0xFF150F2B).copy(alpha = 0.72f),
            modifier = cardModifier
                .border(
                    1.dp,
                    when {
                        isCurrent -> GoldCoin
                        isBoss && unlocked -> GoldCoin.copy(alpha = 0.65f)
                        progress?.completed == true -> MintGlow.copy(alpha = 0.5f)
                        else -> Color.White.copy(alpha = 0.1f)
                    },
                    RoundedCornerShape(14.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBoss) "BOSS • ${level.title}" else level.title,
                        color = if (isCurrent) GoldCoin else if (unlocked) Color.White else SoftLavender.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (level.timeLimitSeconds != null) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Timed",
                            tint = GoldCoin,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val tierColor = when (level.difficulty) {
                        DifficultyTier.EASY -> MintGlow
                        DifficultyTier.MEDIUM -> SkyCrystal
                        DifficultyTier.HARD -> GoldCoin
                        DifficultyTier.MASTER -> CoralAlert
                    }
                    Text(
                        text = "${level.difficulty.label} • ${level.moveLimit}m",
                        color = if (unlocked) tierColor else SoftLavender.copy(alpha = 0.4f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (unlocked) {
                        StarRow(stars = progress?.stars ?: 0, starSizeDp = 12)
                    }
                }
            }
        }
    }
}

@Composable
fun LevelObjectiveScreen(
    level: LevelConfig,
    bestScore: Int,
    bestStars: Int,
    onBack: () -> Unit,
    onStartLevel: () -> Unit
) {
    val zone = LevelRepository.zoneForLevel(level.levelNumber)
    val zoneAccent = Color(zone.accentHex)

    GemPopBackground {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ScreenTopBar(
                title = if (level.levelNumber == 0) "Daily Puzzle" else "Level ${level.levelNumber}",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightCard),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, zoneAccent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (level.levelNumber > 0) {
                            Text(
                                text = "ZONE ${zone.zoneIndex}: ${zone.name.uppercase()}",
                                color = zoneAccent,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(Modifier.height(2.dp))
                        }
                        Text(
                            text = level.difficulty.label.uppercase(),
                            color = SkyCrystal,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = level.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldCoin,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = level.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftLavender,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        StarRow(stars = bestStars, starSizeDp = 32)
                        if (bestScore > 0) {
                            Text(
                                text = "Best Score: $bestScore",
                                color = MintGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(Modifier.height(18.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(NightIndigo)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${level.moveLimit} Moves",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (level.timeLimitSeconds != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(NightIndigo)
                                        .padding(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${level.timeLimitSeconds}s", color = GoldCoin, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "OBJECTIVES",
                            color = SoftLavender,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(8.dp))

                        level.objectives.forEach { obj ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NightIndigo.copy(alpha = 0.7f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(GoldCoin)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = obj.formatLabel(),
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StarThresholdChip(1, level.starThresholds.first)
                            StarThresholdChip(2, level.starThresholds.second)
                            StarThresholdChip(3, level.starThresholds.third)
                        }
                    }
                }

                GlossyPrimaryButton(
                    text = "Start Level",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onStartLevel,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StarThresholdChip(stars: Int, score: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row {
            repeat(stars) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldCoin, modifier = Modifier.size(14.dp))
            }
        }
        Text("$score", color = SoftLavender, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}
