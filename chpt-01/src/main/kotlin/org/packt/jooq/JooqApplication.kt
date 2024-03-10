package org.packt.jooq

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan

@SpringBootApplication
@ComponentScan(basePackages = ["org.packt.jooq"])
open class JooqApplication {
}

fun main(vararg args: String): Unit {
    runApplication<JooqApplication>(*args)
}
