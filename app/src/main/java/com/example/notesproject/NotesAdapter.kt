package com.example.notesproject


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.notesproject.databinding.ItemNoteBinding

class NotesAdapter(
    private val onAddComment: (noteId: Int, text: String) -> Unit,
    private val onDeleteNote: (Note) -> Unit
) : ListAdapter<NoteFullDetails, NotesAdapter.NoteViewHolder>(DiffCallback) {

    class NoteViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            tvContent.text = item.note.content

            // Отображаем теги в строку: #работа #идеи
            if (item.tags.isEmpty()) {
                tvTags.visibility = View.GONE
            } else {
                tvTags.visibility = View.VISIBLE
                tvTags.text = item.tags.joinToString(" ") { "#${it.name}" }
            }

            // Отображаем комментарии списком
            if (item.comments.isEmpty()) {
                tvComments.visibility = View.GONE
            } else {
                tvComments.visibility = View.VISIBLE
                tvComments.text = "Комментарии:\n" + item.comments.joinToString("\n") { "• ${it.text}" }
            }

            btnDelete.setOnClickListener {
                onDeleteNote(item.note)
            }

            btnSendComment.setOnClickListener {
                val commentText = etComment.text.toString()
                if (commentText.isNotBlank()) {
                    onAddComment(item.note.id, commentText)
                    etComment.text.clear()
                }
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<NoteFullDetails>() {
        override fun areItemsTheSame(oldItem: NoteFullDetails, newItem: NoteFullDetails): Boolean =
            oldItem.note.id == newItem.note.id

        override fun areContentsTheSame(oldItem: NoteFullDetails, newItem: NoteFullDetails): Boolean =
            oldItem == newItem
    }
}
