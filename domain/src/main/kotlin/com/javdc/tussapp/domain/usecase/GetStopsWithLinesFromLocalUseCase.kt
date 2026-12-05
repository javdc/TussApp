package com.javdc.tussapp.domain.usecase

import com.javdc.tussapp.domain.model.Stop
import com.javdc.tussapp.domain.repository.StopRepository
import kotlinx.coroutines.flow.Flow

interface GetStopsWithLinesFromLocalUseCase {
    suspend operator fun invoke(): Flow<List<Stop>>
}

class GetStopsWithLinesFromLocalUseCaseImpl(private val repository: StopRepository) : GetStopsWithLinesFromLocalUseCase {
    override suspend operator fun invoke(): Flow<List<Stop>> =
        repository.getStopsWithLinesFromLocal()
}
