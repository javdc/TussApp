package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DateVersionDTO(
    @SerialName("fecha") val date: String? = null,
    @SerialName("version") val version: Int? = null,
)
