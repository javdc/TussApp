package com.javdc.tussapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class LineStopDTO(
    @SerializedName("codigo") val code: Int,
    @SerializedName("descripcion") val description: TextWithFormatDTO?,
    @SerializedName("posicion") val position: PositionDTO?,
    @SerializedName("distancia") val distance: Int?,
    @SerializedName("horaInicio") val startTime: String?,
    @SerializedName("horaFin") val endTime: String?,
)
