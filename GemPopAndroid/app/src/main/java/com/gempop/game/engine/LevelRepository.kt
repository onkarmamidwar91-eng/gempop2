package com.gempop.game.engine

/**
 * Provides 300 progressively harder levels across 10 themed Level Zones (30 levels per zone)
 * plus a deterministic Daily Puzzle generator.
 * Uses collision-free setup placement so every level objective is guaranteed achievable.
 */
object LevelRepository {

    const val TOTAL_LEVELS = 300
    const val LEVELS_PER_ZONE = 30

    private val layouts = BoardLayouts()

    val zones: List<LevelZone> = listOf(
        LevelZone(
            zoneIndex = 1,
            name = "Crystal Meadow",
            subtitle = "Awaken the Prism",
            levelRange = 1..30,
            accentHex = 0xFF4AF2C5,
            bgTopHex = 0xFF143542,
            bgBottomHex = 0xFF1A103D,
            bossTitle = "Meadow Prism Keeper"
        ),
        LevelZone(
            zoneIndex = 2,
            name = "Sapphire Shoals",
            subtitle = "Tidal Cuts & Ice",
            levelRange = 31..60,
            accentHex = 0xFF38D4FF,
            bgTopHex = 0xFF102A54,
            bgBottomHex = 0xFF180F3A,
            bossTitle = "Abyssal Tideguard"
        ),
        LevelZone(
            zoneIndex = 3,
            name = "Frostbite Peak",
            subtitle = "Permafrost & Blizzards",
            levelRange = 61..90,
            accentHex = 0xFF8BE9FF,
            bgTopHex = 0xFF18385C,
            bgBottomHex = 0xFF17103B,
            bossTitle = "Glacier Sovereign"
        ),
        LevelZone(
            zoneIndex = 4,
            name = "Timber Hollow",
            subtitle = "Fortified Crates & Locks",
            levelRange = 91..120,
            accentHex = 0xFFFFB74D,
            bgTopHex = 0xFF3E2417,
            bgBottomHex = 0xFF1A103B,
            bossTitle = "Ironwood Warden"
        ),
        LevelZone(
            zoneIndex = 5,
            name = "Granite Bastion",
            subtitle = "Monolith Stone & Relics",
            levelRange = 121..150,
            accentHex = 0xFFB0BEC5,
            bgTopHex = 0xFF28313E,
            bgBottomHex = 0xFF150E36,
            bossTitle = "Bastion Colossus"
        ),
        LevelZone(
            zoneIndex = 6,
            name = "Amethyst Cavern",
            subtitle = "Chained Vaults & Mazes",
            levelRange = 151..180,
            accentHex = 0xFFD96BFF,
            bgTopHex = 0xFF361459,
            bgBottomHex = 0xFF140B31,
            bossTitle = "Crystal Oracle"
        ),
        LevelZone(
            zoneIndex = 7,
            name = "Solar Citadel",
            subtitle = "Timed Sprints & Heavy Armor",
            levelRange = 181..210,
            accentHex = 0xFFFFCA3A,
            bgTopHex = 0xFF472512,
            bgBottomHex = 0xFF190E38,
            bossTitle = "Sunfire Archon"
        ),
        LevelZone(
            zoneIndex = 8,
            name = "Glacial Spire",
            subtitle = "Triple-Frost & Relics",
            levelRange = 211..240,
            accentHex = 0xFF64FFDA,
            bgTopHex = 0xFF103E47,
            bgBottomHex = 0xFF130B30,
            bossTitle = "Spire Valkyrie"
        ),
        LevelZone(
            zoneIndex = 9,
            name = "Obsidian Abyss",
            subtitle = "Master Siege Puzzles",
            levelRange = 241..270,
            accentHex = 0xFFFF5E7E,
            bgTopHex = 0xFF3A102B,
            bgBottomHex = 0xFF100826,
            bossTitle = "Void Leviathan"
        ),
        LevelZone(
            zoneIndex = 10,
            name = "Crown of Eternity",
            subtitle = "Grandmaster Royal Trials",
            levelRange = 271..300,
            accentHex = 0xFFFFD84D,
            bgTopHex = 0xFF3D270C,
            bgBottomHex = 0xFF12092E,
            bossTitle = "Eternal Crown Finale"
        )
    )

