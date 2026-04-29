package com.notes.notes_backend.repository

import com.notes.notes_backend.entity.Note
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface NoteRepository : JpaRepository<Note, Long> {

    @Query(
            """
        SELECT DISTINCT n FROM Note n
        LEFT JOIN FETCH n.tags
        WHERE n.isDeleted = false
        ORDER BY n.createdAt DESC
    """
    )
    fun findAllActive(pageable: Pageable): Page<Note>

    @Query(
            """
        SELECT DISTINCT n FROM Note n
        JOIN n.tags t
        WHERE n.isDeleted = false AND LOWER(t.name) = LOWER(:tag)
        ORDER BY n.createdAt DESC
    """
    )
    fun findActiveByTag(tag: String, pageable: Pageable): Page<Note>

    @Query(
            """
        SELECT n FROM Note n
        LEFT JOIN FETCH n.tags
        WHERE n.id = :id AND n.isDeleted = false
    """
    )
    fun findActiveById(id: Long): Note?
}
