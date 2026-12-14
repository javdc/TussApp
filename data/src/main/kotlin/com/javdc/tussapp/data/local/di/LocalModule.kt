package com.javdc.tussapp.data.local.di

import android.content.Context
import android.content.SharedPreferences
import androidx.room.Room
import com.javdc.tussapp.data.local.dao.CardDAO
import com.javdc.tussapp.data.local.dao.DateVersionDAO
import com.javdc.tussapp.data.local.dao.FavoriteStopDAO
import com.javdc.tussapp.data.local.dao.StopDAO
import com.javdc.tussapp.data.local.database.AppDatabase
import com.javdc.tussapp.data.local.datasource.BackupDataSource
import com.javdc.tussapp.data.local.datasource.BackupDataSourceImpl
import com.javdc.tussapp.data.local.datasource.CardLocalDataSource
import com.javdc.tussapp.data.local.datasource.CardLocalDataSourceImpl
import com.javdc.tussapp.data.local.datasource.DateLocalDataSource
import com.javdc.tussapp.data.local.datasource.DateLocalDataSourceImpl
import com.javdc.tussapp.data.local.datasource.FavoriteStopLocalDataSource
import com.javdc.tussapp.data.local.datasource.FavoriteStopLocalDataSourceImpl
import com.javdc.tussapp.data.local.datasource.StopLocalDataSource
import com.javdc.tussapp.data.local.datasource.StopLocalDataSourceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocalModule {

    @Provides
    @Singleton
    fun provideRoom(@ApplicationContext context: Context): AppDatabase =
        Room
            .databaseBuilder(context, AppDatabase::class.java, "tussapp-database")
            .build()

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)

    @Provides
    @Singleton
    fun provideCardStatusDAO(database: AppDatabase): CardDAO =
        database.cardStatusDAO()

    @Provides
    @Singleton
    fun provideDateVersionDAO(database: AppDatabase): DateVersionDAO =
        database.dateVersionDAO()

    @Provides
    @Singleton
    fun provideFavoriteStopDAO(database: AppDatabase): FavoriteStopDAO =
        database.favoriteStopDAO()

    @Provides
    @Singleton
    fun provideStopDAO(database: AppDatabase): StopDAO =
        database.stopDAO()

    @Provides
    @Singleton
    fun provideCardStatusLocalDataSource(cardDAO: CardDAO): CardLocalDataSource =
        CardLocalDataSourceImpl(cardDAO)

    @Provides
    @Singleton
    fun provideDateLocalDataSource(dateVersionDAO: DateVersionDAO): DateLocalDataSource =
        DateLocalDataSourceImpl(dateVersionDAO)

    @Provides
    @Singleton
    fun provideFavoriteStopLocalDataSource(favoriteStopDAO: FavoriteStopDAO): FavoriteStopLocalDataSource =
        FavoriteStopLocalDataSourceImpl(favoriteStopDAO)

    @Provides
    @Singleton
    fun provideStopLocalDataSource(stopDAO: StopDAO, sharedPreferences: SharedPreferences): StopLocalDataSource =
        StopLocalDataSourceImpl(stopDAO, sharedPreferences)

    @Provides
    @Singleton
    @Named("backupJson")
    fun provideBackupJson(): Json =
        Json {
            ignoreUnknownKeys = true
            prettyPrint = true
            explicitNulls = false
        }

    @Provides
    @Singleton
    fun provideBackupDataSource(
        @ApplicationContext context: Context,
        @Named("backupJson") json: Json,
    ): BackupDataSource = BackupDataSourceImpl(context, json)
}
