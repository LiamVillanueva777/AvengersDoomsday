package com.avengers.doomsday.data

import kotlinx.coroutines.flow.Flow

class HeroeRepository(private val heroeDao: HeroeDao) {

    val todosLosHeroes: Flow<List<HeroeEntity>> = heroeDao.obtenerTodosLosHeroes()

    suspend fun obtenerPorId(id: Int): HeroeEntity? {
        return heroeDao.obtenerHeroePorId(id)
    }

    suspend fun insertar(heroe: HeroeEntity) {
        heroeDao.insertarHeroe(heroe)
    }

    suspend fun actualizar(heroe: HeroeEntity) {
        heroeDao.actualizarHeroe(heroe)
    }

    suspend fun eliminar(heroe: HeroeEntity) {
        heroeDao.eliminarHeroe(heroe)
    }
}