    val levels: List<LevelConfig> by lazy { buildAll300Levels() }

    fun zoneForLevel(levelNumber: Int): LevelZone {
        val clamped = levelNumber.coerceIn(1, TOTAL_LEVELS)
        return zones.firstOrNull { clamped in it.levelRange } ?: zones.first()
    }

    fun getLevel(levelNumber: Int): LevelConfig =
        levels.firstOrNull { it.levelNumber == levelNumber } ?: levels.first()

    fun getDailyPuzzle(dateSeed: Long): LevelConfig {
        val patternIndex = (dateSeed % 8).toInt().let { if (it < 0) -it else it }
        val baseRestricted = when (patternIndex) {
            0 -> layouts.diamondCutout()
            1 -> layouts.crossLayout()
            2 -> layouts.twinChambers()
            3 -> layouts.frameCutout()
            4 -> layouts.hourglassCutout()
            5 -> layouts.archwayCutout()
            6 -> layouts.fortressCutout()
            else -> layouts.spiralCutout()
        }
        val setups = when (patternIndex) {
            0 -> composeSetups(restricted = baseRestricted, iceCount = 12, iceLayers = 2)
            1 -> composeSetups(restricted = baseRestricted, woodCount = 8, woodLayers = 2)
            2 -> composeSetups(restricted = baseRestricted, lockedCount = 8)
            3 -> composeSetups(restricted = baseRestricted, collectibles = 3, iceCount = 6, iceLayers = 1)
            4 -> composeSetups(restricted = baseRestricted, frozenCount = 12, frozenLayers = 2)
            5 -> composeSetups(restricted = baseRestricted, stoneCount = 6, stoneLayers = 2)
            6 -> composeSetups(restricted = baseRestricted, stoneCount = 4, stoneLayers = 3, woodCount = 6, woodLayers = 2)
            else -> composeSetups(restricted = baseRestricted, collectibles = 3, lockedCount = 6, frozenCount = 8, frozenLayers = 2)
        }

        val iceCount = setups.count { it.obstacle == ObstacleType.ICE }
        val woodCount = setups.count { it.obstacle == ObstacleType.WOOD_CRATE }
        val lockedCount = setups.count { it.obstacle == ObstacleType.LOCKED }
        val frozenCount = setups.count { it.frozenLayers > 0 || it.obstacle == ObstacleType.FROZEN_CELL }
        val diamondCount = setups.count { it.hasCollectible }
        val stoneCount = setups.count { it.obstacle == ObstacleType.STONE_BLOCKER }

        val objectives = buildList {
            add(LevelObjective(ObjectiveType.REACH_SCORE, 6200))
            if (iceCount > 0) add(LevelObjective(ObjectiveType.CLEAR_ICE, iceCount))
            if (woodCount > 0) add(LevelObjective(ObjectiveType.CLEAR_WOOD, woodCount))
            if (lockedCount > 0) add(LevelObjective(ObjectiveType.CLEAR_LOCKED, lockedCount))
            if (frozenCount > 0) add(LevelObjective(ObjectiveType.CLEAR_FROZEN, frozenCount))
            if (diamondCount > 0) add(LevelObjective(ObjectiveType.COLLECT_DIAMONDS, diamondCount))
            if (stoneCount > 0) add(LevelObjective(ObjectiveType.CLEAR_STONE, stoneCount))
            if (size == 1) add(LevelObjective(ObjectiveType.COLLECT_GEMS, 30, GemType.SAPPHIRE))
        }

        return LevelConfig(
            levelNumber = 0,
            title = "Daily Gem Puzzle",
            subtitle = "Daily Hard Challenge",
            moveLimit = 20,
            objectives = objectives,
            targetScore = 6200,
            starThresholds = Triple(6200, 9600, 14000),
            difficulty = DifficultyTier.HARD,
            coinReward = 175,
            xpReward = 240,
            cellSetups = setups,
            tutorialHint = "Conquer today's tactical puzzle board to earn bonus coins!",
            zoneIndex = 1
        )
    }

