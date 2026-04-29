// src/main/kotlin/com/notes/notes_backend/service/NoteService.kt
package com.notes.notes_backend.service

import com.notes.notes_backend.dto.NoteRequest
import com.notes.notes_backend.dto.NoteResponse
import com.notes.notes_backend.entity.Note
import com.notes.notes_backend.exception.NoteNotFoundException
import com.notes.notes_backend.repository.NoteRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class NoteService(
    private val noteRepository: NoteRepository,
    private val tagService: TagService
) {
    
    fun getNotes(tag: String?, pageable: Pageable): Page<NoteResponse> {
        val notes = if (tag != null) {
            noteRepository.findActiveByTag(tag, pageable)
        } else {
            noteRepository.findAllActive(pageable)
        }
        return notes.map { NoteResponse.fromEntity(it) }
    }

    fun getNoteById(id: Long): NoteResponse {
        val note = noteRepository.findActiveById(id)
            ?: throw NoteNotFoundException("Заметка с id=$id не найдена")
        return NoteResponse.fromEntity(note)
    }

    fun createNote(request: NoteRequest): NoteResponse {
        val note = Note(
            title = request.title,
            content = request.content
        )

        if (request.tags.isNotEmpty()) {
            val tags = tagService.getOrCreateTags(request.tags)
            tags.forEach { note.addTag(it) }
        }

        val saved = noteRepository.save(note)
        return NoteResponse.fromEntity(saved)
    }

    fun updateNote(id: Long, request: NoteRequest): NoteResponse {
        val note = noteRepository.findActiveById(id)
            ?: throw NoteNotFoundException("Заметка с id=$id не найдена")

        note.title = request.title
        note.content = request.content

        val oldTags = note.tags.toSet()
        oldTags.forEach { note.removeTag(it) }
  
        if (request.tags.isNotEmpty()) {
            val newTags = tagService.getOrCreateTags(request.tags)
            newTags.forEach { note.addTag(it) }
        }

        val saved = noteRepository.save(note)
        return NoteResponse.fromEntity(saved)
    }

    fun archiveNote(id: Long) {
        val note = noteRepository.findActiveById(id)
            ?: throw NoteNotFoundException("Заметка с id=$id не найдена")

        note.isDeleted = true
        noteRepository.save(note)
    }
}