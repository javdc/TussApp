package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LineStopDTO(
    @SerialName("codigo") val code: Int,
    @SerialName("descripcion") val description: TextWithFormatDTO? = null,
    @SerialName("posicion") val position: PositionDTO? = null,
    @SerialName("distancia") val distance: Int? = null,
    @SerialName("horaInicio") val startTime: String? = null,
    @SerialName("horaFin") val endTime: String? = null,
)
