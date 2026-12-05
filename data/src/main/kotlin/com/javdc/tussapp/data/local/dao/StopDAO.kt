package com.javdc.tussapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.javdc.tussapp.data.local.model.LineDBO
import com.javdc.tussapp.data.local.model.StopDBO
import com.javdc.tussapp.data.local.model.StopLineCrossReferenceDBO
import com.javdc.tussapp.data.local.model.StopWithLinesDBO
import kotlinx.coroutines.flow.Flow

@Dao
interface StopDAO {

    @Transaction
    @Query("SELECT * FROM stop")
    fun getStopsWithLines(): Flow<List<StopWithLinesDBO>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStops(stops: List<StopDBO>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLines(lines: List<LineDBO>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStopLineCrossReferences(stopLineCrossReferences: List<StopLineCrossReferenceDBO>)

    @Query("DELETE FROM stop")
    suspend fun deleteAllStops()

    @Query("DELETE FROM line")
    suspend fun deleteAllLines()

    @Query("DELETE FROM stop_line_cross_ref")
    suspend fun deleteAllStopLineCrossReferences()

    @Transaction
    suspend fun deleteAllAndInsertStopsWithLines(stops: List<StopDBO>, lines: List<LineDBO>, stopLineCrossReferences: List<StopLineCrossReferenceDBO>) {
        deleteAllStops()
        deleteAllLines()
        deleteAllStopLineCrossReferences()
        insertStops(stops)
        insertLines(lines)
        insertStopLineCrossReferences(stopLineCrossReferences)
    }
}
