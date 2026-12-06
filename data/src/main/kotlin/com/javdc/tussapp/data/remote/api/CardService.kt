package com.javdc.tussapp.data.remote.api

import com.javdc.tussapp.data.remote.model.CardDTO
import retrofit2.http.GET
import retrofit2.http.Path

interface CardService {

    @GET("/INFOTUS/api/v2/estadoTarjeta/{cardNumber}")
    suspend fun getCardStatus(@Path("cardNumber") cardNumber: Long): CardDTO
}
