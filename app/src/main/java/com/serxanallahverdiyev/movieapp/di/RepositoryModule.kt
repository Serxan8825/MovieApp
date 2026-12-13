package com.serxanallahverdiyev.movieapp.di

import com.serxanallahverdiyev.movieapp.data.repository.AuthRepositoryImpl
import com.serxanallahverdiyev.movieapp.data.repository.MovieRepositoryImpl
import com.serxanallahverdiyev.movieapp.data.repository.SocialRepositoryImpl
import com.serxanallahverdiyev.movieapp.domain.repository.AuthRepository
import com.serxanallahverdiyev.movieapp.domain.repository.MovieRepository
import com.serxanallahverdiyev.movieapp.domain.repository.SocialRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        movieRepositoryImpl: MovieRepositoryImpl
    ): MovieRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindSocialRepository(
        socialRepositoryImpl: SocialRepositoryImpl
    ): SocialRepository
}
