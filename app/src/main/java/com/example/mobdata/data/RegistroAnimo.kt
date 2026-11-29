package com.example.mobdata.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Registro de estado de ánimo.
@Entity(tableName = "registros_animo")
data class RegistroAnimo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val emocion: String,
    val intensidad: Int,
    val nota: String,
    val fecha: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val sincronizado: Boolean = false
)
