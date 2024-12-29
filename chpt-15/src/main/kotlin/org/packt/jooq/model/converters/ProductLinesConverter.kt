package org.packt.jooq.model.converters

import org.jooq.Converter
import org.packt.jooq.model.error.MissingRequiredValueException
import org.packt.jooq.model.product.ProductLines

class ProductLinesConverter : Converter<String, ProductLines> {
    override fun from(databaseObject: String?): ProductLines {
        return ProductLines.entries.firstOrNull { it.description == databaseObject }
            ?: throw MissingRequiredValueException("Product line $databaseObject not found")
    }

    override fun to(productLine: ProductLines?): String {
        return productLine?.description
            ?: throw MissingRequiredValueException("Product Line is required")
    }

    override fun fromType(): Class<String> = String::class.java

    override fun toType(): Class<ProductLines> = ProductLines::class.java
}