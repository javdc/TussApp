package com.javdc.tussapp.domain.repository

import com.javdc.tussapp.domain.model.FavoriteStop
import kotlinx.coroutines.flow.Flow

interface FavoriteStopRepository {
    suspend fun getFavoriteStops(): Flow<List<FavoriteStop>>
    suspend fun addStopToFavorites(code: Int)
    suspend fun addStopsToFavorites(codes: List<Int>)
    suspend fun isStopFavorite(code: Int): Flow<Boolean>
    suspend fun removeStopFromFavorites(code: Int)
}
