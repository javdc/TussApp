package com.javdc.tussapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class StopEstimatesResponseDTO(
    @SerializedName("codigo") val code: Int,
    @SerializedName("descripcion") val description: TextWithFormatDTO?,
    @SerializedName("posicion") val position: PositionDTO?,
    @SerializedName("lineasCoincidentes") val matchingLines: List<LineWithEstimatesDTO>?,
)

data class LineWithEstimatesDTO(
    @SerializedName("lineaId") val id: Int,
    @SerializedName("labelLinea") val label: String?,
    @SerializedName("color") val color: String?,
    @SerializedName("estimaciones") val estimates: List<EstimateDTO>?,
)

data class EstimateDTO(
    @SerializedName("vehiculo") val vehicle: Int,
    @SerializedName("destino") val destination: TextWithFormatDTO?,
    @SerializedName("distancia") val distance: Int?,
    @SerializedName("segundos") val seconds: Int?,
    @SerializedName("atributos") val attributes: List<String>,
)
