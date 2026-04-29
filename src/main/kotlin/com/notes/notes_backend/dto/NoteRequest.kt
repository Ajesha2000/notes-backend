package com.notes.notes_backend.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import com.notes.notes_backend.validation.ValidTags

data class NoteRequest(
        @field:NotBlank(message = "Заголовок обязателен")
        @field:Size(max = 100, message = "Заголовок не должен превышать 100 символов")
        val title: String,
        val content: String? = null,
        @field:ValidTags
        val tags: Set<String> = emptySet()
)
