package com.example.notesproject


import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Transaction
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotesWithDetails(): Flow<List<NoteFullDetails>>

    @Insert
    suspend fun insertNote(note: Note): Long

    @Delete
    suspend fun deleteNote(note: Note)

    @Insert
    suspend fun insertComment(comment: Comment)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: Tag): Long

    @Query("SELECT * FROM tags WHERE name = :name LIMIT 1")
    suspend fun getTagByName(name: String): Tag?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteTagCrossRef(crossRef: NoteTagCrossRef)


    @Transaction
    suspend fun createNoteWithTags(content: String, tagNames: List<String>) {
        val noteId = insertNote(Note(content = content)).toInt()

        tagNames.map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .forEach { tagName ->
                val existingTag = getTagByName(tagName)
                val tagId = existingTag?.id ?: insertTag(Tag(name = tagName)).toInt()

                insertNoteTagCrossRef(NoteTagCrossRef(noteId = noteId, tagId = tagId))
            }
    }
}
