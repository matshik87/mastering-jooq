package org.packt.jooq.repository.product

import org.packt.jooq.api.responses.ProductWithPrice
import org.packt.jooq.model.product.ProductPrice
import org.packt.jooq.model.schema.tables.pojos.Product

interface ProductRepository {
    fun getShortDescriptionById(id: Long): List<ProductWithPrice>
    fun getPrices(): List<ProductPrice>
    fun productsInOrder(collation: String): List<String?>
    fun getDistinctByVendorAndScale(): List<Product>
}