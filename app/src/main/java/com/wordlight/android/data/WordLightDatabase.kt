package com.wordlight.android.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.wordlight.android.data.model.Note

@Database(
    entities = [Note::class],
    version = 1,
    exportSchema = false
)
abstract class WordLightDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
