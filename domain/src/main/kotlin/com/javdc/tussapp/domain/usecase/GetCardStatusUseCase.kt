package com.javdc.tussapp.domain.usecase

import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.repository.CardRepository
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow

interface GetCardStatusUseCase {
    suspend operator fun invoke(cardNumber: Long): Flow<AsyncResult<Card>>
}

class GetCardStatusUseCaseImpl(private val repository: CardRepository) : GetCardStatusUseCase {
    override suspend operator fun invoke(cardNumber: Long): Flow<AsyncResult<Card>> =
        repository.getCardStatus(cardNumber)
}
