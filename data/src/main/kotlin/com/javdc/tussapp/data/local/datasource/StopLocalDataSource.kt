package com.javdc.tussapp.data.local.datasource

import android.content.SharedPreferences
import androidx.core.content.edit
import com.javdc.tussapp.data.local.dao.StopDAO
import com.javdc.tussapp.data.local.mapper.toDomain
import com.javdc.tussapp.data.local.mapper.toDBO
import com.javdc.tussapp.data.local.model.StopLineCrossReferenceDBO
import com.javdc.tussapp.domain.model.Stop
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface StopLocalDataSource {
    suspend fun getStopsWithLines(): Flow<List<Stop>>
    suspend fun deleteAllAndInsertStopsWithLines(stops: List<Stop>)
    suspend fun getStopsSyncVersion(): Int?
    suspend fun saveStopsSyncVersion(version: Int)
}

class StopLocalDataSourceImpl(
    private val stopDAO: StopDAO,
    private val sharedPreferences: SharedPreferences,
) : StopLocalDataSource {

    override suspend fun getStopsWithLines(): Flow<List<Stop>> =
        stopDAO.getStopsWithLines().map { list -> list.map { it.toDomain() } }

    override suspend fun deleteAllAndInsertStopsWithLines(stops: List<Stop>) {
        val lines = stops.flatMap { it.lines }.distinctBy { it.id }
        val stopLinesCrossReferences = stops.flatMap { stop ->
            stop.lines.map { line ->
                StopLineCrossReferenceDBO(stop.code, line.id)
            }
        }
        stopDAO.deleteAllAndInsertStopsWithLines(
            stops = stops.map { it.toDBO() },
            lines = lines.map { it.toDBO() },
            stopLineCrossReferences = stopLinesCrossReferences,
        )
    }

    override suspend fun getStopsSyncVersion() =
        sharedPreferences.getInt(KEY_SYNCED_VERSION, -1).takeUnless { it == -1 }

    override suspend fun saveStopsSyncVersion(version: Int) =
        sharedPreferences.edit { putInt(KEY_SYNCED_VERSION, version) }

    private companion object {
        private const val KEY_SYNCED_VERSION = "synced_version"
    }
}
