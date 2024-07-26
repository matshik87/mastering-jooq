package org.packt.jooq.model.product

import java.math.BigDecimal

data class SimpleProduct(
    var productId: Long? = null,
    var productName: String? = null,
    var productLine: String? = null,
    var code: Long? = null,
    var productScale: String? = null,
    var productVendor: String? = null,
    var productDescription: String? = null,
    var quantityInStock: Int? = null,
    var buyPrice: BigDecimal? = null,
    var msrp: BigDecimal? = null,
    var specs: String? = null,
    var productUid: Long? = null
) {
}