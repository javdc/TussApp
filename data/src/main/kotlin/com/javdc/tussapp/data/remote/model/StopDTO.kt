package com.javdc.tussapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class StopDTO(
    @SerializedName("codigo") val code: Int,
    @SerializedName("descripcion") val description: TextWithFormatDTO?,
    @SerializedName("posicion") val position: PositionDTO?,
    @SerializedName("lineasCoincidentes") val lines: List<StopLineDTO>?,
)

data class StopLineDTO(
    @SerializedName("linea") val id: Int,
    @SerializedName("labelLinea") val label: String?,
    @SerializedName("color") val color: String?,
)
