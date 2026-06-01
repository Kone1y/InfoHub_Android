package com.example.infohub.data.db.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val Migration_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS todos (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL DEFAULT '',
                dueDate INTEGER,
                dueTime INTEGER,
                isCompleted INTEGER NOT NULL DEFAULT 0,
                priority INTEGER NOT NULL DEFAULT 0,
                repeatMode INTEGER NOT NULL DEFAULT 0,
                reminderMinutesBefore INTEGER NOT NULL DEFAULT 0,
                category TEXT NOT NULL DEFAULT 'default',
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
        """)
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                content TEXT NOT NULL DEFAULT '',
                plainText TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                category TEXT NOT NULL DEFAULT 'default',
                isPinned INTEGER NOT NULL DEFAULT 0,
                colorIndex INTEGER NOT NULL DEFAULT 0,
                createdAt INTEGER NOT NULL,
                updatedAt INTEGER NOT NULL
            )
        """)
    }
}
