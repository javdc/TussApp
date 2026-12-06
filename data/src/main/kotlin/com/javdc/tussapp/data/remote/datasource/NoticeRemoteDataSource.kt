package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.data.remote.api.NoticeService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.domain.model.Notice

interface NoticeRemoteDataSource {
    suspend fun getNotices(): List<Notice>
}

class NoticeRemoteDataSourceImpl(
    private val noticeService: NoticeService,
) : NoticeRemoteDataSource {

    override suspend fun getNotices(): List<Notice> =
        noticeService
            .getNotices()
            .toDomain()
}
