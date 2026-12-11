package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TextWithFormatDTO(
    @SerialName("texto") val text: String? = null,
    @SerialName("formato") val format: List<String>? = null,
    @SerialName("iconos") val icons: List<String>? = null,
)
