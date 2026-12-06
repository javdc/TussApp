package com.javdc.tussapp.domain.model

data class Stop(
    val code: Int,
    val description: String?,
    val lines: List<StopLine>,
)

data class StopLine(
    val id: Int,
    val label: String?,
    val color: String?,
)
