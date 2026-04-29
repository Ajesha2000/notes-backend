// src/main/kotlin/com/notes/notes_backend/controller/TagController.kt
package com.notes.notes_backend.controller

import com.notes.notes_backend.dto.TagResponse
import com.notes.notes_backend.service.TagService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/tags")
class TagController(
    private val tagService: TagService
) {
    @GetMapping
    fun getAllTags(): List<TagResponse> {
        return tagService.getAllTagsWithCount()
    }
}