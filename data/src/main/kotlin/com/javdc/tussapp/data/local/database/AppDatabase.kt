package com.javdc.tussapp.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.javdc.tussapp.data.local.dao.CardDAO
import com.javdc.tussapp.data.local.dao.DateVersionDAO
import com.javdc.tussapp.data.local.dao.FavoriteStopDAO
import com.javdc.tussapp.data.local.dao.StopDAO
import com.javdc.tussapp.data.local.model.CardDBO
import com.javdc.tussapp.data.local.model.DateVersionDBO
import com.javdc.tussapp.data.local.model.FavoriteStopDBO
import com.javdc.tussapp.data.local.model.LineDBO
import com.javdc.tussapp.data.local.model.StopDBO
import com.javdc.tussapp.data.local.model.StopLineCrossReferenceDBO

@Database(
    entities = [FavoriteStopDBO::class, CardDBO::class, DateVersionDBO::class, StopDBO::class, LineDBO::class, StopLineCrossReferenceDBO::class],
    version = 1,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardStatusDAO(): CardDAO
    abstract fun dateVersionDAO(): DateVersionDAO
    abstract fun favoriteStopDAO(): FavoriteStopDAO
    abstract fun stopDAO(): StopDAO
}
