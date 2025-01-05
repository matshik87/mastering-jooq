package org.packt.jooq.model.product.ext

import jakarta.persistence.Column
import java.time.LocalDate

data class ProductLine(
    @Column(name = "product_line") val lineId: String?,
    @Column(name = "code") val code: Long?,
    @Column(name = "text_description") val description: String?,
    @Column(name = "html_description") val htmlDescription: String?,
    @Column(name = "image") val bytes: ByteArray?,
    @Column(name = "created_on") val creationDate: LocalDate?,
    val productLines: MutableList<ProductItem>?
) {
    constructor(
        lineId: String?,
        code: Long?,
        description: String?,
        htmlDescription: String?,
        bytes: ByteArray?,
        creationDate: LocalDate?
    ) : this(lineId, code, description, htmlDescription, bytes, creationDate, mutableListOf())
}