package com.javdc.tussapp.data.local.datasource

import com.javdc.tussapp.data.local.dao.FavoriteStopDAO
import com.javdc.tussapp.data.local.mapper.toDomain
import com.javdc.tussapp.data.local.model.FavoriteStopDBO
import com.javdc.tussapp.domain.model.FavoriteStop
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface FavoriteStopLocalDataSource {
    suspend fun getFavoriteStops(): Flow<List<FavoriteStop>>
    suspend fun isStopFavorite(code: Int): Flow<Boolean>
    suspend fun addStopToFavorites(code: Int)
    suspend fun addStopsToFavorites(codes: List<Int>)
    suspend fun removeStopFromFavorites(code: Int)
}

class FavoriteStopLocalDataSourceImpl(
    private val favoriteStopDAO: FavoriteStopDAO,
) : FavoriteStopLocalDataSource {

    override suspend fun getFavoriteStops(): Flow<List<FavoriteStop>> =
        favoriteStopDAO.getFavoriteStops().map { list -> list.map { it.toDomain() } }

    override suspend fun isStopFavorite(code: Int): Flow<Boolean> =
        favoriteStopDAO.isStopFavorite(code)

    override suspend fun addStopToFavorites(code: Int) {
        favoriteStopDAO.insertFavoriteStop(FavoriteStopDBO(code))
    }

    override suspend fun addStopsToFavorites(codes: List<Int>) {
        if (codes.isNotEmpty()) {
            favoriteStopDAO.insertFavoriteStops(codes.map { FavoriteStopDBO(it) })
        }
    }

    override suspend fun removeStopFromFavorites(code: Int) {
        favoriteStopDAO.removeFavoriteStop(code)
    }
}
