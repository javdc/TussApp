package com.javdc.tussapp.presentation.model

import androidx.annotation.ColorInt

data class StopEstimateVO(
    val vehicle: Int,
    val lineLabel: String?,
    @ColorInt val lineColor: Int,
    val destination: String?,
    val seconds: Int?,
)
