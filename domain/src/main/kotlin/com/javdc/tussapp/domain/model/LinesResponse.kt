package com.javdc.tussapp.domain.model

import java.time.LocalDateTime

data class LinesResponse(
    val date: LocalDateTime?,
    val availableLines: List<Line>,
)

data class Line(
    val id: Int,
    val label: String?,
    val subline: Int?,
    val description: String?,
    val color: String?,
    val destinations: List<Destination>,
)

data class Destination(
    val direction: Int,
    val destinationName: String?,
    val startTime: String?,
    val endTime: String?,
)
