package com.avengers.doomsday.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [HeroeEntity::class],
    version = 2,
    exportSchema = false
)
abstract class DoomsdayDatabase : RoomDatabase() {

    abstract fun heroeDao(): HeroeDao

    companion object {
        @Volatile
        private var INSTANCE: DoomsdayDatabase? = null

        fun getDatabase(context: Context): DoomsdayDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DoomsdayDatabase::class.java,
                    "avengers_doomsday_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}