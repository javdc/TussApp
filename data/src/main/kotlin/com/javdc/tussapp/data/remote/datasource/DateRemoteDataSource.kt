package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.data.remote.api.DateService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.data.remote.util.RemoteErrorManager
import com.javdc.tussapp.domain.model.DateVersion
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow

interface DateRemoteDataSource {
    fun getDates(): Flow<AsyncResult<List<DateVersion>>>
}

class DateRemoteDataSourceImpl(
    private val dateService: DateService,
    private val remoteErrorManager: RemoteErrorManager,
) : DateRemoteDataSource {

    override fun getDates(): Flow<AsyncResult<List<DateVersion>>> =
        remoteErrorManager.wrap {
            dateService
                .getDates()
                .toDomain()
        }
}
