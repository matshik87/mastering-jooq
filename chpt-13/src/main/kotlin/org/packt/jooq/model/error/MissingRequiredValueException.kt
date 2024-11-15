package org.packt.jooq.model.error

class MissingRequiredValueException(message: String) : RuntimeException(message) {
    constructor(messagePattern: String, vararg arguments: Any) : this(messagePattern.format(arguments)) {}
}