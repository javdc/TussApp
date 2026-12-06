package com.javdc.tussapp.domain.model

data class StopEstimatesResponse(
    val code: Int,
    val description: String?,
    val latLng: Pair<Double, Double>?,
    val matchingLines: List<LineWithEstimates>,
)

data class LineWithEstimates(
    val id: Int,
    val label: String?,
    val color: String?,
    val estimates: List<Estimate>,
)

data class Estimate(
    val vehicle: Int,
    val destination: String?,
    val distance: Int?,
    val seconds: Int?,
    val isLast: Boolean,
)
