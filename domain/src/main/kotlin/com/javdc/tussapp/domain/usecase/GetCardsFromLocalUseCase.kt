package com.javdc.tussapp.domain.usecase

import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.repository.CardRepository
import kotlinx.coroutines.flow.Flow

interface GetCardsFromLocalUseCase {
    suspend operator fun invoke(): Flow<List<Card>>
}

class GetCardsFromLocalUseCaseImpl(private val repository: CardRepository) : GetCardsFromLocalUseCase {
    override suspend operator fun invoke(): Flow<List<Card>> =
        repository.getCardsFromLocal()
}
