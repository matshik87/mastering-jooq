package org.packt.jooq.api

import org.packt.jooq.model.schema.tables.pojos.Token
import org.packt.jooq.repository.token.TokenRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tokens")
class TokenController(val repository: TokenRepository) {
    @GetMapping("/all")
    fun getAllCustomersByOrderDate(): ResponseEntity<List<Token>> {
        return ResponseEntity.ok(repository.getAllTokens())
    }

    @GetMapping("fail1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun youShallFail(): Unit {
        repository.shouldFail()
    }
}