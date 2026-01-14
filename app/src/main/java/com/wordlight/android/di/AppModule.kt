package com.wordlight.android.di

import android.content.Context
import androidx.room.Room
import com.wordlight.android.data.NoteDao
import com.wordlight.android.data.WordLightDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WordLightDatabase {
        return Room.databaseBuilder(
            context,
            WordLightDatabase::class.java,
            "wordlight_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideNoteDao(database: WordLightDatabase): NoteDao {
        return database.noteDao()
    }
}
