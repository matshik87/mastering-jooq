package org.packt.jooq.repository.product

import org.packt.jooq.api.responses.ProductWithPrice

interface ProductRepository {
    fun getShortDescriptionById(id: Long): List<ProductWithPrice>

    fun productsInOrder(collation: String): List<String?>
}