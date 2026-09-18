package com.nlhd.feature_player.di

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.Cache
import com.nlhd.feature_player.player.PlayerCacheManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    @Provides
    @Singleton
    @UnstableApi
    fun provideCache(@ApplicationContext context: Context): Cache {
        return PlayerCacheManager.getCache(context)
    }

    @Provides
    @Singleton
    @UnstableApi
    fun provideDataSourceFactory(
        @ApplicationContext context: Context
    ): DataSource.Factory {
        return PlayerCacheManager.getDataSourceFactory(context)
    }
}
