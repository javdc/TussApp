package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.common.util.serverDateTimeFormatter
import com.javdc.tussapp.data.remote.api.StopService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.data.remote.util.RemoteErrorManager
import com.javdc.tussapp.domain.model.LineStop
import com.javdc.tussapp.domain.model.LinesResponse
import com.javdc.tussapp.domain.model.Stop
import com.javdc.tussapp.domain.model.StopEstimatesResponse
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface StopRemoteDataSource {
    fun getStopEstimates(stopCode: Int): Flow<AsyncResult<StopEstimatesResponse>>
    fun getStops(version: Int): Flow<AsyncResult<List<Stop>>>
    fun getLines(date: LocalDateTime): Flow<AsyncResult<LinesResponse>>
    fun getLineDirectionStops(lineId: Int, direction: Int, date: LocalDateTime): Flow<AsyncResult<List<LineStop>>>
}

class StopRemoteDataSourceImpl(
    private val stopService: StopService,
    private val remoteErrorManager: RemoteErrorManager,
) : StopRemoteDataSource {

    override fun getStopEstimates(stopCode: Int): Flow<AsyncResult<StopEstimatesResponse>> =
        remoteErrorManager.wrap {
            stopService
                .getStopEstimates(stopCode)
                .toDomain()
        }

    override fun getStops(version: Int): Flow<AsyncResult<List<Stop>>> =
        remoteErrorManager.wrap {
            stopService
                .getStops(version)
                .map { it.toDomain() }
        }

    override fun getLines(date: LocalDateTime): Flow<AsyncResult<LinesResponse>> =
        remoteErrorManager.wrap {
            stopService
                .getLines(date.format(serverDateTimeFormatter))
                .toDomain()
        }

    override fun getLineDirectionStops(lineId: Int, direction: Int, date: LocalDateTime): Flow<AsyncResult<List<LineStop>>> =
        remoteErrorManager.wrap {
            stopService
                .getLineStops(lineId, direction, date.format(serverDateTimeFormatter))
                .map { it.toDomain() }
        }
}
