package com.notes.notes_backend.repository

import com.notes.notes_backend.entity.Tag
import org.springframework.data.jpa.repository.JpaRepository

interface TagRepository : JpaRepository<Tag, Long> {
    fun findByName(name: String): Tag?
    fun findByNameIn(names: Set<String>): List<Tag>
}
