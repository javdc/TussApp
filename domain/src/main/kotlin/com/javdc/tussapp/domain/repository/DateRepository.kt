package com.javdc.tussapp.domain.repository

import com.javdc.tussapp.domain.model.DateVersion
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface DateRepository {
    suspend fun getDateVersions(): Flow<AsyncResult<List<DateVersion>>>
    suspend fun getDateVersionsFromLocal(): Flow<List<DateVersion>>
    suspend fun syncDateVersionsInLocal(): AsyncResult<Unit>
    suspend fun getVersion(date: LocalDate): Int?
}