    private fun composeSetups(
        restricted: List<CellSetup> = emptyList(),
        collectibles: Int = 0,
        stoneCount: Int = 0,
        stoneLayers: Int = 2,
        woodCount: Int = 0,
        woodLayers: Int = 1,
        iceCount: Int = 0,
        iceLayers: Int = 1,
        lockedCount: Int = 0,
        frozenCount: Int = 0,
        frozenLayers: Int = 1,
        specials: List<Pair<Position, SpecialGemType>> = emptyList()
    ): List<CellSetup> {
        val result = mutableListOf<CellSetup>()
        result.addAll(restricted)

        val occupied = restricted.map { it.position }.toMutableSet()

        if (collectibles > 0) {
            val cols = listOf(1, 6, 2, 5, 3, 4, 0, 7).filter { c -> Position(0, c) !in occupied }
            cols.take(collectibles).forEach { c ->
                val p = Position(0, c)
                occupied.add(p)
                result.add(CellSetup(p, hasCollectible = true))
            }
        }

        specials.forEach { (pos, spec) ->
            if (pos !in occupied) {
                occupied.add(pos)
                result.add(CellSetup(pos, presetSpecial = spec))
            }
        }

        fun addObstacles(
            count: Int,
            candidates: List<Position>,
            builder: (Position) -> CellSetup
        ) {
            var placed = 0
            for (p in candidates) {
                if (placed >= count) break
                if (p !in occupied) {
                    occupied.add(p)
                    result.add(builder(p))
                    placed++
                }
            }
            if (placed < count) {
                for (r in 1 until BOARD_SIZE - 1) {
                    for (c in 0 until BOARD_SIZE) {
                        if (placed >= count) break
                        val p = Position(r, c)
                        if (p !in occupied) {
                            occupied.add(p)
                            result.add(builder(p))
                            placed++
                        }
                    }
                }
            }
        }

        if (stoneCount > 0) {
            addObstacles(stoneCount, layouts.stoneCandidates) {
                CellSetup(it, obstacle = ObstacleType.STONE_BLOCKER, layers = stoneLayers)
            }
        }
        if (woodCount > 0) {
            addObstacles(woodCount, layouts.woodCandidates) {
                CellSetup(it, obstacle = ObstacleType.WOOD_CRATE, layers = woodLayers)
            }
        }
        if (iceCount > 0) {
            addObstacles(iceCount, layouts.iceCandidates) {
                CellSetup(it, obstacle = ObstacleType.ICE, layers = iceLayers)
            }
        }
        if (lockedCount > 0) {
            addObstacles(lockedCount, layouts.lockedCandidates) {
                CellSetup(it, obstacle = ObstacleType.LOCKED, layers = 1)
            }
        }
        if (frozenCount > 0) {
            addObstacles(frozenCount, layouts.frozenCandidates) {
                CellSetup(it, frozenLayers = frozenLayers)
            }
        }

        return result
    }

