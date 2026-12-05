package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.data.remote.api.DateService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.domain.model.DateVersion

interface DateRemoteDataSource {
    suspend fun getDates(): List<DateVersion>
}

class DateRemoteDataSourceImpl(
    private val dateService: DateService,
) : DateRemoteDataSource {

    override suspend fun getDates(): List<DateVersion> =
        dateService
            .getDates()
            .toDomain()
}
