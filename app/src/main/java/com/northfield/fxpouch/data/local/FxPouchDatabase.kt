package com.northfield.fxpouch.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TripEntity::class,
        CurrencyEnvelopeEntity::class,
        FxExpenseEntity::class,
        AtmExchangeEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FxPouchDatabase : RoomDatabase() {
    abstract fun fxDao(): FxDao

    companion object {
        @Volatile
        private var instance: FxPouchDatabase? = null

        fun getInstance(context: Context): FxPouchDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FxPouchDatabase::class.java,
                    "fxpouch.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
