package com.javdc.tussapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.javdc.tussapp.data.local.model.CardDBO
import com.javdc.tussapp.data.local.model.CardUpdateFromRemoteDBO
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDAO {

    @Query("SELECT * FROM card")
    fun getCards(): Flow<List<CardDBO>>

    @Query("SELECT card_number FROM card")
    suspend fun getCardNumbers(): List<Long>

    @Upsert
    suspend fun addCard(card: CardDBO)

    @Upsert
    suspend fun addCards(cards: List<CardDBO>)

    @Upsert(entity = CardDBO::class)
    suspend fun upsertCardFromRemote(card: CardUpdateFromRemoteDBO)

    @Upsert(entity = CardDBO::class)
    suspend fun upsertCardsFromRemote(cards: List<CardUpdateFromRemoteDBO>)

    @Query("DELETE FROM card where card_number = :cardNumber")
    suspend fun removeCard(cardNumber: Long)
}
