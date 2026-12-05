package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.common.util.serverDateTimeFormatter
import com.javdc.tussapp.data.remote.api.StopService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.domain.model.LineStop
import com.javdc.tussapp.domain.model.LinesResponse
import com.javdc.tussapp.domain.model.Stop
import com.javdc.tussapp.domain.model.StopEstimatesResponse
import java.time.LocalDateTime

interface StopRemoteDataSource {
    suspend fun getStopEstimates(stopCode: Int): StopEstimatesResponse
    suspend fun getStops(version: Int): List<Stop>
    suspend fun getLines(date: LocalDateTime): LinesResponse
    suspend fun getLineDirectionStops(lineId: Int, direction: Int, date: LocalDateTime): List<LineStop>
}

class StopRemoteDataSourceImpl(
    private val stopService: StopService,
) : StopRemoteDataSource {

    override suspend fun getStopEstimates(stopCode: Int): StopEstimatesResponse =
        stopService
            .getStopEstimates(stopCode)
            .toDomain()

    override suspend fun getStops(version: Int): List<Stop> =
        stopService
            .getStops(version)
            .map { it.toDomain() }

    override suspend fun getLines(date: LocalDateTime): LinesResponse =
        stopService
            .getLines(date.format(serverDateTimeFormatter))
            .toDomain()

    override suspend fun getLineDirectionStops(lineId: Int, direction: Int, date: LocalDateTime): List<LineStop> =
        stopService
            .getLineStops(lineId, direction, date.format(serverDateTimeFormatter))
            .map { it.toDomain() }
}
