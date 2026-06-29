package com.kidshabits.engine

import com.kidshabits.domain.model.Difficulty
import com.kidshabits.domain.model.GameStatus
import com.kidshabits.domain.model.HabitStepMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KidsHabitsEngineTest {

    @Test
    fun tutorialLevel_isValid() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(KidsHabitsEngine.validateLevel(level))
    }

    @Test
    fun nextStoryLine_advancesThroughStory() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = KidsHabitsEngine.createInitialGame(level)
        assertEquals(0, game.currentStoryLineIndex)
        game = KidsHabitsEngine.nextStoryLine(game)
        assertEquals(1, game.currentStoryLineIndex)
    }

    @Test
    fun nextStep_advancesFromStoryToQuiz() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = KidsHabitsEngine.createInitialGame(level)
        repeat(level.lesson.storyLines.size - 1) {
            game = KidsHabitsEngine.nextStoryLine(game)
        }
        game = KidsHabitsEngine.nextStep(game)
        assertEquals(HabitStepMode.QUIZ, game.currentStep)
    }

    @Test
    fun selectQuizAnswer_correctAdvancesToSticker() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = KidsHabitsEngine.createInitialGame(level)
        repeat(level.lesson.storyLines.size - 1) { game = KidsHabitsEngine.nextStoryLine(game) }
        game = KidsHabitsEngine.nextStep(game)
        game = KidsHabitsEngine.selectQuizAnswer(game, level.lesson.quizCorrectIndex)
        assertTrue(game.lastAnswerCorrect == true)
        game = KidsHabitsEngine.nextStep(game)
        assertEquals(HabitStepMode.STICKER, game.currentStep)
    }

    @Test
    fun collectSticker_completesLevel() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = KidsHabitsEngine.createInitialGame(level)
        repeat(level.lesson.storyLines.size - 1) { game = KidsHabitsEngine.nextStoryLine(game) }
        game = KidsHabitsEngine.nextStep(game)
        game = KidsHabitsEngine.selectQuizAnswer(game, level.lesson.quizCorrectIndex)
        game = KidsHabitsEngine.nextStep(game)
        game = KidsHabitsEngine.collectSticker(game)
        assertTrue(game.isCompleted)
        assertTrue(game.stickersEarned.contains(level.lesson.stickerReward))
    }

    @Test
    fun habitBank_hasAtLeast12Lessons() {
        assertTrue(HabitBank.all.size >= 12)
    }

    @Test
    fun generatedLevel_isValid() {
        val level = KidsHabitsGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(KidsHabitsEngine.validateLevel(level))
    }

    @Test
    fun applyHint_eliminatesWrongOption() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = KidsHabitsEngine.createInitialGame(level)
        repeat(level.lesson.storyLines.size - 1) { game = KidsHabitsEngine.nextStoryLine(game) }
        game = KidsHabitsEngine.nextStep(game)
        assertTrue(KidsHabitsEngine.canApplyHint(game))
        val hinted = KidsHabitsEngine.applyHint(game)
        assertTrue(hinted.eliminatedQuizOptions.isNotEmpty())
        assertFalse(hinted.eliminatedQuizOptions.contains(level.lesson.quizCorrectIndex))
    }
}
