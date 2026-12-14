package com.javdc.tussapp.data.di

import com.javdc.tussapp.data.local.datasource.BackupDataSource
import com.javdc.tussapp.data.local.datasource.CardLocalDataSource
import com.javdc.tussapp.data.local.datasource.DateLocalDataSource
import com.javdc.tussapp.data.local.datasource.FavoriteStopLocalDataSource
import com.javdc.tussapp.data.local.datasource.StopLocalDataSource
import com.javdc.tussapp.data.remote.datasource.CardRemoteDataSource
import com.javdc.tussapp.data.remote.datasource.DateRemoteDataSource
import com.javdc.tussapp.data.remote.datasource.NoticeRemoteDataSource
import com.javdc.tussapp.data.remote.datasource.StopRemoteDataSource
import com.javdc.tussapp.data.repository.BackupRepositoryImpl
import com.javdc.tussapp.data.repository.CardRepositoryImpl
import com.javdc.tussapp.data.repository.DateRepositoryImpl
import com.javdc.tussapp.data.repository.FavoriteStopRepositoryImpl
import com.javdc.tussapp.data.repository.NoticeRepositoryImpl
import com.javdc.tussapp.data.repository.StopRepositoryImpl
import com.javdc.tussapp.domain.repository.BackupRepository
import com.javdc.tussapp.domain.repository.CardRepository
import com.javdc.tussapp.domain.repository.DateRepository
import com.javdc.tussapp.domain.repository.FavoriteStopRepository
import com.javdc.tussapp.domain.repository.NoticeRepository
import com.javdc.tussapp.domain.repository.StopRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCardRepository(
        cardRemoteDataSource: CardRemoteDataSource,
        cardLocalDataSource: CardLocalDataSource,
    ): CardRepository = CardRepositoryImpl(
        cardRemoteDataSource,
        cardLocalDataSource,
    )

    @Provides
    @Singleton
    fun provideDateRepository(
        dateRemoteDataSource: DateRemoteDataSource,
        dateLocalDataSource: DateLocalDataSource,
    ): DateRepository = DateRepositoryImpl(
        dateRemoteDataSource,
        dateLocalDataSource,
    )

    @Provides
    @Singleton
    fun provideFavoriteStopRepository(
        favoriteStopLocalDataSource: FavoriteStopLocalDataSource,
    ): FavoriteStopRepository = FavoriteStopRepositoryImpl(
        favoriteStopLocalDataSource,
    )

    @Provides
    @Singleton
    fun provideNoticeRepository(
        noticeRemoteDataSource: NoticeRemoteDataSource,
    ): NoticeRepository = NoticeRepositoryImpl(
        noticeRemoteDataSource,
    )

    @Provides
    @Singleton
    fun provideStopRepository(
        stopRemoteDataSource: StopRemoteDataSource,
        stopLocalDataSource: StopLocalDataSource,
    ): StopRepository = StopRepositoryImpl(
        stopRemoteDataSource,
        stopLocalDataSource,
    )

    @Provides
    @Singleton
    fun provideBackupRepository(
        backupDataSource: BackupDataSource,
    ): BackupRepository = BackupRepositoryImpl(backupDataSource)
}
