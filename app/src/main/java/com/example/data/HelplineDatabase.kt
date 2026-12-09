package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [HelplineEntity::class], version = 2, exportSchema = false)
abstract class HelplineDatabase : RoomDatabase() {
    abstract fun helplineDao(): HelplineDao

    companion object {
        @Volatile
        private var instance: HelplineDatabase? = null

        fun getInstance(context: Context): HelplineDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HelplineDatabase::class.java,
                    "beaconline_helplines.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
