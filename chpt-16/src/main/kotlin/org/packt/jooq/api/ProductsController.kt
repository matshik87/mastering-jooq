package org.packt.jooq.api

import org.packt.jooq.api.responses.ProductWithPrice
import org.packt.jooq.model.PageIt
import org.packt.jooq.model.product.*
import org.packt.jooq.model.product.ext.AggregatedProductLines
import org.packt.jooq.model.product.ext.ProductLine
import org.packt.jooq.model.schema.tables.pojos.Product
import org.packt.jooq.model.schema.tables.pojos.Productline
import org.packt.jooq.repository.product.ProductRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/products")
class ProductsController(val repository: ProductRepository) {
    @GetMapping("/{idik}")
    fun getAllCustomersByOrderDate(@PathVariable idik: Long): ResponseEntity<List<ProductWithPrice>> {
        return ResponseEntity.ok(repository.getShortDescriptionById(idik))
    }

    @GetMapping("/byCollation/{collation}")
    fun getProductNamesByCollation(@PathVariable collation: String): ResponseEntity<List<String?>> {
        return ResponseEntity.ok(repository.productsInOrder(collation))
    }

    @GetMapping("/prices")
    fun getPricesIntersect(): ResponseEntity<List<ProductPrice>> {
        return ResponseEntity.ok(repository.getPrices())
    }

    @GetMapping("/distinct")
    fun getDistinctByVendorAndScale(): ResponseEntity<List<Product>> {
        return ResponseEntity.ok(repository.getDistinctByVendorAndScale())
    }

    @GetMapping("/byLines")
    fun getByProductLines(): ResponseEntity<Map<Productline?, List<Product>>> {
        return ResponseEntity.ok(repository.getAllProductsForProductLine())
    }

    @GetMapping("/mapped")
    fun getMappedSimpleProductLines(): ResponseEntity<List<SimpleProductLine>> {
        return ResponseEntity.ok(repository.getMappedProductLines())
    }

    @GetMapping("/flatten")
    fun getFlattenedStructure(): ResponseEntity<List<FlatProductLine>> {
        return ResponseEntity.ok(repository.getFlattenProductLine())
    }

    @GetMapping("/ext")
    fun getProductsExt(): ResponseEntity<List<ProductLine>> {
        return ResponseEntity.ok(repository.getExtendedProductLineList())
    }

    @GetMapping("/agg")
    fun getProductsAggt(): ResponseEntity<List<AggregatedProductLines>> {
        return ResponseEntity.ok(repository.getAggregatedProductLines())
    }

    @GetMapping("/line1/{productLine}/code/{productCode}")
    fun getProductLineByCompositeKey1(
        @PathVariable productLine: String,
        @PathVariable productCode: Long
    ): ProductLineRecord = repository.retrieveByCompositeKey(ProductLines.fromString(productLine), productCode)

    @GetMapping("/line2/{productLine}/code/{productCode}")
    fun getProductLineByCompositeKey2(
        @PathVariable productLine: String,
        @PathVariable productCode: Long
    ): ProductLineRecord = repository.retrieveByCompositeKey2(ProductLines.fromString(productLine), productCode)

    @GetMapping("page/1/{page}/{offset}")
    fun getBasicPage(@PathVariable page: Int, @PathVariable offset: Int): List<Product> {
        return repository.basicPageIt(PageIt(page, offset))
    }

    @GetMapping("page/2/{page}/{offset}")
    fun getSpringPage(@PathVariable page: Int, @PathVariable offset: Int): List<Product> {
        return repository.springPageIt(PageIt(page, offset))
    }

    @GetMapping("page/3/{productId}/{size}")
    fun getSpringPage(@PathVariable productId: Long, @PathVariable size: Int): List<Product> {
        return repository.pageByKeySet(productId, size)
    }

    @GetMapping("pageRow/{page}/{size}")
    fun pageByRowNumber(@PathVariable page: Int, @PathVariable size: Int): List<Product> {
        return repository.pageOverRowNumber(page, size)
    }

    @GetMapping("/cond1/{buyPrice}/{msrp}")
    @ResponseStatus(HttpStatus.OK)
    fun cond1(@PathVariable buyPrice: Float, @PathVariable msrp: Float): List<Product> {
        return repository.productCond(buyPrice, msrp)
    }

    @PostMapping("/query")
    @ResponseStatus(HttpStatus.OK)
    fun query(@RequestBody properties: ProductQuery): List<Product> {
        return repository.findProductByDynamicQuery(properties)
    }

    @PostMapping("/query2")
    @ResponseStatus(HttpStatus.OK)
    fun query2(@RequestBody properties: ProductQuery): List<Product> {
        return repository.findProductByDynamicQuery2(properties)
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.OK)
    fun create(@RequestBody properties: SimpleProduct): Product {
        return repository.createNewProduct(properties)
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteProduct(@RequestBody properties: SimpleProduct): Unit {
        repository.conditionalDelete(properties)
    }

    @GetMapping("/windowed")
    fun getWindowedProducts(): List<WindowedProducts> = repository.productsByWindow()

    @GetMapping("/ranked")
    fun rankedProducts(): List<ProductRanked> = repository.getProductRank()

    @GetMapping("/rankedByVendor")
    fun rankedProductsbyVendor(): List<ProductRankedByVendorAndScale> = repository.rankByVendorAndScale()

    @GetMapping("/productByType")
    fun productsByLine(): List<ProductLineOverview> = repository.productLinesByExtremes()

    @GetMapping("/second")
    fun getSecondProducts(): List<ProductNth> = repository.secondMostExpensive()

    //unsupported my used Mysql version, but nice to have it
    @GetMapping("/second2")
    fun getYetAnotherSecondProducts(): List<SecondMostExpensive> = repository.yetAnotherSecondMostExpensiveProduct()

    @GetMapping("derived1")
    fun derivedTable(): Unit = repository.derivedTable1()

    @GetMapping("derived2")
    fun derivedTable2(): Unit = repository.derivedTable2()

    @GetMapping("cet1")
    fun cet1(): Unit = repository.cetProduct()

    @GetMapping("detailedResults")
    fun getDetailedProductSales(): List<DetailedProductSales> = repository.getDetailedProductSales()

    @GetMapping("fraction1/{productId}/{fraction}")
    fun getPriceFraction1(@PathVariable productId: Long, @PathVariable fraction: Float): Float? =
        repository.getFracturedProductPrice(productId, fraction)

    @GetMapping("fraction2/{productId}/{fraction}")
    fun getPriceFraction2(@PathVariable productId: Long, @PathVariable fraction: Float): Float? =
        repository.getFracturedProductPrice2(productId, fraction)

    @PutMapping("msrp/{debit}")
    fun updateMsrp(@PathVariable debit: Int): List<UpdatedProducts> = repository.overrideMsrps(debit)

    @GetMapping("asTable/{productType}")
    fun getAsTable(@PathVariable productType: String): List<ProductAsTable> =
        repository.getFunctionAsTable(ProductLines.fromString(productType))

    @GetMapping("proc")
    fun invokeProcedure(): Unit = repository.getCosTam()
}