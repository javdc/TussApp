package com.javdc.tussapp.data.remote.model

import com.google.gson.annotations.SerializedName

data class GenericErrorDTO(
    @SerializedName("estado") val status: String,
    @SerializedName("mensaje") val message: String,
    @SerializedName("detalles") val details: List<String>?,
)