    private fun buildAll300Levels(): List<LevelConfig> {
        val list = mutableListOf<LevelConfig>()

        // Curated onboarding Levels 1–5 (accessible intro, ramping up from Level 4 onward)
        list += LevelConfig(
            levelNumber = 1,
            title = "Crystal Dawn",
            subtitle = "Swap adjacent gems to match 3",
            moveLimit = 16,
            objectives = listOf(LevelObjective(ObjectiveType.REACH_SCORE, 1100)),
            targetScore = 1100,
            starThresholds = Triple(1100, 1900, 2900),
            difficulty = DifficultyTier.EASY,
            coinReward = 50,
            xpReward = 65,
            availableColors = listOf(GemType.RUBY, GemType.SAPPHIRE, GemType.EMERALD, GemType.TOPAZ),
            tutorialHint = "Tap or drag two adjacent gems to align 3 of the same color & shape.",
            zoneIndex = 1
        )
        list += LevelConfig(
            levelNumber = 2,
            title = "Striped Forge",
            subtitle = "Match 4 in a line for a Striped Gem",
            moveLimit = 17,
            objectives = listOf(
                LevelObjective(ObjectiveType.REACH_SCORE, 1800),
                LevelObjective(ObjectiveType.COLLECT_GEMS, 16, GemType.RUBY)
            ),
            targetScore = 1800,
            starThresholds = Triple(1800, 2900, 4200),
            difficulty = DifficultyTier.EASY,
            coinReward = 60,
            xpReward = 75,
            availableColors = listOf(GemType.RUBY, GemType.SAPPHIRE, GemType.EMERALD, GemType.TOPAZ),
            cellSetups = composeSetups(
                restricted = layouts.cornerCutouts(),
                specials = listOf(Position(3, 3) to SpecialGemType.STRIPED_HORIZONTAL)
            ),
            tutorialHint = "Match 4 gems in a row to forge a Striped Gem that blasts an entire line!",
            zoneIndex = 1
        )
        list += LevelConfig(
            levelNumber = 3,
            title = "Prismatic Nova",
            subtitle = "Match 5 in a row for a Color Blast",
            moveLimit = 18,
            objectives = listOf(
                LevelObjective(ObjectiveType.REACH_SCORE, 2400),
                LevelObjective(ObjectiveType.COLLECT_GEMS, 20, GemType.AMETHYST)
            ),
            targetScore = 2400,
            starThresholds = Triple(2400, 3800, 5400),
            difficulty = DifficultyTier.EASY,
            coinReward = 70,
            xpReward = 90,
            cellSetups = composeSetups(
                restricted = layouts.sideNotches(),
                specials = listOf(Position(3, 4) to SpecialGemType.COLOR_BLAST)
            ),
            tutorialHint = "Match 5 in a line for a Color Blast Gem—swap it with any color to zap them all!",
            zoneIndex = 1
        )
        list += LevelConfig(
            levelNumber = 4,
            title = "Glacier Edge",
            subtitle = "Shatter the icy shells",
            moveLimit = 18,
            objectives = listOf(
                LevelObjective(ObjectiveType.CLEAR_ICE, 8),
                LevelObjective(ObjectiveType.REACH_SCORE, 2800)
            ),
            targetScore = 2800,
            starThresholds = Triple(2800, 4300, 6100),
            difficulty = DifficultyTier.MEDIUM,
            coinReward = 80,
            xpReward = 100,
            cellSetups = composeSetups(restricted = layouts.diamondCutout(), iceCount = 8, iceLayers = 1),
            tutorialHint = "Match iced gems or hit them with Striped & Bomb blasts to crack the ice!",
            zoneIndex = 1
        )
        list += LevelConfig(
            levelNumber = 5,
            title = "Timber & Steel",
            subtitle = "Crates guard the meadow center",
            moveLimit = 18,
            objectives = listOf(
                LevelObjective(ObjectiveType.CLEAR_WOOD, 6),
                LevelObjective(ObjectiveType.COLLECT_GEMS, 22, GemType.EMERALD),
                LevelObjective(ObjectiveType.REACH_SCORE, 3400)
            ),
            targetScore = 3400,
            starThresholds = Triple(3400, 5200, 7400),
            difficulty = DifficultyTier.MEDIUM,
            coinReward = 90,
            xpReward = 115,
            cellSetups = composeSetups(restricted = layouts.centerWindow(), woodCount = 6, woodLayers = 1),
            tutorialHint = "Match adjacent to Wooden Crates or strike them with Specials to shatter them!",
            zoneIndex = 1
        )

        // Generate levels 6..300 across all 10 themed zones with escalating hardness
        for (lvl in 6..TOTAL_LEVELS) {
            list += generateHardLevel(lvl)
        }

        return list
    }

