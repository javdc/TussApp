package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.data.remote.api.CardService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.data.remote.util.RemoteErrorManager
import com.javdc.tussapp.domain.model.Card
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow

interface CardRemoteDataSource {
    fun getCardStatus(cardNumber: Long): Flow<AsyncResult<Card>>
}

class CardRemoteDataSourceImpl(
    private val cardService: CardService,
    private val remoteErrorManager: RemoteErrorManager,
) : CardRemoteDataSource {

    override fun getCardStatus(cardNumber: Long): Flow<AsyncResult<Card>> =
        remoteErrorManager.wrap {
            cardService
                .getCardStatus(cardNumber)
                .toDomain(cardNumber)
        }
}
