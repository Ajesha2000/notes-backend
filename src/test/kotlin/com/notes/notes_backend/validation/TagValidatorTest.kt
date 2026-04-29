package com.notes.notes_backend.validation

import jakarta.validation.Validation
import jakarta.validation.Validator
import jakarta.validation.ValidatorFactory
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.springframework.test.context.ActiveProfiles

data class TestNoteRequest(
    @field:jakarta.validation.constraints.NotBlank(message = "Заголовок обязателен")
    @field:jakarta.validation.constraints.Size(max = 100, message = "Слишком длинный заголовок")
    val title: String,

    @field:ValidTags
    val tags: Set<String> = emptySet()
)

@ActiveProfiles("test")
class TagValidatorTest {

    companion object {
        private lateinit var validator: Validator

        @BeforeAll
        @JvmStatic
        fun setUp() {
            val factory: ValidatorFactory = Validation.buildDefaultValidatorFactory()
            validator = factory.validator
        }
    }

    @Test
    fun `should pass with valid tags`() {
        val request = TestNoteRequest(
            title = "Тест",
            tags = setOf("work", "личное", "health-123")
        )

        val violations = validator.validate(request)
        assertTrue(violations.isEmpty(), "Ожидалось отсутствие ошибок")
    }

    @Test
    fun `should fail when tag is too short`() {
        val request = TestNoteRequest(
            title = "Тест",
            tags = setOf("a")
        )

        val violations = validator.validate(request)
        assertEquals(1, violations.size)
        assertEquals("tags", violations.first().propertyPath.toString())
        assertTrue(violations.first().message.contains("2-20 символов"))
    }

    @Test
    fun `should fail when tag is too long`() {
        val request = TestNoteRequest(
            title = "Тест",
            tags = setOf("оченьдлинныйтегкоторыйбольшет20символов")
        )

        val violations = validator.validate(request)
        assertEquals(1, violations.size)
    }

    @Test
    fun `should fail when tag contains invalid characters`() {
        val request = TestNoteRequest(
            title = "Тест",
            tags = setOf("work@home")
        )

        val violations = validator.validate(request)
        assertEquals(1, violations.size)
    }

    @Test
    fun `should pass with empty tags`() {
        val request = TestNoteRequest(
            title = "Тест",
            tags = emptySet()
        )

        val violations = validator.validate(request)
        assertTrue(violations.isEmpty(), "Пустые теги разрешены")
    }

    @Test
    fun `should fail when title is blank`() {
        val request = TestNoteRequest(
            title = "",
            tags = setOf("work")
        )

        val violations = validator.validate(request)
        assertEquals(1, violations.size)
        assertEquals("title", violations.first().propertyPath.toString())
    }

    @Test
    fun `should fail when title is too long`() {
        val request = TestNoteRequest(
            title = "A".repeat(101),
            tags = setOf("work")
        )

        val violations = validator.validate(request)
        assertEquals(1, violations.size)
    }

    @Test
    fun `should pass with valid title and empty tags`() {
        val request = TestNoteRequest(
            title = "Нормальный заголовок"
        )

        val violations = validator.validate(request)
        assertTrue(violations.isEmpty())
    }
}