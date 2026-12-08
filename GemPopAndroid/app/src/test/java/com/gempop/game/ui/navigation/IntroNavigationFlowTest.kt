package com.gempop.game.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntroNavigationFlowTest {

    @Test
    fun launchSequenceStartsWithStudioIntroThenGameLoadingThenMainMenuForReturningPlayer() {
        val coordinator = LaunchSequenceCoordinator()
        assertEquals(LaunchStage.STUDIO_INTRO, coordinator.currentStage)
        assertFalse(coordinator.hasCompletedStudioIntro)

        val afterIntro = coordinator.onStudioIntroFinishedOrSkipped()
        assertEquals(LaunchStage.GAME_LOADING, afterIntro)
        assertTrue(coordinator.hasCompletedStudioIntro)

        val afterLoading = coordinator.onGameLoadingFinished(
            tutorialCompleted = true,
            highestUnlockedLevel = 4
        )
        assertEquals(LaunchStage.MAIN_MENU, afterLoading)
    }

    @Test
    fun firstTimePlayerRoutesToWelcomeBeforeMainMenuAndNeverReplaysStudioIntro() {
        val coordinator = LaunchSequenceCoordinator()
        assertEquals(LaunchStage.STUDIO_INTRO, coordinator.currentStage)

        val afterSkip = coordinator.onStudioIntroFinishedOrSkipped()
        assertEquals(LaunchStage.GAME_LOADING, afterSkip)

        val afterLoading = coordinator.onGameLoadingFinished(
            tutorialCompleted = false,
            highestUnlockedLevel = 1
        )
        assertEquals(LaunchStage.WELCOME, afterLoading)

        val afterWelcome = coordinator.onWelcomeCompleted()
        assertEquals(LaunchStage.MAIN_MENU, afterWelcome)

        // Returning to main menu after gameplay must stay at MAIN_MENU and never replay STUDIO_INTRO
        val afterReturn = coordinator.onReturnToMainMenu()
        assertEquals(LaunchStage.MAIN_MENU, afterReturn)
        assertTrue(coordinator.hasCompletedStudioIntro)
    }

    @Test
    fun duplicateSkipOrFinishCallsAreIdempotent() {
        val coordinator = LaunchSequenceCoordinator()
        assertEquals(LaunchStage.GAME_LOADING, coordinator.onStudioIntroFinishedOrSkipped())
        // Second call while in GAME_LOADING does not skip GAME_LOADING or revert to STUDIO_INTRO
        assertEquals(LaunchStage.GAME_LOADING, coordinator.onStudioIntroFinishedOrSkipped())

        assertEquals(
            LaunchStage.MAIN_MENU,
            coordinator.onGameLoadingFinished(tutorialCompleted = true, highestUnlockedLevel = 1)
        )
        assertEquals(
            LaunchStage.MAIN_MENU,
            coordinator.onGameLoadingFinished(tutorialCompleted = false, highestUnlockedLevel = 1)
        )
    }
}
