package com.gempop.game.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LevelValidationTest {

    @Test
    fun all300LevelsGeneratePlayableBoardsAndAchievableObjectives() {
        val levels = LevelRepository.levels
        assertEquals(300, levels.size)

        val zones = LevelRepository.zones
        assertEquals(10, zones.size)
        val coveredLevels = zones.flatMap { it.levelRange.toList() }
        assertEquals((1..300).toList(), coveredLevels)

        val engine = BoardEngine(Random(1234L))

        levels.forEach { level ->
            val board = engine.createBoard(level)
            assertTrue("Level ${level.levelNumber} should have 0 initial matches", MatchDetector.findMatches(board).isEmpty())
            assertTrue("Level ${level.levelNumber} should have >= 1 valid move", engine.findPossibleMoves(board).isNotEmpty())
            assertTrue("Level ${level.levelNumber} must have >= 1 objective", level.objectives.isNotEmpty())
            assertTrue("Level ${level.levelNumber} zoneIndex valid", level.zoneIndex in 1..10)

            var iceCount = 0
            var woodCount = 0
            var stoneCount = 0
            var frozenCount = 0
            var lockedCount = 0
            var diamondCount = 0

            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val cell = board[r][c]
                    if (cell.obstacle == ObstacleType.ICE) iceCount++
                    if (cell.obstacle == ObstacleType.WOOD_CRATE) woodCount++
                    if (cell.obstacle == ObstacleType.STONE_BLOCKER) stoneCount++
                    if (cell.obstacle == ObstacleType.LOCKED) lockedCount++
                    if (cell.frozenLayers > 0) frozenCount++
                    if (cell.gem?.isCollectible == true) diamondCount++
                }
            }

            level.objectives.forEach { obj ->
                when (obj.type) {
                    ObjectiveType.CLEAR_ICE -> assertTrue(
                        "Level ${level.levelNumber}: ice objective ${obj.targetAmount} > board ice $iceCount",
                        iceCount >= obj.targetAmount
                    )
                    ObjectiveType.CLEAR_WOOD -> assertTrue(
                        "Level ${level.levelNumber}: wood objective ${obj.targetAmount} > board wood $woodCount",
                        woodCount >= obj.targetAmount
                    )
                    ObjectiveType.CLEAR_STONE -> assertTrue(
                        "Level ${level.levelNumber}: stone objective ${obj.targetAmount} > board stone $stoneCount",
                        stoneCount >= obj.targetAmount
                    )
                    ObjectiveType.CLEAR_FROZEN -> assertTrue(
                        "Level ${level.levelNumber}: frozen objective ${obj.targetAmount} > board frozen $frozenCount",
                        frozenCount >= obj.targetAmount
                    )
                    ObjectiveType.CLEAR_LOCKED -> assertTrue(
                        "Level ${level.levelNumber}: locked objective ${obj.targetAmount} > board locked $lockedCount",
                        lockedCount >= obj.targetAmount
                    )
                    ObjectiveType.COLLECT_DIAMONDS -> assertTrue(
                        "Level ${level.levelNumber}: diamond objective ${obj.targetAmount} > board diamonds $diamondCount",
                        diamondCount >= obj.targetAmount
                    )
                    else -> Unit
                }
            }
        }

        // Verify difficulty hardness escalates across zones
        val zone1ScoreAvg = levels.filter { it.zoneIndex == 1 }.map { it.targetScore }.average()
        val zone10ScoreAvg = levels.filter { it.zoneIndex == 10 }.map { it.targetScore }.average()
        assertTrue("Zone 10 target scores should be much harder than Zone 1", zone10ScoreAvg > zone1ScoreAvg * 3.0)
    }

    @Test
    fun dailyPuzzleGeneratesCleanlyAcrossAllSeeds() {
        val engine = BoardEngine(Random(99L))
        for (seed in 0L..10L) {
            val daily = LevelRepository.getDailyPuzzle(seed)
            val board = engine.createBoard(daily)
            assertTrue(MatchDetector.findMatches(board).isEmpty())
            assertTrue(engine.findPossibleMoves(board).isNotEmpty())
        }
    }
}
