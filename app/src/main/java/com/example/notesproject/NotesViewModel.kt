package com.example.notesproject


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val dao: NoteDao) : ViewModel() {

    val notes = dao.getAllNotesWithDetails()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addNote(content: String, tagsInput: String) {
        if (content.isBlank()) return
        val tagList = tagsInput.split(",", " ").filter { it.isNotBlank() }
        viewModelScope.launch {
            dao.createNoteWithTags(content, tagList)
        }
    }

    fun addComment(noteId: Int, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            dao.insertComment(Comment(noteId = noteId, text = text))
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            dao.deleteNote(note)
        }
    }
}

class NotesViewModelFactory(private val dao: NoteDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NotesViewModel(dao) as T
    }
}
