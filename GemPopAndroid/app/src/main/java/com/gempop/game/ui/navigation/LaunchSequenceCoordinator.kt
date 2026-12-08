package com.gempop.game.ui.navigation

enum class LaunchStage {
    STUDIO_INTRO,
    GAME_LOADING,
    WELCOME,
    MAIN_MENU
}

/**
 * Pure Kotlin state coordinator for the app launch sequence:
 * KBM STUDIOS -> GEM POP Loading Screen -> GEM POP Welcome / Main Menu.
 * Ensures the studio intro runs once per launch and handles skip/completion idempotently.
 */
class LaunchSequenceCoordinator(
    initialStage: LaunchStage = LaunchStage.STUDIO_INTRO
) {
    var currentStage: LaunchStage = initialStage
        private set

    var hasCompletedStudioIntro: Boolean = false
        private set

    fun onStudioIntroFinishedOrSkipped(): LaunchStage {
        if (currentStage != LaunchStage.STUDIO_INTRO) {
            return currentStage
        }
        hasCompletedStudioIntro = true
        currentStage = LaunchStage.GAME_LOADING
        return currentStage
    }

    fun onGameLoadingFinished(
        tutorialCompleted: Boolean,
        highestUnlockedLevel: Int
    ): LaunchStage {
        if (currentStage != LaunchStage.GAME_LOADING) {
            return currentStage
        }
        currentStage = if (tutorialCompleted || highestUnlockedLevel > 1) {
            LaunchStage.MAIN_MENU
        } else {
            LaunchStage.WELCOME
        }
        return currentStage
    }

    fun onWelcomeCompleted(): LaunchStage {
        if (currentStage == LaunchStage.WELCOME) {
            currentStage = LaunchStage.MAIN_MENU
        }
        return currentStage
    }

    fun onReturnToMainMenu(): LaunchStage {
        currentStage = LaunchStage.MAIN_MENU
        return currentStage
    }
}