    private fun generateHardLevel(levelNumber: Int): LevelConfig {
        val zone = zoneForLevel(levelNumber)
        val zIdx = zone.zoneIndex
        val posInZone = ((levelNumber - 1) % LEVELS_PER_ZONE) + 1 // 1..30
        val progress = levelNumber.toFloat() / TOTAL_LEVELS.toFloat() // ~0.02 .. 1.0
        val isMiniBoss = posInZone == 10 || posInZone == 20
        val isZoneBoss = posInZone == 30
        val isTimed = !isZoneBoss && (posInZone == 15 || posInZone == 25)

        val difficulty = when {
            isZoneBoss || levelNumber >= 135 -> DifficultyTier.MASTER
            isMiniBoss || levelNumber >= 45 -> DifficultyTier.HARD
            levelNumber >= 12 -> DifficultyTier.MEDIUM
            else -> DifficultyTier.EASY
        }

        // Distinct board silhouettes cycled with zone offset
        val layoutKind = (levelNumber + zIdx * 3) % 13
        val restricted = when (layoutKind) {
            0 -> emptyList()
            1 -> layouts.cornerCutouts()
            2 -> layouts.sideNotches()
            3 -> layouts.diamondCutout()
            4 -> layouts.centerWindow()
            5 -> layouts.crossLayout()
            6 -> layouts.twinChambers()
            7 -> layouts.staircaseCutout()
            8 -> layouts.archwayCutout()
            9 -> layouts.frameCutout()
            10 -> layouts.hourglassCutout()
            11 -> layouts.fortressCutout()
            else -> layouts.spiralCutout()
        }

        // Tight move budgets that stay fair while demanding combos & special formations
        val baseMoves = when {
            isTimed -> 38
            isZoneBoss -> 23
            isMiniBoss -> 21
            else -> (21 - (zIdx / 3) - (posInZone % 4)).coerceIn(15, 22)
        }
        val timeLimit = if (isTimed) (74 - zIdx * 2).coerceIn(52, 72) else null

        // Escalating obstacle density & multi-layer hardness per zone archetype
        val layerBoost = when {
            zIdx >= 8 -> 3
            zIdx >= 4 -> 2
            else -> 1
        }
        val stoneLayers = (1 + (zIdx / 3) + if (isZoneBoss) 1 else 0).coerceIn(2, 4)
        val woodLayers = (1 + (zIdx / 4)).coerceIn(1, 3)
        val iceLayers = (1 + (zIdx / 4)).coerceIn(1, 3)
        val frozenLayers = (1 + (zIdx / 5)).coerceIn(1, 3)

        var stoneCount = 0
        var woodCount = 0
        var iceCount = 0
        var lockedCount = 0
        var frozenCount = 0
        var collectibles = 0

        val archetype = (levelNumber + zIdx) % 7
        when (archetype) {
            0 -> { // Ice + Stone fortress
                iceCount = (7 + zIdx + posInZone / 6).coerceAtMost(14)
                stoneCount = (2 + zIdx / 2).coerceAtMost(8)
            }
            1 -> { // Locked + Frozen vault
                lockedCount = (6 + zIdx / 2 + posInZone / 8).coerceAtMost(11)
                frozenCount = (6 + zIdx / 2).coerceAtMost(12)
            }
            2 -> { // Relic Escort (Collectible Diamonds)
                collectibles = (2 + (zIdx / 4) + if (isZoneBoss) 1 else 0).coerceAtMost(4)
                woodCount = (4 + zIdx / 2).coerceAtMost(9)
                iceCount = if (zIdx >= 3) (4 + zIdx / 3).coerceAtMost(8) else 0
            }
            3 -> { // Wood Crate Siege
                woodCount = (6 + zIdx + posInZone / 6).coerceAtMost(13)
                lockedCount = if (zIdx >= 2) (4 + zIdx / 3).coerceAtMost(8) else 0
            }
            4 -> { // Multi-Layer Stone Quarry
                stoneCount = (4 + zIdx / 2 + if (isZoneBoss) 2 else 0).coerceAtMost(9)
                frozenCount = (5 + zIdx / 2).coerceAtMost(10)
            }
            5 -> { // Crystal Color Storm + Ice
                iceCount = (6 + zIdx / 2).coerceAtMost(12)
                woodCount = if (zIdx >= 4) (4 + zIdx / 3).coerceAtMost(8) else 0
            }
            else -> { // Mixed Boss Gauntlet
                stoneCount = (3 + zIdx / 3).coerceAtMost(7)
                iceCount = (6 + zIdx / 2).coerceAtMost(10)
                lockedCount = (4 + zIdx / 3).coerceAtMost(8)
            }
        }

        if (isZoneBoss) {
            stoneCount = maxOf(stoneCount, (4 + zIdx / 2).coerceAtMost(8))
            iceCount = maxOf(iceCount, 8)
            if (zIdx >= 4) collectibles = maxOf(collectibles, 3)
        }

        // Only place starter specials on select milestone levels to keep hardness meaningful
        val specials: List<Pair<Position, SpecialGemType>> = when {
            levelNumber % 25 == 0 -> listOf(Position(1, 3) to SpecialGemType.RAINBOW)
            isZoneBoss -> listOf(
                Position(1, 3) to SpecialGemType.COLOR_BLAST,
                Position(1, 4) to SpecialGemType.BOMB
            )
            levelNumber == 10 -> listOf(
                Position(3, 3) to SpecialGemType.STRIPED_HORIZONTAL,
                Position(3, 4) to SpecialGemType.BOMB
            )
            else -> emptyList()
        }

        val setups = composeSetups(
            restricted = restricted,
            collectibles = collectibles,
            stoneCount = stoneCount,
            stoneLayers = stoneLayers,
            woodCount = woodCount,
            woodLayers = woodLayers,
            iceCount = iceCount,
            iceLayers = iceLayers,
            lockedCount = lockedCount,
            frozenCount = frozenCount,
            frozenLayers = frozenLayers,
            specials = specials
        )

        // Exact actual counts placed on board -> guarantees 100% achievable objectives!
        val actualIce = setups.count { it.obstacle == ObstacleType.ICE }
        val actualWood = setups.count { it.obstacle == ObstacleType.WOOD_CRATE }
        val actualStone = setups.count { it.obstacle == ObstacleType.STONE_BLOCKER }
        val actualLocked = setups.count { it.obstacle == ObstacleType.LOCKED }
        val actualFrozen = setups.count { it.frozenLayers > 0 }
        val actualDiamonds = setups.count { it.hasCollectible }

        val targetColor = GemType.standardColors[(levelNumber + zIdx) % GemType.standardColors.size]
        val gemCollectTarget = (22 + zIdx * 3 + posInZone / 2).coerceAtMost(60)
        val targetScore = (3200 + levelNumber * 95 + if (isZoneBoss) 2500 else 0)
            .let { ((it + 99) / 100) * 100 }

        val objectives = buildList {
            add(LevelObjective(ObjectiveType.REACH_SCORE, targetScore))
            if (actualDiamonds > 0) add(LevelObjective(ObjectiveType.COLLECT_DIAMONDS, actualDiamonds))
            if (actualStone > 0) add(LevelObjective(ObjectiveType.CLEAR_STONE, actualStone))
            if (actualIce > 0) add(LevelObjective(ObjectiveType.CLEAR_ICE, actualIce))
            if (actualWood > 0) add(LevelObjective(ObjectiveType.CLEAR_WOOD, actualWood))
            if (actualLocked > 0) add(LevelObjective(ObjectiveType.CLEAR_LOCKED, actualLocked))
            if (actualFrozen > 0) add(LevelObjective(ObjectiveType.CLEAR_FROZEN, actualFrozen))
            if (size <= 2 || archetype == 5) {
                add(LevelObjective(ObjectiveType.COLLECT_GEMS, gemCollectTarget, targetColor))
            }
        }

        val star1 = targetScore
        val star2 = (targetScore * 1.45f).toInt().let { ((it + 99) / 100) * 100 }
        val star3 = (targetScore * 1.95f).toInt().let { ((it + 99) / 100) * 100 }

        val title = buildLevelTitle(zone, posInZone, isMiniBoss, isZoneBoss, isTimed, levelNumber)
        val subtitle = when {
            isZoneBoss -> "Zone ${zone.zoneIndex} Boss • Conquer ${zone.name}"
            isTimed -> "Timed Blitz (${timeLimit}s) • Move Fast!"
            isMiniBoss -> "Milestone Siege • ${difficulty.label}"
            else -> "${zone.name} • ${difficulty.label} Stage"
        }

        val coinReward = (75 + zIdx * 22 + (posInZone * 2) + if (isZoneBoss) 220 else if (isMiniBoss) 80 else 0)
        val xpReward = (95 + zIdx * 26 + posInZone * 3 + if (isZoneBoss) 280 else 0)

        val hint = when {
            levelNumber == 300 -> "Grand Finale! Combine Color Blasts & Striped Gems to claim Eternity!"
            isZoneBoss -> "Zone Boss battle: forge 4-gem Striped & 5-gem Color Blasts to smash layered blockers!"
            actualDiamonds > 0 && levelNumber <= 20 -> "Drop Diamond Relics to the bottom row by clearing gems directly below!"
            isTimed -> "Beat the clock! Trigger cascading 4-gem & 5-gem specials quickly."
            else -> null
        }

        return LevelConfig(
            levelNumber = levelNumber,
            title = title,
            subtitle = subtitle,
            moveLimit = baseMoves,
            timeLimitSeconds = timeLimit,
            objectives = objectives,
            targetScore = targetScore,
            starThresholds = Triple(star1, star2, star3),
            difficulty = difficulty,
            coinReward = coinReward,
            xpReward = xpReward,
            availableColors = GemType.standardColors,
            cellSetups = setups,
            tutorialHint = hint,
            zoneIndex = zIdx
        )
    }

