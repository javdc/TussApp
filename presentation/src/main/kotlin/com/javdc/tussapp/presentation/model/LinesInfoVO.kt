package com.javdc.tussapp.presentation.model

import java.time.LocalDateTime

data class LinesInfoVO(
    val date: LocalDateTime?,
    val availableLines: List<LineVO>,
)
