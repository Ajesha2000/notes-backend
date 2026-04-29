package com.notes.notes_backend.service

import com.notes.notes_backend.dto.TagResponse
import com.notes.notes_backend.entity.Tag
import com.notes.notes_backend.repository.TagRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class TagService(private val tagRepository: TagRepository) {

    fun getOrCreateTags(tagNames: Set<String>): MutableSet<Tag> {
        if (tagNames.isEmpty()) return mutableSetOf()

        val existingTags = tagRepository.findByNameIn(tagNames)
        val existingNames = existingTags.map { it.name }.toSet()

        val newTagNames = tagNames.filter { it !in existingNames }

        val newTags = newTagNames.map { Tag(name = it) }
        tagRepository.saveAll(newTags)

        return (existingTags + newTags).toMutableSet()
    }

    fun getAllTagsWithCount(): List<TagResponse> {
        val tags = tagRepository.findAll()

        return tags
                .map { tag ->
                    val activeNotesCount = tag.notes.count { !it.isDeleted }
                    TagResponse(name = tag.name, count = activeNotesCount.toLong())
                }
                .filter { it.count > 0 }
                .sortedByDescending { it.count }
    }
}
