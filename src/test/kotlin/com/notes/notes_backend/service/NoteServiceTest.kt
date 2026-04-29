package com.notes.notes_backend.service

import com.notes.notes_backend.dto.NoteRequest
import com.notes.notes_backend.entity.Note
import com.notes.notes_backend.entity.Tag
import com.notes.notes_backend.exception.NoteNotFoundException
import com.notes.notes_backend.repository.NoteRepository
import io.mockk.*
import java.time.Instant
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.*
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
class NoteServiceTest {

    private lateinit var noteRepository: NoteRepository
    private lateinit var tagService: TagService
    private lateinit var noteService: NoteService

    @BeforeEach
    fun setUp() {
        noteRepository = mockk()
        tagService = mockk()
        noteService = NoteService(noteRepository, tagService)
    }

    @Test
    fun `should create note with tags`() {
        // Given
        val request =
                NoteRequest(
                        title = "Тестовая заметка",
                        content = "Содержимое заметки",
                        tags = setOf("work", "health")
                )
        val tag1 = Tag(id = 1L, name = "work")
        val tag2 = Tag(id = 2L, name = "health")
        val savedNote =
                Note(
                        id = 1L,
                        title = request.title,
                        content = request.content,
                        tags = mutableSetOf(tag1, tag2),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )

        // можно и помереть от такого синтаксиса
        every { tagService.getOrCreateTags(any()) } returns mutableSetOf(tag1, tag2)
        every { noteRepository.save(any()) } returns savedNote

        // When
        val result = noteService.createNote(request)

        // Then
        assertEquals(1L, result.id)
        assertEquals("Тестовая заметка", result.title)
        assertEquals("Содержимое заметки", result.content)
        assertEquals("Содержимое заметки", result.preview)
        assertEquals(2, result.tags.size)
        assertTrue(result.tags.contains("work"))
        assertTrue(result.tags.contains("health"))
    }

    @Test
    fun `should create note without tags`() {
        // Given
        val request = NoteRequest(title = "Заметка без тегов", content = null)
        val savedNote =
                Note(
                        id = 2L,
                        title = request.title,
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )

        every { noteRepository.save(any()) } returns savedNote

        // When
        val result = noteService.createNote(request)

        // Then
        assertEquals(emptyList<String>(), result.tags)
        assertEquals("", result.preview)
    }

    @Test
    fun `should throw exception when note not found`() {
        // Given
        every { noteRepository.findActiveById(999L) } returns null

        // When & Then
        assertThrows<NoteNotFoundException> { noteService.getNoteById(999L) }
    }

    @Test
    fun `should archive note successfully`() {
        // Given
        val note =
                Note(
                        id = 1L,
                        title = "Архивируемая заметка",
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )
        every { noteRepository.findActiveById(1L) } returns note
        every { noteRepository.save(any()) } returns note

        // When
        assertDoesNotThrow { noteService.archiveNote(1L) }

        // Then
        assertTrue(note.isDeleted)
        verify(exactly = 1) { noteRepository.save(note) }
    }

    @Test
    fun `should throw exception when archiving non-existent note`() {
        // Given
        every { noteRepository.findActiveById(999L) } returns null

        // When & Then
        assertThrows<NoteNotFoundException> { noteService.archiveNote(999L) }
    }

    @Test
    fun `should update note successfully`() {
        // Given
        val existingNote =
                Note(
                        id = 1L,
                        title = "Старый заголовок",
                        content = "Старый текст",
                        tags = mutableSetOf(Tag(id = 1L, name = "old")),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )
        val request =
                NoteRequest(
                        title = "Новый заголовок",
                        content = "Новый текст",
                        tags = setOf("new", "work")
                )
        val tagNew = Tag(id = 2L, name = "new")
        val tagWork = Tag(id = 3L, name = "work")

        every { noteRepository.findActiveById(1L) } returns existingNote
        every { tagService.getOrCreateTags(setOf("new", "work")) } returns
                mutableSetOf(tagNew, tagWork)
        every { noteRepository.save(any()) } returns existingNote

        // When
        val result = noteService.updateNote(1L, request)

        // Then
        assertEquals("Новый заголовок", result.title)
        assertEquals("Новый текст", result.content)
        assertEquals(2, result.tags.size)
        assertTrue(result.tags.contains("new"))
        assertTrue(result.tags.contains("work"))
        assertFalse(result.tags.contains("old")) // Старый тег удалён
    }

    @Test
    fun `should get notes without filter`() {
        // Given
        val note =
                Note(
                        id = 1L,
                        title = "Заметка",
                        content = "Текст",
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )
        val page = PageImpl(listOf(note), PageRequest.of(0, 20), 1)

        every { noteRepository.findAllActive(any()) } returns page

        // When
        val result = noteService.getNotes(null, PageRequest.of(0, 20))

        // Then
        assertEquals(1, result.totalElements)
        assertEquals(1, result.content.size)
        assertEquals("Заметка", result.content[0].title)
    }

    @Test
    fun `should get notes filtered by tag`() {
        // Given
        val tag = Tag(id = 1L, name = "work")
        val note =
                Note(
                        id = 1L,
                        title = "Рабочая заметка",
                        tags = mutableSetOf(tag),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )
        val page = PageImpl(listOf(note), PageRequest.of(0, 20), 1)

        every { noteRepository.findActiveByTag("work", any()) } returns page

        // When
        val result = noteService.getNotes("work", PageRequest.of(0, 20))

        // Then
        assertEquals(1, result.totalElements)
        assertEquals("Рабочая заметка", result.content[0].title)
    }

    @Test
    fun `should generate preview correctly`() {
        // Given
        val longContent = "A".repeat(100)
        val note =
                Note(
                        id = 1L,
                        title = "Тест",
                        content = longContent,
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                )
        every { noteRepository.findActiveById(1L) } returns note

        // When
        val result = noteService.getNoteById(1L)

        // Then
        assertEquals(50, result.preview.length) // Только 50 символов
    }
}
