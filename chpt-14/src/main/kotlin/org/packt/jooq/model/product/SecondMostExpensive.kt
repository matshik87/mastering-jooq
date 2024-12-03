package org.packt.jooq.model.product

import jakarta.persistence.Column

data class SecondMostExpensive(
    @Column(name = "product_line") val productLine: String,
    @Column(name = "second_most_expensive") val secondMostExpensive: String
)