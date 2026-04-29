package com.notes.notes_backend.exception

import jakarta.servlet.http.HttpServletRequest
import java.time.Instant
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

data class ErrorResponse(
        val type: String,
        val title: String,
        val status: Int,
        val detail: String,
        val field: String? = null,
        val timestamp: Instant = Instant.now()
)

@RestControllerAdvice
class GlobalExceptionHandler {

        @ExceptionHandler(NoteNotFoundException::class)
        fun handleNotFound(
                ex: NoteNotFoundException,
                request: HttpServletRequest
        ): ResponseEntity<ErrorResponse> {
                val error =
                        ErrorResponse(
                                type = "/errors/note-not-found",
                                title = "Note Not Found",
                                status = HttpStatus.NOT_FOUND.value(), // 404
                                detail = ex.message ?: "Заметка не найдена",
                                timestamp = Instant.now()
                        )
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error)
        }

        @ExceptionHandler(MethodArgumentNotValidException::class)
        fun handleValidation(
                ex: MethodArgumentNotValidException,
                request: HttpServletRequest
        ): ResponseEntity<List<ErrorResponse>> {
                val errors =
                        ex.bindingResult.fieldErrors.map { fieldError ->
                                ErrorResponse(
                                        type = "/errors/validation-error",
                                        title = "Validation Error",
                                        status = HttpStatus.BAD_REQUEST.value(),
                                        detail = fieldError.defaultMessage ?: "Ошибка валидации",
                                        field = fieldError.field,
                                        timestamp = Instant.now()
                                )
                        }
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors)
        }

        @ExceptionHandler(Exception::class)
        fun handleGeneral(
                ex: Exception,
                request: HttpServletRequest
        ): ResponseEntity<Map<String, Any>> {

                val logger = org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
                logger.error(
                        "Internal server error for ${request.method} ${request.requestURI}",
                        ex
                )

                val error =
                        mapOf(
                                "type" to "/errors/internal-error",
                                "title" to "Internal Server Error",
                                "status" to HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                "detail" to (ex.message ?: "Внутренняя ошибка сервера"),
                                "exception" to ex.javaClass.name,
                                "stackTrace" to ex.stackTrace.take(10).map { it.toString() },
                                "cause" to (ex.cause?.toString() ?: "undefined"),
                                "timestamp" to Instant.now().toString(),
                                "path" to request.requestURI
                        )

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error)
        }
}
