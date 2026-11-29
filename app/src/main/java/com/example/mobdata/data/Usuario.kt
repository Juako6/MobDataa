package com.example.mobdata.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Cuenta local de acceso.
@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["alias"], unique = true)]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val alias: String,
    val passwordHash: String,
    val fechaCreacion: Long = System.currentTimeMillis()
)
