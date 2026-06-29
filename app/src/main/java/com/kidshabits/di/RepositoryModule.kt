package com.kidshabits.di

import com.kidshabits.data.repository.ChallengeRepositoryImpl
import com.kidshabits.data.repository.GameRepositoryImpl
import com.kidshabits.data.repository.PreferencesRepositoryImpl
import com.kidshabits.data.repository.ProgressionRepositoryImpl
import com.kidshabits.domain.repository.ChallengeRepository
import com.kidshabits.domain.repository.GameRepository
import com.kidshabits.domain.repository.PreferencesRepository
import com.kidshabits.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
