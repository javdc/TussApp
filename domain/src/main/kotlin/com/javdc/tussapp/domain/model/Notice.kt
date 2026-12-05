package com.javdc.tussapp.domain.model

import java.time.LocalDateTime

data class Notice(
    val noticeId: Int,
    val title: String?,
    val description: String?,
    val url: String?,
    val lines: List<NoticeLine>,
    val stops: List<NoticeStop>,
    val startDate: LocalDateTime?,
    val endDate: LocalDateTime?,
    val imageBase64: String?,
    val bigImage: Boolean,
    val showInHome: Boolean,
)

data class NoticeLine(
    val lineId: Int?,
    val name: String?,
    val label: String?,
    val color: String?,
)

data class NoticeStop(
    val stopId: Int?,
    val name: String?,
)
