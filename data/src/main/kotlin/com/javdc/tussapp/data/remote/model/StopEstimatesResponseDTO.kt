package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StopEstimatesResponseDTO(
    @SerialName("codigo") val code: Int,
    @SerialName("descripcion") val description: TextWithFormatDTO? = null,
    @SerialName("posicion") val position: PositionDTO? = null,
    @SerialName("lineasCoincidentes") val matchingLines: List<LineWithEstimatesDTO>? = null,
)

@Serializable
data class LineWithEstimatesDTO(
    @SerialName("lineaId") val id: Int,
    @SerialName("labelLinea") val label: String? = null,
    @SerialName("color") val color: String? = null,
    @SerialName("estimaciones") val estimates: List<EstimateDTO>? = null,
)

@Serializable
data class EstimateDTO(
    @SerialName("vehiculo") val vehicle: Int,
    @SerialName("destino") val destination: TextWithFormatDTO? = null,
    @SerialName("distancia") val distance: Int? = null,
    @SerialName("segundos") val seconds: Int? = null,
    @SerialName("atributos") val attributes: List<String> = emptyList(),
)
