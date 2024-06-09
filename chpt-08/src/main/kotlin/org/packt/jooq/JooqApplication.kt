package org.packt.jooq

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["org.packt.jooq"])
open class JooqApplication {
}

fun main(vararg args: String): Unit {
    runApplication<JooqApplication>(*args)
}
