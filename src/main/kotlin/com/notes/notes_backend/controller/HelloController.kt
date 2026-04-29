package com.notes.notes_backend.controller

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class HelloController(
        private val jdbcTemplate: JdbcTemplate 
) {
    @GetMapping("/hello")
    fun hello(): Map<String, Any> {
        val messages = jdbcTemplate.queryForList("SELECT * FROM hello_messages")

        return mapOf("status" to "ok", "database" to "connected", "messages" to messages)
    }

    @GetMapping("/hello/add")
    fun addMessage(): Map<String, String> {
        // Добавляем новую запись
        jdbcTemplate.update(
                "INSERT INTO hello_messages (message) VALUES (?)",
                "Новое сообщение в ${System.currentTimeMillis()}"
        )

        return mapOf("result" to "Сообщение добавлено!")
    }
}
