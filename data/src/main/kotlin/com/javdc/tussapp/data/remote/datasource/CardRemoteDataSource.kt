package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.data.remote.api.CardService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.domain.model.Card

interface CardRemoteDataSource {
    suspend fun getCardStatus(cardNumber: Long): Card
}

class CardRemoteDataSourceImpl(
    private val cardService: CardService,
) : CardRemoteDataSource {

    override suspend fun getCardStatus(cardNumber: Long): Card =
        cardService
            .getCardStatus(cardNumber)
            .toDomain(cardNumber)
}
