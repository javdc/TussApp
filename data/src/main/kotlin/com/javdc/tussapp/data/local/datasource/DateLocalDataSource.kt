package com.javdc.tussapp.data.local.datasource

import com.javdc.tussapp.data.local.dao.DateVersionDAO
import com.javdc.tussapp.data.local.mapper.toDBO
import com.javdc.tussapp.data.local.mapper.toDomain
import com.javdc.tussapp.data.local.model.DateVersionDBO
import com.javdc.tussapp.domain.model.DateVersion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

interface DateLocalDataSource {
    suspend fun getDateVersions(): List<DateVersion>
    fun getDateVersionsFlow(): Flow<List<DateVersion>>
    suspend fun deleteAllAndInsertDateVersions(dateVersions: List<DateVersion>)
    suspend fun getDateVersion(date: LocalDate): DateVersionDBO?
    suspend fun getVersion(date: LocalDate): Int?
}

class DateLocalDataSourceImpl(
    private val dateVersionDAO: DateVersionDAO,
) : DateLocalDataSource {

    override suspend fun getDateVersions(): List<DateVersion> =
        dateVersionDAO.getDateVersions().map { it.toDomain() }

    override fun getDateVersionsFlow(): Flow<List<DateVersion>> =
        dateVersionDAO.getDateVersionsFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun deleteAllAndInsertDateVersions(dateVersions: List<DateVersion>) =
        dateVersionDAO.insert(dateVersions.map { it.toDBO() })

    override suspend fun getDateVersion(date: LocalDate) =
        dateVersionDAO.getDateVersion(date.toString())

    override suspend fun getVersion(date: LocalDate) =
        dateVersionDAO.getVersion(date.toString())
}
