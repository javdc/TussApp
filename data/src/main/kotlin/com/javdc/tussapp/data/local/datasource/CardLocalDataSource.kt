package com.javdc.tussapp.data.local.datasource

import com.javdc.tussapp.data.local.dao.CardDAO
import com.javdc.tussapp.data.local.mapper.toDBO
import com.javdc.tussapp.data.local.mapper.toDomain
import com.javdc.tussapp.data.local.mapper.toUpdateFromRemoteDBO
import com.javdc.tussapp.domain.model.Card
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface CardLocalDataSource {
    suspend fun getCards(): Flow<List<Card>>
    suspend fun getCardNumbers(): List<Long>
    suspend fun addCard(card: Card)
    suspend fun addCards(cards: List<Card>)
    suspend fun upsertCardFromRemote(card: Card)
    suspend fun upsertCardsFromRemote(cards: List<Card>)
    suspend fun removeCardStatus(cardNumber: Long)
}

class CardLocalDataSourceImpl(private val cardDAO: CardDAO) : CardLocalDataSource {

    override suspend fun getCards(): Flow<List<Card>> =
        cardDAO.getCards().map { list -> list.map { it.toDomain() } }

    override suspend fun getCardNumbers(): List<Long> =
        cardDAO.getCardNumbers()

    override suspend fun addCard(card: Card) =
        cardDAO.addCard(card.toDBO())

    override suspend fun addCards(cards: List<Card>) =
        cardDAO.addCards(cards.map { it.toDBO() })

    override suspend fun upsertCardFromRemote(card: Card) =
        cardDAO.upsertCardFromRemote(card.toUpdateFromRemoteDBO())

    override suspend fun upsertCardsFromRemote(cards: List<Card>) =
        cardDAO.upsertCardsFromRemote(cards.map { it.toUpdateFromRemoteDBO() })

    override suspend fun removeCardStatus(cardNumber: Long) =
        cardDAO.removeCard(cardNumber)
}
