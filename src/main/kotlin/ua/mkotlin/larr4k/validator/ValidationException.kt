package ua.mkotlin.larr4k.validator

import ua.mkotlin.larr4k.BaseEntity
import java.io.Serializable

public class ValidationException(message: String) : Exception(message)

public object Validator {
    private val rules = mutableListOf<(BaseEntity) -> Unit>()

    public fun add(rule: (BaseEntity) -> Unit): Serializable = rules.add(rule).also { true }

    public fun validate(entity: BaseEntity) {
        rules.forEach { it(entity) }
    }

    public fun clear(): Unit = rules.clear()
}