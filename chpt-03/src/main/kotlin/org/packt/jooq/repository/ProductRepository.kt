package org.packt.jooq.repository

import org.jooq.DSLContext
import org.jooq.impl.SQLDataType
import org.packt.jooq.api.responses.ProductWithPrice
import org.packt.jooq.model.schema.tables.references.PRODUCT
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true)
@Repository
class ProductRepository(private val context: DSLContext) {
    fun getShortDescriptionById(id: Long): List<ProductWithPrice> {
        return context.select(
                PRODUCT.BUY_PRICE.cast(SQLDataType.DECIMAL(10, 5)).`as`("buy_price"),
                PRODUCT.PRODUCT_DESCRIPTION.cast(SQLDataType.VARCHAR(10)).`as`("produc_desc")
        ).from(PRODUCT)
                .where(PRODUCT.PRODUCT_ID.eq(id))
                .fetch{ProductWithPrice(it.value1(), it.value2())}
    }

    fun productsInOrder(collation: String): List<String?> {
        return context.select(PRODUCT.PRODUCT_NAME)
                .from(PRODUCT)
                .orderBy(PRODUCT.PRODUCT_NAME.collate(collation))
                .map { it.value1() }
                .filter { it!!.isNotBlank() }
                .toList()
    }
}