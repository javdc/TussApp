package com.javdc.tussapp.presentation.model

data class StopEstimatesInfoVO(
    val description: String?,
    val latLng: Pair<Double, Double>?,
    val estimates: List<StopEstimateVO>,
)
