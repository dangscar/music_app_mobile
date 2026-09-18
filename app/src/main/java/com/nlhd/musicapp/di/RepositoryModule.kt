package com.nlhd.musicapp.di

import com.nlhd.data.local.TokenManager
import com.nlhd.data.repository.AuthRepositoryImpl
import com.nlhd.data.repository.HomeRepositoryImpl
import com.nlhd.data.repository.ListeningHistoryRepositoryImpl
import com.nlhd.data.repository.PlaylistRepositoryImpl
import com.nlhd.data.repository.SearchRepositoryImp
import com.nlhd.data.repository.SongRepositoryImpl
import com.nlhd.data.repository.TopicRepositoryImpl
import com.nlhd.domain.repository.AuthRepository
import com.nlhd.domain.repository.HomeRepository
import com.nlhd.domain.repository.ListeningHistoryRepository
import com.nlhd.domain.repository.PlaylistRepository
import com.nlhd.domain.repository.SearchRepository
import com.nlhd.domain.repository.SongRepository
import com.nlhd.domain.repository.TopicRepository
import com.nlhd.domain.repository.TokenRepository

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
    abstract fun bindSongRepository(
        songRepositoryImpl: SongRepositoryImpl
    ): SongRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindHomeRepository(
        homeRepositoryImpl: HomeRepositoryImpl
    ): HomeRepository

    @Binds
    @Singleton
    abstract fun bindTopicRepository(
        topicRepositoryImpl: TopicRepositoryImpl
    ): TopicRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        playlistRepositoryImpl: PlaylistRepositoryImpl
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindTokenRepository(
        tokenManager: TokenManager
    ): TokenRepository

    @Binds
    @Singleton
    abstract fun bindSearchRepository(
        searchRepositoryImpl: SearchRepositoryImp
    ): SearchRepository

    @Binds
    @Singleton
    abstract fun bindListeningHistoryRepository(
        listeningHistoryRepositoryImpl: ListeningHistoryRepositoryImpl
    ): ListeningHistoryRepository
}
