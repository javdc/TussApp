package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StopDTO(
    @SerialName("codigo") val code: Int,
    @SerialName("descripcion") val description: TextWithFormatDTO? = null,
    @SerialName("posicion") val position: PositionDTO? = null,
    @SerialName("lineasCoincidentes") val lines: List<StopLineDTO>? = null,
)

@Serializable
data class StopLineDTO(
    @SerialName("linea") val id: Int,
    @SerialName("labelLinea") val label: String? = null,
    @SerialName("color") val color: String? = null,
)
