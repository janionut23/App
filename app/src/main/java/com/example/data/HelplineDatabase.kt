package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [HelplineEntity::class], version = 3, exportSchema = false)
abstract class HelplineDatabase : RoomDatabase() {
    abstract fun helplineDao(): HelplineDao

    companion object {
        @Volatile
        private var instance: HelplineDatabase? = null

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE helplines ADD COLUMN contactSteps TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): HelplineDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HelplineDatabase::class.java,
                    "beaconline_helplines.db"
                )
                    .addMigrations(MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
