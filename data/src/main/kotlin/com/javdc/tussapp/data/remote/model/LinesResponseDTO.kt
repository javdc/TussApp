package com.javdc.tussapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class LinesResponseDTO(
    @SerializedName("generadoPara") val date: String,
    @SerializedName("lineasDisponibles") val availableLines: List<LineDTO>?,
)

data class LineDTO(
    @SerializedName("linea") val id: Int,
    @SerializedName("labelLinea") val label: String?,
    @SerializedName("sublinea") val subline: Int?,
    @SerializedName("descripcion") val description: TextWithFormatDTO?,
    @SerializedName("color") val color: String?,
    @SerializedName("destinos") val destinations: List<DestinationDTO>?,
)

data class DestinationDTO(
    @SerializedName("sentido") val direction: Int,
    @SerializedName("destino") val destination: TextWithFormatDTO?,
    @SerializedName("horaInicio") val startTime: String?,
    @SerializedName("horaFin") val endTime: String?,
)
