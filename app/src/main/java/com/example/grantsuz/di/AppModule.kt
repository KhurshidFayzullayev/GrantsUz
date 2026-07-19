package com.example.grantsuz.di

import com.example.grantsuz.data.repository.AuthRepository
import com.example.grantsuz.data.repository.GrantRepository
import com.example.grantsuz.data.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideAuthRepository() = AuthRepository()

    @Provides @Singleton
    fun provideGrantRepository() = GrantRepository()

    @Provides @Singleton
    fun provideUserRepository() = UserRepository()
}