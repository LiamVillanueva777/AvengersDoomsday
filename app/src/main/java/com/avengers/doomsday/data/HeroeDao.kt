package com.avengers.doomsday.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HeroeDao {

    @Query("SELECT * FROM heroes_doomsday ORDER BY id DESC")
    fun obtenerTodosLosHeroes(): Flow<List<HeroeEntity>>

    @Query("SELECT * FROM heroes_doomsday WHERE id = :id")
    suspend fun obtenerHeroePorId(id: Int): HeroeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarHeroe(heroe: HeroeEntity)

    @Update
    suspend fun actualizarHeroe(heroe: HeroeEntity)

    @Delete
    suspend fun eliminarHeroe(heroe: HeroeEntity)
}