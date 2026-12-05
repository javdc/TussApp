package com.javdc.tussapp.data.remote.api

import com.javdc.tussapp.data.remote.model.LineStopDTO
import com.javdc.tussapp.data.remote.model.LinesResponseDTO
import com.javdc.tussapp.data.remote.model.StopDTO
import com.javdc.tussapp.data.remote.model.StopEstimatesResponseDTO
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StopService {

    @GET("/INFOTUS/api/v2/tiempos/{stopCode}")
    suspend fun getStopEstimates(@Path("stopCode") stopCode: Int): StopEstimatesResponseDTO

    @GET("/INFOTUS/api/v2/nodos/{version}")
    suspend fun getStops(@Path("version") version: Int): List<StopDTO>

    @GET("/INFOTUS/api/v2/lineas")
    suspend fun getLines(@Query("fechaConcreta") date: String): LinesResponseDTO

    @GET("/INFOTUS/api/v2/nodosLinea/{lineId}")
    suspend fun getLineStops(@Path("lineId") lineId: Int, @Query("sentido") direction: Int, @Query("fecha") date: String): List<LineStopDTO>
}
