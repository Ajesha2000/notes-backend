package com.notes.notes_backend.validation

import jakarta.validation.Constraint
import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import jakarta.validation.Payload
import kotlin.reflect.KClass

@Target(AnnotationTarget.FIELD)
@Retention(AnnotationRetention.RUNTIME)
@Constraint(validatedBy = [ValidTagsValidator::class])
annotation class ValidTags(
        val message: String = "Каждый тег должен содержать 2-20 символов: буквы, цифры или дефис",
        val groups: Array<KClass<*>> = [],
        val payload: Array<KClass<out Payload>> = []
)

class ValidTagsValidator : ConstraintValidator<ValidTags, Set<String>> {
    private val tagPattern = Regex("^[a-zA-Zа-яА-Я0-9\\-]{2,20}\$")

    override fun isValid(tags: Set<String>?, context: ConstraintValidatorContext): Boolean {
        if (tags.isNullOrEmpty()) return true
        return tags.all { it.matches(tagPattern) }
    }
}
