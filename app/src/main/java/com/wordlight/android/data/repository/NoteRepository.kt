package com.wordlight.android.data.repository

import com.wordlight.android.data.NoteDao
import com.wordlight.android.data.model.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepository @Inject constructor(
    private val noteDao: NoteDao
) {
    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    fun getLatestNote(): Flow<Note?> = noteDao.getLatestNote()

    suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)

    suspend fun saveNote(content: String, existingNoteId: Long? = null): Long {
        return if (existingNoteId != null) {
            val existingNote = noteDao.getNoteById(existingNoteId)
            if (existingNote != null) {
                noteDao.updateNote(existingNote.copy(
                    content = content,
                    updatedAt = System.currentTimeMillis()
                ))
                existingNoteId
            } else {
                noteDao.insertNote(Note(content = content))
            }
        } else {
            noteDao.insertNote(Note(content = content))
        }
    }

    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)

    suspend fun deleteAllNotes() = noteDao.deleteAllNotes()
}
