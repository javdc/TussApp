package com.javdc.tussapp.data.local.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BackupDataDTO(
    @SerialName("favorite_stops") val favoriteStops: List<Int>? = null,
    @SerialName("saved_cards") val savedCards: List<SavedCardDTO>? = null,
)

@Serializable
data class SavedCardDTO(
    @SerialName("card_number") val cardNumber: Long,
    @SerialName("custom_name") val customName: String? = null,
)
