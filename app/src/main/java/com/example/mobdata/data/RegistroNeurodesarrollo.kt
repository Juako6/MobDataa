package com.example.mobdata.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Registro del módulo Neurodesarrollo.
@Entity(tableName = "registros_neurodesarrollo")
data class RegistroNeurodesarrollo(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rutina: String,
    val organizacionTareas: String,
    val tipoEpisodio: String,
    val estrategia: String,
    val resultado: Int,
    val fecha: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val sincronizado: Boolean = false
)
