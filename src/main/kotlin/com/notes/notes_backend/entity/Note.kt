package com.notes.notes_backend.entity

import jakarta.persistence.*
import java.time.Instant
import java.util.Objects

@Entity
@Table(name = "notes")
class Note(
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long = 0,
        @Column(nullable = false, length = 100) var title: String,
        @Column(columnDefinition = "TEXT") var content: String? = null,

        @ManyToMany(cascade = [CascadeType.PERSIST, CascadeType.MERGE], fetch = FetchType.LAZY)
        @JoinTable(
                name = "note_tags",
                joinColumns = [JoinColumn(name = "note_id")],
                inverseJoinColumns = [JoinColumn(name = "tag_id")]
        )
        var tags: MutableSet<Tag> = mutableSetOf(),
        @Column(name = "is_deleted", nullable = false) var isDeleted: Boolean = false,
        @Column(name = "created_at", nullable = false, updatable = false)
        val createdAt: Instant = Instant.now(),
        @Column(name = "updated_at", nullable = false) var updatedAt: Instant = Instant.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = Instant.now()
    }

    fun addTag(tag: Tag) {
        tags.add(tag)
        tag.notes.add(this)
    }

    fun removeTag(tag: Tag) {
        tags.remove(tag)
        tag.notes.remove(this)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Note) return false
        return id == other.id && id != 0L
    }

    override fun hashCode(): Int = Objects.hash(id)
}
