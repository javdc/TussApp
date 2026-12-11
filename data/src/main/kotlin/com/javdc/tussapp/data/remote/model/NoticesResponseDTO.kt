package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NoticesResponseDTO(
    @SerialName("numeroAvisos") val numberOfNotices: Int? = null,
    @SerialName("avisos") val notices: List<NoticeDTO>? = null,
    @SerialName("status") val status: String? = null, // Unused in official app
    @SerialName("error") val error: String? = null, // Unused in official app
)

@Serializable
data class NoticeDTO(
    @SerialName("avisoId") val noticeId: Int,
    @SerialName("titulo") val title: String? = null,
    @SerialName("descripcion") val description: String? = null,
    @SerialName("url") val url: String? = null,
    @SerialName("lineas") val lines: List<NoticeLineDTO>? = null,
    @SerialName("paradas") val stops: List<NoticeStopDTO>? = null,
    @SerialName("fechaInicio") val startDate: Long? = null,
    @SerialName("fechaFin") val endDate: Long? = null, // Unused in official app
    @SerialName("categoria") val category: Int? = null, // Unused in official app
    @SerialName("enviarComoPush") val sendAsPush: Int? = null, // Unused in official app
    @SerialName("emailComoEmail") val emailAsEmail: Int? = null, // Unused in official app
    @SerialName("imagen") val imageBase64: String? = null,
    @SerialName("tipoImagen") val imageType: Int? = null, // 1 small image, else big image
    @SerialName("orden") val order: Int? = null,
    @SerialName("mostrarEnLaHome") val showInHome: Int? = null, // true if != 0
)

@Serializable
data class NoticeLineDTO(
    @SerialName("lineaId") val lineId: Int? = null,
    @SerialName("nombre") val name: String? = null,
    @SerialName("label") val label: String? = null,
    @SerialName("color") val color: String? = null,
)

@Serializable
data class NoticeStopDTO(
    @SerialName("paradaId") val stopId: Int? = null,
    @SerialName("nombre") val name: String? = null,
)
