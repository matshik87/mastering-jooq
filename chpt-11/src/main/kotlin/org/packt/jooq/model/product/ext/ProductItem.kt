package org.packt.jooq.model.product.ext

import jakarta.persistence.Column
import org.packt.jooq.model.orders.ext.OrderDetails
import java.math.BigDecimal

data class ProductItem(
    @Column(name = "product_id") val id: Long?,
    @Column(name = "product_name") val name: String?,
    @Column(name = "product_line") val line: String?,
    @Column(name = "code") val code: Long?,
    @Column(name = "product_scale") val scale: String?,
    @Column(name = "product_vendor") val vendor: String?,
    @Column(name = "product_description") val description: String?,
    @Column(name = "quantity_in_stock") val quantityInStock: Int?,
    @Column(name = "buy_price") val price: BigDecimal?,
    @Column(name = "msrp") val msrp: BigDecimal?,
    @Column(name = "specs") val details: String?,
    @Column(name = "product_uid") val uid: Long?,
    val orderDetails: MutableList<OrderDetails>?
) {
    constructor(
        id: Long?,
        name: String?,
        line: String?,
        code: Long?,
        scale: String?,
        vendor: String?,
        description: String?,
        quantityInStock: Int?,
        price: BigDecimal?,
        msrp: BigDecimal?,
        details: String?,
        uid: Long?
    ) : this(
        id, name, line, code, scale, vendor, description, quantityInStock, price, msrp, details, uid, mutableListOf()
    )
}