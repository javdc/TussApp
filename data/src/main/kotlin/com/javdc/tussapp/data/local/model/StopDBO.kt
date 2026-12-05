package com.javdc.tussapp.data.local.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "stop")
data class StopDBO(
    @PrimaryKey @ColumnInfo(name = "stop_code") val code: Int,
    @ColumnInfo(name = "description") val description: String?,
)

@Entity(tableName = "line")
data class LineDBO(
    @PrimaryKey @ColumnInfo(name = "line_id") val id: Int,
    @ColumnInfo(name = "label") val label: String?,
    @ColumnInfo(name = "color") val color: String?,
)

@Entity(tableName = "stop_line_cross_ref", primaryKeys = ["stop_code", "line_id"])
data class StopLineCrossReferenceDBO(
    @ColumnInfo(name = "stop_code") val stopCode: Int,
    @ColumnInfo(name = "line_id", index = true) val lineId: Int,
)

data class StopWithLinesDBO(
    @Embedded val stop: StopDBO,
    @Relation(
        parentColumn = "stop_code",
        entityColumn = "line_id",
        associateBy = Junction(StopLineCrossReferenceDBO::class),
    )
    val lines: List<LineDBO>,
)

@Entity(tableName = "favorite_stop")
data class FavoriteStopDBO(
    @PrimaryKey @ColumnInfo(name = "stop_code") val code: Int,
)
