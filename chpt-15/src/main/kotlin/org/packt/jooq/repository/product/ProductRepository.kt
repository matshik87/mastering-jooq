package org.packt.jooq.repository.product

import org.packt.jooq.api.responses.ProductWithPrice
import org.packt.jooq.model.PageIt
import org.packt.jooq.model.product.*
import org.packt.jooq.model.product.ext.AggregatedProductLines
import org.packt.jooq.model.product.ext.ProductLine
import org.packt.jooq.model.schema.tables.pojos.Product
import org.packt.jooq.model.schema.tables.pojos.Productline

interface ProductRepository {
    fun getShortDescriptionById(id: Long): List<ProductWithPrice>
    fun getPrices(): List<ProductPrice>
    fun productsInOrder(collation: String): List<String?>
    fun getDistinctByVendorAndScale(): List<Product>
    fun getAllProductsForProductLine(): Map<Productline?, List<Product>>
    fun getMappedProductLines(): List<SimpleProductLine>
    fun getFlattenProductLine(): List<FlatProductLine>
    fun getExtendedProductLineList(): List<ProductLine>
    fun getAggregatedProductLines(): List<AggregatedProductLines>
    fun retrieveByCompositeKey(productLine: ProductLines, productCode: Long): ProductLineRecord
    fun retrieveByCompositeKey2(productLine: ProductLines, productCode: Long): ProductLineRecord
    fun basicPageIt(pageable: PageIt): List<Product>
    fun springPageIt(pageable: PageIt): List<Product>
    fun pageByKeySet(productId: Long, size: Int): List<Product>
    fun pageOverRowNumber(page: Int, size: Int): List<Product>
    fun productCond(buyPrice: Float, msrp: Float): List<Product>
    fun findProductByDynamicQuery(queryProperties: ProductQuery): List<Product>
    fun findProductByDynamicQuery2(queryProperties: ProductQuery): List<Product>
    fun createNewProduct(product: SimpleProduct): Product
    fun conditionalDelete(product: SimpleProduct): Unit
    fun productsByWindow(): List<WindowedProducts>
    fun getProductRank(): List<ProductRanked>
    fun rankByVendorAndScale(): List<ProductRankedByVendorAndScale>
    fun productLinesByExtremes(): List<ProductLineOverview>
    fun secondMostExpensive(): List<ProductNth>
    fun yetAnotherSecondMostExpensiveProduct(): List<SecondMostExpensive>
    fun derivedTable1(): Unit
    fun derivedTable2(): Unit
    fun cetProduct(): Unit
    fun getDetailedProductSales(): List<DetailedProductSales>
    fun getFracturedProductPrice(productId: Long, fraction: Float): Float
    fun getFracturedProductPrice2(productId: Long, fraction: Float): Float
    fun overrideMsrps(debit: Int): List<UpdatedProducts>
    fun getFunctionAsTable(productType: ProductLines): List<ProductAsTable>
    fun getCosTam(): Unit
}