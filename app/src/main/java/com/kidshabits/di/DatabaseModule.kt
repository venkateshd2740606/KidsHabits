package com.kidshabits.di

import android.content.Context
import androidx.room.Room
import com.kidshabits.data.local.database.KidsHabitsDatabase
import com.kidshabits.data.local.database.dao.AchievementDao
import com.kidshabits.data.local.database.dao.ChallengeDao
import com.kidshabits.data.local.database.dao.EconomyDao
import com.kidshabits.data.local.database.dao.GameDao
import com.kidshabits.data.local.database.dao.ProfileDao
import com.kidshabits.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KidsHabitsDatabase =
        Room.databaseBuilder(context, KidsHabitsDatabase::class.java, "kidshabits.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: KidsHabitsDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: KidsHabitsDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: KidsHabitsDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: KidsHabitsDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: KidsHabitsDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: KidsHabitsDatabase): ProfileDao = db.profileDao()
}
