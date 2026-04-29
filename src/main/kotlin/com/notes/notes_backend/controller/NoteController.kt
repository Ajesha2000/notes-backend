package com.notes.notes_backend.controller

import com.notes.notes_backend.dto.NoteRequest
import com.notes.notes_backend.dto.NoteResponse
import com.notes.notes_backend.service.NoteService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springdoc.core.annotations.ParameterObject

@RestController
@RequestMapping("/api/v1/notes")
class NoteController(
    private val noteService: NoteService
) {
    @GetMapping
    fun getNotes(
        @RequestParam(required = false) tag: String?,
        @ParameterObject
        @PageableDefault(size = 20, sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable
    ): Page<NoteResponse> {
        return noteService.getNotes(tag, pageable)
    }

    @GetMapping("/{id}")
    fun getNoteById(@PathVariable id: Long): NoteResponse {
        return noteService.getNoteById(id)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createNote(@Valid @RequestBody request: NoteRequest): NoteResponse {
        return noteService.createNote(request)
    }

    @PutMapping("/{id}")
    fun updateNote(
        @PathVariable id: Long,
        @Valid @RequestBody request: NoteRequest
    ): NoteResponse {
        return noteService.updateNote(id, request)
    }

    @PutMapping("/{id}/archive")
    fun archiveNote(@PathVariable id: Long) {
        noteService.archiveNote(id)
    }
}