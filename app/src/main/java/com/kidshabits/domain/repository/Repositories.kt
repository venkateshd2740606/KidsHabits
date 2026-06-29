package com.kidshabits.domain.repository

import com.kidshabits.domain.model.Achievement
import com.kidshabits.domain.model.ChallengeRecord
import com.kidshabits.domain.model.ChallengeType
import com.kidshabits.domain.model.KidsHabitsGame
import com.kidshabits.domain.model.KidsHabitsLevel
import com.kidshabits.domain.model.Difficulty
import com.kidshabits.domain.model.EconomyState
import com.kidshabits.domain.model.PuzzleProfile
import com.kidshabits.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): KidsHabitsGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): KidsHabitsGame
    suspend fun createTutorialGame(tutorialIndex: Int): KidsHabitsGame?
    suspend fun createEndlessGame(wave: Int): KidsHabitsGame
    suspend fun saveGame(game: KidsHabitsGame): Long
    suspend fun getGame(gameId: Long): KidsHabitsGame?
    suspend fun getInProgressGame(): KidsHabitsGame?
    fun observeInProgressGame(): Flow<KidsHabitsGame?>
    suspend fun completeGame(game: KidsHabitsGame): KidsHabitsGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): KidsHabitsLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): KidsHabitsGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: KidsHabitsGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: KidsHabitsGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.kidshabits.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.kidshabits.domain.model.UserPreferences) -> com.kidshabits.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
