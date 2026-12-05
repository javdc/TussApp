package com.javdc.tussapp.domain.repository

import com.javdc.tussapp.domain.model.LineStop
import com.javdc.tussapp.domain.model.LinesResponse
import com.javdc.tussapp.domain.model.Stop
import com.javdc.tussapp.domain.model.StopEstimatesResponse
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface StopRepository {
    suspend fun getStopEstimates(stopCode: Int): Flow<AsyncResult<StopEstimatesResponse>>
    suspend fun getStops(version: Int): Flow<AsyncResult<List<Stop>>>
    suspend fun getLines(date: LocalDateTime): Flow<AsyncResult<LinesResponse>>
    suspend fun getLineDirectionStops(lineId: Int, direction: Int, date: LocalDateTime): Flow<AsyncResult<List<LineStop>>>
    suspend fun getStopsWithLinesFromLocal(): Flow<List<Stop>>
    suspend fun getStopsSyncedVersion(): Int?
    suspend fun syncStopsInLocal(version: Int): AsyncResult<Unit>
}
