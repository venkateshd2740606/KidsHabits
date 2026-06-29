package com.kidshabits.engine

import com.kidshabits.domain.model.Difficulty

object TutorialLevels {

    val all = (0 until 3).map { index ->
        KidsHabitsGenerator.buildLevel(
            seed = index + 1L,
            levelNumber = index + 1,
            difficulty = Difficulty.BEGINNER,
            lessonIndex = index,
            isTutorial = true
        )
    }

    fun getTutorialLevel(index: Int) = all.getOrNull(index)
}
