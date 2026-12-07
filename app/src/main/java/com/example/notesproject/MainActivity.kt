package com.example.notesproject

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesproject.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: NotesViewModel by viewModels {
        val db = AppDatabase.getDatabase(this)
        NotesViewModelFactory(db.noteDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = NotesAdapter(
            onAddComment = { noteId, text -> viewModel.addComment(noteId, text) },
            onDeleteNote = { note -> viewModel.deleteNote(note) }
        )

        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapter


        binding.btnSaveNote.setOnClickListener {
            val content = binding.etNoteContent.text.toString()
            val tags = binding.etNoteTags.text.toString()
            viewModel.addNote(content, tags)
            binding.etNoteContent.text.clear()
            binding.etNoteTags.text.clear()
        }


        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notes.collect { notesList ->
                    adapter.submitList(notesList)
                }
            }
        }
    }
}