    private fun buildLevelTitle(
        zone: LevelZone,
        posInZone: Int,
        isMiniBoss: Boolean,
        isZoneBoss: Boolean,
        isTimed: Boolean,
        levelNumber: Int
    ): String {
        if (levelNumber == TOTAL_LEVELS) return "Crown of Eternity"
        if (isZoneBoss) return zone.bossTitle
        if (isTimed) return "${zone.name.substringBefore(' ')} Blitz"
        if (isMiniBoss) return "${zone.name.substringBefore(' ')} Citadel"

        val nouns = listOf(
            "Prism", "Cascade", "Vault", "Shard", "Gate", "Bastion", "Chasm", "Spire",
            "Terrace", "Beacon", "Vortex", "Ridge", "Crucible", "Sanctum", "Labyrinth",
            "Gorge", "Forge", "Summit", "Crest", "Hollow", "Chamber", "Archive", "Nexus", "Crown"
        )
        val adjectives = listOf(
            "Radiant", "Shimmering", "Frozen", "Iron", "Twin", "Shattered", "Runic", "Velvet",
            "Sunken", "Crimson", "Azure", "Gilded", "Mirrored", "Stormy", "Obsidian", "Astral"
        )
        val adj = adjectives[(levelNumber * 3 + zone.zoneIndex) % adjectives.size]
        val noun = nouns[(posInZone + zone.zoneIndex * 5) % nouns.size]
        return "$adj $noun"
    }

