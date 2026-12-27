package com.northfield.fxpouch.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.util.concurrent.ConcurrentHashMap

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
        private val instances = ConcurrentHashMap<String, FxPouchDatabase>()

        fun getInstance(context: Context): FxPouchDatabase {
            val appContext = context.applicationContext
            val key = appContext.filesDir.absolutePath
            return instances.getOrPut(key) {
                Room.databaseBuilder(
                    appContext,
                    FxPouchDatabase::class.java,
                    "fxpouch.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
            }
        }
    }
}
