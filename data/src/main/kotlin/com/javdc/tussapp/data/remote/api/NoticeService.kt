package com.javdc.tussapp.data.remote.api

import com.javdc.tussapp.data.remote.model.NoticesResponseDTO
import retrofit2.http.GET

interface NoticeService {

    @GET("/appTussam-ws/ws/avisos/getAll")
    suspend fun getNotices(): NoticesResponseDTO
}