    private class BoardLayouts {
        val stoneCandidates = listOf(
            Position(2, 2), Position(2, 5), Position(5, 2), Position(5, 5),
            Position(3, 1), Position(3, 6), Position(4, 1), Position(4, 6),
            Position(1, 2), Position(1, 5), Position(6, 2), Position(6, 5),
            Position(3, 2), Position(4, 5)
        )
        val woodCandidates = listOf(
            Position(2, 1), Position(2, 6), Position(4, 1), Position(4, 6),
            Position(3, 2), Position(3, 5), Position(5, 1), Position(5, 6),
            Position(1, 3), Position(1, 4), Position(6, 3), Position(6, 4),
            Position(2, 3), Position(5, 4)
        )
        val iceCandidates = listOf(
            Position(3, 3), Position(3, 4), Position(4, 3), Position(4, 4),
            Position(2, 3), Position(2, 4), Position(5, 3), Position(5, 4),
            Position(3, 0), Position(3, 7), Position(4, 0), Position(4, 7),
            Position(2, 0), Position(2, 7), Position(5, 0), Position(5, 7)
        )
        val lockedCandidates = listOf(
            Position(1, 1), Position(1, 6), Position(6, 1), Position(6, 6),
            Position(2, 0), Position(2, 7), Position(5, 0), Position(5, 7),
            Position(4, 2), Position(4, 5), Position(3, 0), Position(3, 7)
        )
        val frozenCandidates = listOf(
            Position(1, 2), Position(1, 5), Position(6, 2), Position(6, 5),
            Position(2, 3), Position(2, 4), Position(5, 3), Position(5, 4),
            Position(3, 3), Position(3, 4), Position(4, 3), Position(4, 4),
            Position(1, 3), Position(1, 4), Position(6, 3), Position(6, 4)
        )

