package org.packt.jooq.model.product

class SimpleProductLine(
    var productLine: String,
    var code: Long?,
    var textDescription: String?,
    var products: List<SimpleProduct>?
) {
    constructor(
        productLine: String,
        code: Long,
        textDescription: String
    ) : this(productLine, code, textDescription, emptyList()) {
    }
}