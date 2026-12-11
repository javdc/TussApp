package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PositionDTO(
    @SerialName("latitudE6") val lat: Long? = null,
    @SerialName("longitudE6") val long: Long? = null,
)