        fun cornerCutouts(): List<CellSetup> = listOf(
            Position(0, 0), Position(0, 7), Position(7, 0), Position(7, 7)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun sideNotches(): List<CellSetup> = listOf(
            Position(3, 0), Position(4, 0), Position(3, 7), Position(4, 7)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun diamondCutout(): List<CellSetup> = listOf(
            Position(0, 0), Position(0, 1), Position(1, 0),
            Position(0, 6), Position(0, 7), Position(1, 7),
            Position(6, 0), Position(7, 0), Position(7, 1),
            Position(6, 7), Position(7, 6), Position(7, 7)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun centerWindow(): List<CellSetup> = listOf(
            Position(3, 3), Position(3, 4), Position(4, 3), Position(4, 4)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun crossLayout(): List<CellSetup> = listOf(
            Position(0, 0), Position(0, 1), Position(1, 0), Position(1, 1),
            Position(0, 6), Position(0, 7), Position(1, 6), Position(1, 7),
            Position(6, 0), Position(6, 1), Position(7, 0), Position(7, 1),
            Position(6, 6), Position(6, 7), Position(7, 6), Position(7, 7)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun twinChambers(): List<CellSetup> = listOf(
            Position(0, 3), Position(0, 4), Position(7, 3), Position(7, 4),
            Position(3, 3), Position(4, 4)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun staircaseCutout(): List<CellSetup> = listOf(
            Position(0, 5), Position(0, 6), Position(0, 7),
            Position(1, 6), Position(1, 7),
            Position(2, 7),
            Position(5, 0),
            Position(6, 0), Position(6, 1),
            Position(7, 0), Position(7, 1), Position(7, 2)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun archwayCutout(): List<CellSetup> = listOf(
            Position(0, 0), Position(0, 7),
            Position(6, 3), Position(6, 4), Position(7, 3), Position(7, 4)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun frameCutout(): List<CellSetup> = listOf(
            Position(2, 2), Position(2, 5), Position(5, 2), Position(5, 5)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun hourglassCutout(): List<CellSetup> = listOf(
            Position(2, 0), Position(3, 0), Position(3, 1), Position(4, 0), Position(4, 1), Position(5, 0),
            Position(2, 7), Position(3, 7), Position(3, 6), Position(4, 7), Position(4, 6), Position(5, 7)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun fortressCutout(): List<CellSetup> = listOf(
            Position(0, 0), Position(0, 7),
            Position(2, 3), Position(2, 4),
            Position(5, 3), Position(5, 4),
            Position(7, 0), Position(7, 7)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }

        fun spiralCutout(): List<CellSetup> = listOf(
            Position(1, 1), Position(1, 2), Position(2, 1),
            Position(5, 6), Position(6, 5), Position(6, 6),
            Position(3, 4), Position(4, 3)
        ).map { CellSetup(it, obstacle = ObstacleType.RESTRICTED) }
    }
}
