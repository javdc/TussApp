package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LinesResponseDTO(
    @SerialName("generadoPara") val date: String,
    @SerialName("lineasDisponibles") val availableLines: List<LineDTO>? = null,
)

@Serializable
data class LineDTO(
    @SerialName("linea") val id: Int,
    @SerialName("labelLinea") val label: String? = null,
    @SerialName("sublinea") val subline: Int? = null,
    @SerialName("descripcion") val description: TextWithFormatDTO? = null,
    @SerialName("color") val color: String? = null,
    @SerialName("destinos") val destinations: List<DestinationDTO>? = null,
)

@Serializable
data class DestinationDTO(
    @SerialName("sentido") val direction: Int,
    @SerialName("destino") val destination: TextWithFormatDTO? = null,
    @SerialName("horaInicio") val startTime: String? = null,
    @SerialName("horaFin") val endTime: String? = null,
)
