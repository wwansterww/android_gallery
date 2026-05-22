package com.example.afinal.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [FavoriteEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS favorites (mediaId TEXT NOT NULL PRIMARY KEY)"
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Пересоздаём таблицу favorites на случай если старая была другой
        database.execSQL("DROP TABLE IF EXISTS favorites")
        database.execSQL(
            "CREATE TABLE IF NOT EXISTS favorites (mediaId TEXT NOT NULL PRIMARY KEY)"
        )
    }
}