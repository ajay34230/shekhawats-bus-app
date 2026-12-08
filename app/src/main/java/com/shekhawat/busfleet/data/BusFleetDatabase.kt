package com.shekhawat.busfleet.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LocalEntryEntity::class], version = 1, exportSchema = true)
abstract class BusFleetDatabase : RoomDatabase() {
    abstract fun entryDao(): LocalEntryDao

    companion object {
        @Volatile private var instance: BusFleetDatabase? = null

        fun get(context: Context): BusFleetDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                BusFleetDatabase::class.java,
                "busfleet_local.db",
            ).build().also { instance = it }
        }
    }
}
