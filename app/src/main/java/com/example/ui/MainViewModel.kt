package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())
    private val themePrefs = ThemePreferences(application)

    // --- Bottom Navigation Navigation State ---
    // Standard screen routes: "home", "add_edit_note", "profil"
    // (Instead of complex compose navigation arguments, we can also maintain an editing state ID 
    // to switch cleanly and keep it highly robust)

    // --- Search & Filters ---
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow<Category?>(null)

    // --- Categories Flow ---
    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Notes Flow ---
    val allNotes: StateFlow<List<Note>> = repository.allNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Combined filtered notes
    val filteredNotes: StateFlow<List<Note>> = combine(
        repository.allNotes,
        searchQuery,
        selectedCategoryFilter
    ) { notes, query, categoryFilter ->
        var temp = notes
        if (categoryFilter != null) {
            temp = temp.filter { it.categoryId == categoryFilter.id }
        }
        if (query.isNotBlank()) {
            temp = temp.filter {
                it.title.contains(query, ignoreCase = true) || 
                it.content.contains(query, ignoreCase = true) ||
                it.mood.contains(query, ignoreCase = true)
            }
        }
        temp
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // --- Editing Note State ---
    private val _editingNote = MutableStateFlow<Note?>(null)
    val editingNote: StateFlow<Note?> = _editingNote.asStateFlow()

    // --- Dark Mode State ---
    private val _isDarkMode = MutableStateFlow(themePrefs.isDarkModeEnabled(false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isSystemTheme = MutableStateFlow(themePrefs.isUsingSystemTheme())
    val isSystemTheme: StateFlow<Boolean> = _isSystemTheme.asStateFlow()

    init {
        viewModelScope.launch {
            // First prepopulate defaults
            repository.prepopulateCategories()
        }
    }

    // Update system dark mode baseline
    fun updateSystemThemeBaseline(systemDark: Boolean) {
        if (themePrefs.isUsingSystemTheme()) {
            _isDarkMode.value = systemDark
        }
    }

    // Toggle custom Dark Mode preference
    fun setDarkMode(enabled: Boolean) {
        themePrefs.setDarkModeEnabled(enabled)
        _isDarkMode.value = enabled
        _isSystemTheme.value = false
    }

    // Toggle between system theme or custom
    fun setUseSystemTheme(useSystem: Boolean, systemDark: Boolean) {
        themePrefs.setUseSystemTheme(useSystem)
        _isSystemTheme.value = useSystem
        if (useSystem) {
            _isDarkMode.value = systemDark
        }
    }

    // --- CRUD Notes ---
    fun saveNote(title: String, content: String, categoryId: Int, mood: String, productivityScore: Int) {
        viewModelScope.launch {
            val noteId = _editingNote.value?.id ?: 0
            val note = Note(
                id = noteId,
                title = title,
                content = content,
                categoryId = categoryId,
                mood = mood,
                productivityScore = productivityScore,
                createdAt = if (noteId == 0) System.currentTimeMillis() else _editingNote.value?.createdAt ?: System.currentTimeMillis()
            )
            repository.insertNote(note)
            clearEditingNote()
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun startEditingNote(note: Note) {
        _editingNote.value = note
    }

    fun clearEditingNote() {
        _editingNote.value = null
    }

    // --- CRUD Kategori Baru ---
    fun addCategory(name: String, icon: String, colorHex: String) {
        viewModelScope.launch {
            val cat = Category(name = name, icon = icon, colorHex = colorHex)
            repository.insertCategory(cat)
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
            // If the filter was set to this category, reset it
            if (selectedCategoryFilter.value?.id == category.id) {
                selectedCategoryFilter.value = null
            }
        }
    }
}
