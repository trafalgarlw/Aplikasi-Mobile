package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class AppRepository(private val appDao: AppDao) {

    val allCategories: Flow<List<Category>> = appDao.getAllCategories()
    val allNotes: Flow<List<Note>> = appDao.getAllNotes()

    fun getNotesByCategory(categoryId: Int): Flow<List<Note>> {
        return appDao.getNotesByCategory(categoryId)
    }

    suspend fun getNoteById(noteId: Int): Note? {
        return appDao.getNoteById(noteId)
    }

    suspend fun insertNote(note: Note): Long {
        return appDao.insertNote(note)
    }

    suspend fun updateNote(note: Note) {
        appDao.updateNote(note)
    }

    suspend fun deleteNote(note: Note) {
        appDao.deleteNote(note)
    }

    suspend fun insertCategory(category: Category): Long {
        return appDao.insertCategory(category)
    }

    suspend fun deleteCategory(category: Category) {
        appDao.deleteCategory(category)
    }

    // Prepopulate some default categories for mental health, work, reflections, ideas, etc.
    suspend fun prepopulateCategories() {
        val categories = appDao.getAllCategories().first()
        if (categories.isEmpty()) {
            val defaultCategories = listOf(
                Category(name = "Kesehatan Mental", icon = "favorite", colorHex = "#EC407A"), // Pinkish
                Category(name = "Refleksi Harian", icon = "mood", colorHex = "#FFB300"),     // Amber
                Category(name = "Pekerjaan", icon = "work", colorHex = "#1E88E5"),           // Blue
                Category(name = "Ide Kreatif", icon = "lightbulb", colorHex = "#8E24AA"),     // Purple
                Category(name = "Umum", icon = "notes", colorHex = "#4CAF50")                // Green
            )
            appDao.insertCategories(defaultCategories)
        }
    }
}
