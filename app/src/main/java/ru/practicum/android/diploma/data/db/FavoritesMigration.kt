package ru.practicum.android.diploma.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val FAVORITES_MIGRATION_2_3 = object : Migration(startVersion = 2, endVersion = 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE favorite_vacancies ADD COLUMN addedAt INTEGER NOT NULL DEFAULT 0")
    }
}
