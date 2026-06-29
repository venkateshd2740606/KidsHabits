package com.kidshabits.multiplayer

import com.kidshabits.domain.model.KidsHabitsGame
import com.kidshabits.domain.model.Difficulty
import com.kidshabits.domain.model.HabitStepMode
import com.kidshabits.domain.model.MultiplayerMode
import com.kidshabits.domain.model.MultiplayerSession
import com.kidshabits.engine.KidsHabitsEngine
import com.kidshabits.engine.KidsHabitsGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: KidsHabitsGame? = null
    private var botGame: KidsHabitsGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = KidsHabitsGenerator.generate(seed, 1, difficulty)
        val game = KidsHabitsEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): KidsHabitsGame? = playerGame

    fun applyPlayerAction(game: KidsHabitsGame, action: (KidsHabitsGame) -> KidsHabitsGame): KidsHabitsGame? {
        val current = playerGame ?: return null
        if (current != game) return null
        val updated = action(current)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): KidsHabitsGame? {
        var game = botGame ?: return null
        game = when (game.currentStep) {
            HabitStepMode.STORY -> {
                if (KidsHabitsEngine.canNextStoryLine(game)) {
                    KidsHabitsEngine.nextStoryLine(game)
                } else {
                    KidsHabitsEngine.nextStep(game)
                }
            }
            HabitStepMode.QUIZ -> {
                val answer = KidsHabitsEngine.botQuizAnswer(game) ?: return game
                val answered = KidsHabitsEngine.selectQuizAnswer(game, answer)
                if (answered.lastAnswerCorrect == true) KidsHabitsEngine.nextStep(answered) else answered
            }
            HabitStepMode.STICKER -> KidsHabitsEngine.collectSticker(game)
            null -> game
        }
        playerGame = game
        botGame = game
        val session = _session.value
        if (session != null && game.isCompleted) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + 1,
                activePlayerName = playerName
            )
        }
        return game
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = KidsHabitsGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = KidsHabitsEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
