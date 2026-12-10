package com.javdc.tussapp.data.remote.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CardDTO(
    @SerialName("numeroSerie") val serialNumber: Long,
    @SerialName("codigoTitulo") val passCode: Int,
    @SerialName("nombreTitulo") val passName: String? = null,
    @SerialName("ultimaOperacion") val lastOperation: String? = null,
    @SerialName("inicioValidez") val validFrom: String? = null,
    @SerialName("finValidez") val validTo: String? = null,
    @SerialName("inicioAmpliacion") val extensionFrom: String? = null,
    @SerialName("finAmpliacion") val extensionTo: String? = null,
    @SerialName("saldoMonedero") val moneyBalance: Int? = null,
    @SerialName("saldoViajes") val tripsBalance: Int? = null,
    @SerialName("codigoResultado") val resultCode: Int? = null,
    @SerialName("codigoAlerta") val alertCode: Int? = null,
    @SerialName("caducidad") val expiry: String? = null,
)
