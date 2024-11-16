package org.packt.jooq.model.error

class OptimisticLockException(message: String, cause: Throwable?) : RuntimeException(message, cause) {
    constructor(messagePattern: String, vararg arguments: Any) : this(null, messagePattern, arguments) {}
    constructor(
        cause: Throwable?,
        messagePattern: String,
        vararg arguments: Any
    ) : this(messagePattern.format(arguments), cause) {
    }
}