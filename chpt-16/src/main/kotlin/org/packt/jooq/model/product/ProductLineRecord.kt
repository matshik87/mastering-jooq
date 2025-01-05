package org.packt.jooq.model.product

import jakarta.persistence.Column
import java.time.LocalDate

data class ProductLineRecord(
    @Column(name = "product_line") val productLine: ProductLines?,
    @Column(name = "code") val productCode: Long?,
    @Column(name = "text_description") val text: String?,
    @Column(name = "html_description") val html: String?,
    @Column(name = "created_on") val creationDate: LocalDate?
)