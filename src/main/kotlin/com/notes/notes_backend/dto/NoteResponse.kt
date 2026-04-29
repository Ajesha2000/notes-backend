package com.notes.notes_backend.dto

import com.notes.notes_backend.entity.Note
import java.time.Instant

data class NoteResponse(
        val id: Long,
        val title: String,
        val content: String?,
        val preview: String, 
        val tags: List<String>, 
        val createdAt: Instant,
        val updatedAt: Instant
) {
    companion object {
        fun fromEntity(note: Note): NoteResponse {
            val preview = note.content?.take(50)?.replace("\n", " ").orEmpty()

            return NoteResponse(
                    id = note.id,
                    title = note.title,
                    content = note.content,
                    preview = preview,
                    tags = note.tags.map { it.name }.sorted(),
                    createdAt = note.createdAt,
                    updatedAt = note.updatedAt
            )
        }
    }
}
