package com.javdc.tussapp.domain.repository

import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow

interface CardRepository {
    suspend fun getCardStatus(cardNumber: Long): Flow<AsyncResult<Card>>
    suspend fun getCardsFromLocal(): Flow<List<Card>>
    suspend fun saveCardInLocal(card: Card)
    suspend fun saveCardsInLocal(cards: List<Card>)
    suspend fun updateCardFromRemoteInLocal(card: Card)
    suspend fun updateCardsFromRemoteInLocal(cards: List<Card>)
    suspend fun removeCardFromLocal(cardNumber: Long)
    suspend fun syncCardsInLocal(): AsyncResult<Unit>
}
