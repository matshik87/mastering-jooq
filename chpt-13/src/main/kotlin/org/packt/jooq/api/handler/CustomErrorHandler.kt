package org.packt.jooq.api.handler

import org.packt.jooq.model.error.CustomErrorResponse
import org.packt.jooq.model.error.MissingRequiredValueException
import org.packt.jooq.model.error.OptimisticLockException
import org.packt.jooq.model.error.ResourceNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice("org.packt.jooq.api")
class CustomErrorHandler {
    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleResourceNotFoundException(exception: ResourceNotFoundException): ResponseEntity<CustomErrorResponse> {
        val statusCode = HttpStatus.NOT_FOUND
        return ResponseEntity.status(statusCode)
            .body(CustomErrorResponse(statusCode.value(), exception.let { it.message }
                ?: "Unknown reason"))
    }

    @ExceptionHandler(OptimisticLockException::class)
    fun handleResourceNotFoundException(exception: OptimisticLockException): ResponseEntity<CustomErrorResponse> {
        val statusCode = HttpStatus.PRECONDITION_FAILED
        return ResponseEntity.status(statusCode)
            .body(CustomErrorResponse(statusCode.value(), exception.let { it.message }
                ?: "Unknown reason"))
    }

    @ExceptionHandler(MissingRequiredValueException::class)
    fun handleMissingRequiredValueException(exception: MissingRequiredValueException): ResponseEntity<CustomErrorResponse> {
        val statusCode = HttpStatus.BAD_REQUEST
        return ResponseEntity.status(statusCode)
            .body(CustomErrorResponse(statusCode.value(), exception.message ?: "unknown missing value"))
    }
}