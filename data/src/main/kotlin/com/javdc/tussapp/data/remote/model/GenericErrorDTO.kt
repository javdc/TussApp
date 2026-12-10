package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GenericErrorDTO(
    @SerialName("estado") val status: String,
    @SerialName("mensaje") val message: String,
    @SerialName("detalles") val details: List<String>? = null,
)
