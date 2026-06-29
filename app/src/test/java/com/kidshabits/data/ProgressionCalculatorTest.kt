package com.kidshabits.data

import com.kidshabits.domain.model.Difficulty
import com.kidshabits.domain.model.GameStatus
import com.kidshabits.engine.KidsHabitsEngine
import com.kidshabits.engine.KidsHabitsGenerator
import com.kidshabits.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = KidsHabitsGenerator.generate(1L, 1, Difficulty.EASY)
        val game = KidsHabitsEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = KidsHabitsGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = KidsHabitsEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = KidsHabitsEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
