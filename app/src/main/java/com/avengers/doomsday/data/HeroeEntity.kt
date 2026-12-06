package com.avengers.doomsday.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "heroes_doomsday")
data class HeroeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombreHeroe: String,
    val identidadReal: String,
    val universo: String,
    val habilidadPrincipal: String,
    val nivelPoder: Int,
    val estado: String,
    val imagenPath: String = ""
)