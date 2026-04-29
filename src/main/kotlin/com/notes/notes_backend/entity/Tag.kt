package com.notes.notes_backend.entity

import jakarta.persistence.*
import java.util.Objects

@Entity
@Table(name = "tags")
class Tag(
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) val id: Long = 0,
        @Column(nullable = false, unique = true, length = 20) val name: String,

        @ManyToMany(mappedBy = "tags") val notes: MutableSet<Note> = mutableSetOf()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Tag) return false
        return id == other.id && id != 0L
    }

    override fun hashCode(): Int = Objects.hash(id)
}
