package com.javdc.tussapp.data.remote.datasource

import com.javdc.tussapp.data.remote.api.NoticeService
import com.javdc.tussapp.data.remote.mapper.toDomain
import com.javdc.tussapp.data.remote.util.RemoteErrorManager
import com.javdc.tussapp.domain.model.Notice
import com.javdc.tussapp.domain.util.AsyncResult
import kotlinx.coroutines.flow.Flow

interface NoticeRemoteDataSource {
    fun getNotices(): Flow<AsyncResult<List<Notice>>>
}

class NoticeRemoteDataSourceImpl(
    private val noticeService: NoticeService,
    private val remoteErrorManager: RemoteErrorManager,
) : NoticeRemoteDataSource {

    override fun getNotices(): Flow<AsyncResult<List<Notice>>> =
        remoteErrorManager.wrap {
            noticeService
                .getNotices()
                .toDomain()
        }
}
