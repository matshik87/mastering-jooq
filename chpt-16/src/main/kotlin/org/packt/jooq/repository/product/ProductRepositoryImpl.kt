package org.packt.jooq.repository.product

import org.jooq.*
import org.jooq.impl.DAOImpl
import org.jooq.impl.DSL
import org.jooq.impl.SQLDataType
import org.packt.jooq.api.responses.ProductWithPrice
import org.packt.jooq.model.PageIt
import org.packt.jooq.model.error.ResourceNotFoundException
import org.packt.jooq.model.orders.ext.OrderDetails
import org.packt.jooq.model.product.*
import org.packt.jooq.model.product.ext.AggregatedProductLines
import org.packt.jooq.model.product.ext.AggregatedProducts
import org.packt.jooq.model.product.ext.ProductItem
import org.packt.jooq.model.product.ext.ProductLine
import org.packt.jooq.model.schema.routines.SalePrice
import org.packt.jooq.model.schema.routines.references.getAvgPriceByProductLine
import org.packt.jooq.model.schema.routines.references.salePrice
import org.packt.jooq.model.schema.routines.references.updateMsrp
import org.packt.jooq.model.schema.tables.pojos.Product
import org.packt.jooq.model.schema.tables.pojos.Productline
import org.packt.jooq.model.schema.tables.records.ProductRecord
import org.packt.jooq.model.schema.tables.references.*
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.OffsetDateTime

@Repository
class ProductRepositoryImpl(private val context: DSLContext) :
    DAOImpl<ProductRecord, Product, Long>
        (PRODUCT, Product::class.java, context.configuration()),
    ProductRepository {
    private val logger = LoggerFactory.getLogger(this::class.java)

    override fun getShortDescriptionById(id: Long): List<ProductWithPrice> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                PRODUCT.BUY_PRICE.cast(SQLDataType.DECIMAL(10, 5)).`as`("buy_price"),
                PRODUCT.PRODUCT_DESCRIPTION.cast(SQLDataType.VARCHAR(10)).`as`("produc_desc")
            ).from(PRODUCT)
                .where(PRODUCT.PRODUCT_ID.eq(id))
                .forUpdate()
        }.fetch { ProductWithPrice(it.value1(), it.value2()) }
    }

    @Transactional(readOnly = true)
    override fun productsInOrder(collation: String): List<String?> {
        return context.select(PRODUCT.PRODUCT_NAME)
            .from(PRODUCT)
            .orderBy(PRODUCT.PRODUCT_NAME.collate(collation))
            .map { it.value1() }
            .filter { it!!.isNotBlank() }
            .toList()
    }

    @Transactional(readOnly = true)
    override fun getPrices(): List<ProductPrice> {
        return context.select(PRODUCT.BUY_PRICE)
            .from(PRODUCT)
            .intersect(DSL.select(ORDERDETAIL.PRICE_EACH).from(ORDERDETAIL))
            .fetch { ProductPrice(it.value1()) }
    }

    @Transactional(readOnly = true)
    override fun getDistinctByVendorAndScale(): List<Product> {
        return context.selectDistinct(PRODUCT.asterisk())
            .on(PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_SCALE)
            .from(PRODUCT)
            .orderBy(PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_SCALE)
            .fetchInto(Product::class.java)
    }

    @Transactional(readOnly = true)
    override fun getAllProductsForProductLine(): Map<Productline?, List<Product>> {
        return context.select()
            .from(PRODUCTLINE)
            .leftJoin(PRODUCT)
            .on(PRODUCTLINE.PRODUCT_LINE.eq(PRODUCT.PRODUCT_LINE))
            .orderBy(PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_SCALE)
            .fetchGroups(Productline::class.java, Product::class.java)
    }

    @Transactional(readOnly = true)
    override fun getMappedProductLines(): List<SimpleProductLine> {
        return context.select(
            PRODUCTLINE.PRODUCT_LINE,
            PRODUCTLINE.CODE,
            PRODUCTLINE.TEXT_DESCRIPTION,
            PRODUCT.asterisk()
        )
            .from(PRODUCTLINE)
            .leftJoin(PRODUCT)
            .on(PRODUCTLINE.PRODUCT_LINE.eq(PRODUCT.PRODUCT_LINE))
            .fetchGroups(PRODUCTLINE.PRODUCT_LINE)
            .map {
                val productLine = it.value.first()
                    .into(SimpleProductLine::class.java)
                productLine.products = it.value.into(SimpleProduct::class.java)
                productLine
            }
            .filterNotNull()
            .toList()
    }

    @Transactional(readOnly = true)
    override fun getFlattenProductLine(): List<FlatProductLine> {
        return context.select(
            PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.CODE, PRODUCT.PRODUCT_NAME.`as`("productName"),
            PRODUCT.PRODUCT_VENDOR, PRODUCT.QUANTITY_IN_STOCK
        ).from(PRODUCTLINE)
            .leftJoin(PRODUCT)
            .on(PRODUCTLINE.PRODUCT_LINE.eq(PRODUCT.PRODUCT_LINE))
            .fetchInto(FlatProductLine::class.java)
    }

    @Transactional(readOnly = true)
    override fun getExtendedProductLineList(): List<ProductLine> {
        return context.select(PRODUCTLINE.asterisk(), PRODUCT.asterisk(), ORDERDETAIL.asterisk())
            .from(PRODUCTLINE)
            .leftJoin(PRODUCT)
            .on(PRODUCTLINE.PRODUCT_LINE.eq(PRODUCT.PRODUCT_LINE).and(PRODUCTLINE.CODE.eq(PRODUCT.CODE)))
            .leftJoin(ORDERDETAIL)
            .on(PRODUCT.PRODUCT_ID.eq(ORDERDETAIL.PRODUCT_ID))
            .fetchGroups(arrayOf(PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.CODE))
            .map {
                val productLine = it.value.first().into(ProductLine::class.java)
                val productResults = it.value.intoGroups(PRODUCT.PRODUCT_ID)
                    .map { records ->
                        val productItem = records.value.first().into(ProductItem::class.java)
                        val orderDetails = records.value.into(OrderDetails::class.java)
                        productItem.copy(orderDetails = orderDetails)
                    }
                productLine.copy(productLines = productResults.toMutableList())
            }
    }

    @Transactional(readOnly = true)
    override fun getAggregatedProductLines(): List<AggregatedProductLines> {
        return context.select(
            PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.TEXT_DESCRIPTION,
            DSL.multisetAgg(
                PRODUCT.PRODUCT_NAME, PRODUCT.PRODUCT_VENDOR, PRODUCT.QUANTITY_IN_STOCK
            )
                .`as`("products")
                .convertFrom {
                    it.map { value -> value.into(AggregatedProducts::class.java) }
                }
        ).from(PRODUCTLINE)
            .leftJoin(PRODUCT)
            .on(PRODUCTLINE.PRODUCT_LINE.eq(PRODUCT.PRODUCT_LINE).and(PRODUCTLINE.CODE.eq(PRODUCT.CODE)))
            .groupBy(PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.TEXT_DESCRIPTION)
            .orderBy(PRODUCTLINE.PRODUCT_LINE)
            .fetchInto(AggregatedProductLines::class.java)
    }

    override fun retrieveByCompositeKey(productLine: ProductLines, productCode: Long): ProductLineRecord {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.CODE, PRODUCTLINE.TEXT_DESCRIPTION,
                PRODUCTLINE.HTML_DESCRIPTION, PRODUCTLINE.CREATED_ON
            )
                .from(PRODUCTLINE)
                .where(PRODUCTLINE.PRODUCT_LINE.eq(productLine).and(PRODUCTLINE.CODE.eq(productCode)))
                .fetchOptional()
        }.map { it.into(ProductLineRecord::class.java) }
            .orElseThrow { ResourceNotFoundException("Could not find product line $productLine with code $productCode") }
    }

    override fun retrieveByCompositeKey2(productLine: ProductLines, productCode: Long): ProductLineRecord {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.CODE, PRODUCTLINE.TEXT_DESCRIPTION,
                PRODUCTLINE.HTML_DESCRIPTION, PRODUCTLINE.CREATED_ON
            )
                .from(PRODUCTLINE)
                .where(
                    DSL.row(PRODUCTLINE.PRODUCT_LINE, PRODUCTLINE.CODE).eq(DSL.row(productLine, productCode))
                )
                .fetchOptional()
        }.map { it.into(ProductLineRecord::class.java) }
            .orElseThrow { ResourceNotFoundException("Could not find product line $productLine with code $productCode") }
    }

    override fun basicPageIt(pageable: PageIt): List<Product> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(PRODUCT)
                .orderBy(PRODUCT.PRODUCT_ID)
                .limit(pageable.size)
                .offset(pageable.getOffset())
                .fetch()
        }.into(Product::class.java)
    }

    override fun springPageIt(pageable: PageIt): List<Product> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(PRODUCT.asterisk(), DSL.count().over().`as`("total"))
                .from(PRODUCT)
                .orderBy(PRODUCT.PRODUCT_ID)
                .limit(pageable.size)
                .offset(pageable.getOffset())
                .fetchGroups(DSL.field("total", Int::class.java), Product::class.java)
        }.map {
            logger.info("total: ${it.key}")
            return it.value
        }
    }

    override fun pageByKeySet(productId: Long, size: Int): List<Product> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(PRODUCT)
                .orderBy(PRODUCT.PRODUCT_ID)
                .seek(productId)
                .limit(size)
                .fetch()
        }.into(Product::class.java)
    }

    override fun pageOverRowNumber(page: Int, size: Int): List<Product> {
        val rowNumberLabel = "row_num"
        val tmpTable = "tmp"
        val initialOffset = page * size
        val start = initialOffset + 1
        val end = initialOffset + size
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select()
                .from(
                    DSL.select(
                        PRODUCT_MASTER.PRODUCT_LINE,
                        PRODUCT_MASTER.PRODUCT_NAME,
                        PRODUCT_MASTER.PRODUCT_SCALE,
                        DSL.rowNumber().over().orderBy(PRODUCT_MASTER.PRODUCT_LINE).`as`(rowNumberLabel)
                    ).from(PRODUCT_MASTER).asTable(tmpTable)
                ).where(DSL.field(DSL.name(tmpTable, rowNumberLabel)).between(start, end))
                .fetch()
        }.into(Product::class.java)
    }

    override fun productCond(buyPrice: Float, msrp: Float): List<Product> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(PRODUCT)
                .where(
                    PRODUCT.BUY_PRICE.compare(
                        if (buyPrice < 55f) Comparator.LESS else Comparator.GREATER,
                        DSL.select(DSL.avg(PRODUCT.MSRP.minus(PRODUCT.MSRP.mul(buyPrice / 100f)))).from(PRODUCT)
                            .where(
                                PRODUCT.MSRP.coerce(Float::class.java)
                                    .compare(if (msrp > 100f) Comparator.LESS else Comparator.GREATER, msrp)
                            )
                    )
                ).fetch()
        }.into(Product::class.java)
    }

    override fun findProductByDynamicQuery(queryProperties: ProductQuery): List<Product> {
        return context.transactionResult { transactional ->
            val query = DSL.using(transactional).selectFrom(PRODUCT)
                .where(PRODUCT.BUY_PRICE.gt(BigDecimal.ZERO))
                .query;
            if (queryProperties.startPrice != null && queryProperties.endPrice != null) {
                query.addConditions(
                    PRODUCT.BUY_PRICE.betweenSymmetric(
                        queryProperties.startPrice,
                        queryProperties.endPrice
                    )
                )
            }
            queryProperties.productScale?.let { query.addConditions(PRODUCT.PRODUCT_SCALE.eq(it)) }
            queryProperties.productVendor?.let { query.addConditions(PRODUCT.PRODUCT_VENDOR.eq(it)) }
            query.fetch()
        }.into(Product::class.java)
    }

    override fun findProductByDynamicQuery2(queryProperties: ProductQuery): List<Product> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(PRODUCT)
                .where(prepareQueryCondition(queryProperties))
                .fetch()
        }.into(Product::class.java)
    }

    override fun createNewProduct(product: SimpleProduct): Product {
        return context.transactionResult { transactional ->
            val insertQuery = DSL.using(transactional).insertQuery(PRODUCT)

            populateInsertQuery(product, insertQuery)

            insertQuery.setReturning()
            if (insertQuery.execute() > 0) {
                logger.info("New product was added")
            }
            insertQuery.returnedRecord
        }?.into(Product::class.java) ?: throw RuntimeException("Could not create a new product")
    }

    override fun conditionalDelete(product: SimpleProduct): Unit {
        context.transactionResult { transactional ->
            val query = DSL.using(transactional).deleteQuery(PRODUCT)

            prepareDeleteConditions(product, query)
            if (query.execute() > 0) {
                logger.info("Product was deleted")
            } else {
                logger.error("Product was not deleted")
            }
        }
    }

    override fun productsByWindow(): List<WindowedProducts> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                DSL.rowNumber().over().orderBy(PRODUCT.PRODUCT_NAME).`as`("seq_nbr"),
                PRODUCT.PRODUCT_NAME,
                PRODUCT.BUY_PRICE
            ).from(PRODUCT)
                .fetch()
        }.into(WindowedProducts::class.java)
    }

    override fun getProductRank(): List<ProductRanked> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    DSL.rank().over().orderBy(PRODUCT.PRODUCT_LINE).`as`("rank_nr"),
                    PRODUCT.PRODUCT_LINE,
                    PRODUCT.PRODUCT_NAME,
                    PRODUCT.BUY_PRICE
                ).from(PRODUCT)
                .orderBy(PRODUCT.PRODUCT_LINE)
                .fetch()
        }.into(ProductRanked::class.java)
    }

    override fun rankByVendorAndScale(): List<ProductRankedByVendorAndScale> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    PRODUCT.PRODUCT_NAME,
                    PRODUCT.PRODUCT_VENDOR,
                    PRODUCT.PRODUCT_SCALE,
                    DSL.rank().over().partitionBy(PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_SCALE).`as`("ranked")
                )
                .from(PRODUCT)
                .fetch()
        }.into(ProductRankedByVendorAndScale::class.java)
    }

    private fun prepareDeleteConditions(
        product: SimpleProduct,
        query: DeleteQuery<ProductRecord>
    ) {
        product.productId?.let { query.addConditions(PRODUCT.PRODUCT_ID.eq(it)) }
        product.code?.let { query.addConditions(PRODUCT.CODE.eq(it)) }
        product.productVendor?.let { query.addConditions(PRODUCT.PRODUCT_VENDOR.eq(it)) }
        product.productDescription?.let { query.addConditions(PRODUCT.PRODUCT_DESCRIPTION.eq(it)) }
    }

    private fun populateInsertQuery(
        product: SimpleProduct,
        insertQuery: InsertQuery<ProductRecord>
    ) {
        product.code?.let { insertQuery.addValue(PRODUCT.CODE, it) }
        product.productScale?.let { insertQuery.addValue(PRODUCT.PRODUCT_SCALE, it) }
        product.productVendor?.let { insertQuery.addValue(PRODUCT.PRODUCT_VENDOR, it) }
        product.productDescription?.let { insertQuery.addValue(PRODUCT.PRODUCT_DESCRIPTION, it) }
        product.quantityInStock?.let { insertQuery.addValue(PRODUCT.QUANTITY_IN_STOCK, it) }
            ?: insertQuery.addValue(
                PRODUCT.QUANTITY_IN_STOCK,
                DSL.defaultValue(PRODUCT.QUANTITY_IN_STOCK)
            )
        product.buyPrice?.let { insertQuery.addValue(PRODUCT.BUY_PRICE, it) }
            ?: insertQuery.addValue(
                PRODUCT.BUY_PRICE,
                DSL.defaultValue(PRODUCT.BUY_PRICE)
            )
        product.msrp?.let { insertQuery.addValue(PRODUCT.MSRP, it) }
            ?: insertQuery.addValue(
                PRODUCT.MSRP,
                DSL.defaultValue(PRODUCT.MSRP)
            )
        product.specs?.let { insertQuery.addValue(PRODUCT.PRODUCT_DESCRIPTION, it) }
        product.productId?.let { insertQuery.addValue(PRODUCT.PRODUCT_ID, it) }
            ?: insertQuery.addValue(PRODUCT.PRODUCT_ID, DSL.defaultValue(PRODUCT.PRODUCT_ID))
    }

    private fun prepareQueryCondition(queryProperties: ProductQuery): Condition {
//        val baseQuery = DSL.trueCondition()
        val baseQuery = PRODUCT.BUY_PRICE.gt(BigDecimal.ZERO)
        return queryByPrice(queryProperties, baseQuery).let { cond ->
            queryProperties.productScale?.let { value ->
                cond.and(PRODUCT.BUY_PRICE.gt(BigDecimal.ZERO).and(PRODUCT.PRODUCT_SCALE.eq(value)))
            } ?: cond
        }.let { cond ->
            queryProperties.productVendor?.let { value ->
                cond.and(PRODUCT.BUY_PRICE.gt(BigDecimal.ZERO).and(PRODUCT.PRODUCT_VENDOR.eq(value)))
            }
                ?: cond
        }
    }

    private fun queryByPrice(queryProperties: ProductQuery, queryCondition: Condition): Condition {
        if (queryProperties.startPrice != null && queryProperties.endPrice != null) {
            return queryCondition.and(
                PRODUCT.BUY_PRICE.betweenSymmetric(
                    queryProperties.startPrice,
                    queryProperties.endPrice
                )
            )
        }
        return queryCondition
    }

    override fun productLinesByExtremes(): List<ProductLineOverview> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    PRODUCT.PRODUCT_LINE, PRODUCT.PRODUCT_NAME, PRODUCT.BUY_PRICE,
                    DSL.firstValue(PRODUCT.PRODUCT_NAME).over()
                        .partitionBy(PRODUCT.PRODUCT_LINE)
                        .orderBy(PRODUCT.BUY_PRICE).`as`("cheapest"),
                    DSL.lastValue(PRODUCT.PRODUCT_NAME).over()
                        .partitionBy(PRODUCT.PRODUCT_LINE)
                        .orderBy(PRODUCT.BUY_PRICE)
                        .rangeBetweenUnboundedPreceding()
                        .andUnboundedFollowing()
                        .`as`("most_expensive")
                )
                .from(PRODUCT)
                .fetch()
        }.into(ProductLineOverview::class.java)
    }

    override fun secondMostExpensive(): List<ProductNth> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    PRODUCT.PRODUCT_LINE, PRODUCT.PRODUCT_NAME, PRODUCT.BUY_PRICE,
                    DSL.nthValue(PRODUCT.PRODUCT_NAME, 2).over()
                        .partitionBy(PRODUCT.PRODUCT_LINE)
                        .orderBy(PRODUCT.BUY_PRICE.desc())
                        .rangeBetweenUnboundedPreceding()
                        .andUnboundedFollowing().`as`("second_most_expensive_product"),
                    DSL.nthValue(PRODUCT.BUY_PRICE, 2).over()
                        .partitionBy(PRODUCT.PRODUCT_LINE)
                        .orderBy(PRODUCT.BUY_PRICE.desc())
                        .rangeBetweenUnboundedPreceding()
                        .andUnboundedFollowing().`as`("second_most_expensive_unit_price")
                )
                .from(PRODUCT)
                .fetch()
        }.into(ProductNth::class.java)
    }

    override fun yetAnotherSecondMostExpensiveProduct(): List<SecondMostExpensive> {
        return context.transactionResult { transactional ->
            DSL.using(transactional)
                .select(
                    PRODUCT.PRODUCT_LINE,
                    DSL.nthValue(PRODUCT.PRODUCT_NAME, 2).fromLast()
                        .over()
                        .partitionBy(PRODUCT.PRODUCT_LINE)
                        .orderBy(PRODUCT.BUY_PRICE)
                        .rangeBetweenUnboundedPreceding()
                        .andUnboundedFollowing()
                        .`as`("second_most_expensive")
                ).from(PRODUCT)
                .fetch()
        }.into(SecondMostExpensive::class.java)
    }

    override fun derivedTable1(): Unit {
        context.transaction { transactional ->
            DSL.using(transactional).selectFrom(PRODUCT)
                .where(
                    DSL.row(PRODUCT.PRODUCT_ID, PRODUCT.BUY_PRICE).`in`(
                        DSL.select(ORDERDETAIL.PRODUCT_ID, ORDERDETAIL.PRICE_EACH).from(ORDERDETAIL)
                            .where(ORDERDETAIL.QUANTITY_ORDERED.gt(50))
                    )
                ).fetch()
                .forEach { logger.info("Result: {}", it) }
        }
    }

    override fun derivedTable2(): Unit {
        context.transaction { transactional ->
            val ordered = DSL.select(ORDERDETAIL.PRODUCT_ID, ORDERDETAIL.PRICE_EACH)
                .from(ORDERDETAIL)
                .where(ORDERDETAIL.QUANTITY_ORDERED.gt(20))
            DSL.using(transactional)
                .select(PRODUCT.PRODUCT_LINE, PRODUCT.PRODUCT_NAME, ordered.field(ORDERDETAIL.PRICE_EACH))
                .from(ordered)
                .join(PRODUCT)
                .on(PRODUCT.PRODUCT_ID.eq(ordered.field(ORDERDETAIL.PRODUCT_ID)))
                .fetch()
                .forEach { logger.info("Result: {}", it) }
        }
    }

    override fun getId(instance: Product?): Long? {
        return instance?.productId
    }

    override fun cetProduct(): Unit {
        val officeSchema = "office"
        val tmpProduct = "tmp_product"
        val productId = "product_id"
        val buyPrice = "buy_price"
        val updatedField = "updated"
        val temporalTable = DSL.table(DSL.name(officeSchema, tmpProduct))
        context.transaction { transactional ->
            DSL.using(transactional).createTableIfNotExists(temporalTable)
                .column(productId, SQLDataType.BIGINT)
                .column(buyPrice, SQLDataType.DECIMAL(10, 2))
                .column("new", SQLDataType.VARCHAR(5))
                .column(updatedField, SQLDataType.TIMESTAMPWITHTIMEZONE)
                .`as`(
                    DSL.select(
                        PRODUCT.PRODUCT_ID, PRODUCT.BUY_PRICE, DSL.inline("?"),
                        DSL.inline(null, SQLDataType.TIMESTAMPWITHTIMEZONE)
                    ).from(PRODUCT)
                )
                .withData()
                .execute()
        }

        context.transaction { transactional ->
            val maxBuyPrice = "max_buy_price"
            val cteTable = "product_cte"
            val cteTableObject = DSL.table(cteTable)
            DSL.using(transactional)
                .with(cteTableObject.name, productId, maxBuyPrice)
                .`as`(
                    DSL.select(ORDERDETAIL.PRODUCT_ID, DSL.max(ORDERDETAIL.PRICE_EACH))
                        .from(ORDERDETAIL)
                        .groupBy(ORDERDETAIL.PRODUCT_ID)
                ).update(temporalTable)
                .set(
                    DSL.field(DSL.name(buyPrice), BigDecimal::class.java),
                    DSL.field(maxBuyPrice, BigDecimal::class.java)
                )
                /*     .set(DSL.field(buyPrice), DSL.coalesce(
                             DSL.field(
                                 DSL.select(DSL.field(DSL.name(maxBuyPrice), BigDecimal::class.java))
                                     .from(cteTableObject)
                                     .where(
                                         cteTableObject.field(productId, Long::class.java)
                                             ?.eq(temporalTable.field(productId, Long::class.java))
                                     )
                             )
                         )
                     )*/
                .set(DSL.field("new", String::class.java), "yes")
                .set(DSL.field(updatedField, OffsetDateTime::class.java), OffsetDateTime.now())
                .from(cteTableObject)
                .where(
                    DSL.field(DSL.name(tmpProduct, productId), Long::class.java)
                        .eq(DSL.field(DSL.name(cteTable, productId), Long::class.java))
                )
                .execute()
        }
    }

    override fun getDetailedProductSales(): List<DetailedProductSales> {
        return context.transactionResult { transactional ->
            val productLinesCountTable = "cte_productline_counts"
            val productLineSalesTable = "cte_productlineSales"
            val productCount = "product_count"
            val productDescription = "description"
            val productName = "product_name"
            val sales = "sales"
            val productLineColumn = "product_line"

            DSL.using(transactional)
                .with(productLinesCountTable)
                .`as`(
                    DSL.select(
                        PRODUCTLINE.PRODUCT_LINE, PRODUCT.CODE,
                        DSL.count(PRODUCT.PRODUCT_ID).`as`(productCount),
                        PRODUCTLINE.TEXT_DESCRIPTION.`as`(productDescription)
                    ).from(PRODUCTLINE).join(PRODUCT)
                        .on(PRODUCTLINE.PRODUCT_LINE.eq(PRODUCT.PRODUCT_LINE).and(PRODUCTLINE.CODE.eq(PRODUCT.CODE)))
                        .groupBy(PRODUCTLINE.PRODUCT_LINE, PRODUCT.CODE, PRODUCTLINE.TEXT_DESCRIPTION)
                )
                .with(productLineSalesTable)
                .`as`(
                    DSL.select(
                        PRODUCT.PRODUCT_LINE,
                        DSL.sum(ORDERDETAIL.QUANTITY_ORDERED).mul(ORDERDETAIL.PRICE_EACH).`as`(sales)
                    ).from(PRODUCT)
                        .join(ORDERDETAIL)
                        .on(PRODUCT.PRODUCT_ID.eq(ORDERDETAIL.PRODUCT_ID))
                        .groupBy(PRODUCT.PRODUCT_LINE, ORDERDETAIL.PRICE_EACH)
                )
                .select(
                    DSL.field(DSL.name(productLinesCountTable, productLineColumn)),
                    DSL.field(DSL.name(productLinesCountTable, "code")),
                    DSL.field(DSL.name(productLinesCountTable, productCount)),
                    DSL.field(DSL.name(productLinesCountTable, productDescription)),
                    DSL.sum(DSL.field(DSL.name(productLineSalesTable, sales), BigDecimal::class.java)).`as`(sales)
                ).from(DSL.table(DSL.name(productLinesCountTable)))
                .join(DSL.table(DSL.name(productLineSalesTable)))
                .on(
                    DSL.field(DSL.name(productLinesCountTable, productLineColumn))
                        .eq(DSL.field(DSL.name(productLineSalesTable, productLineColumn)))
                )
                .groupBy(
                    DSL.field(DSL.name(productLinesCountTable, productLineColumn)),
                    DSL.field(DSL.name(productLinesCountTable, "code")),
                    DSL.field(DSL.name(productLinesCountTable, productCount)),
                    DSL.field(DSL.name(productLinesCountTable, productDescription))
                )
                .orderBy(DSL.field(DSL.name(productLinesCountTable, productLineColumn)))
                .fetch()
        }.into(DetailedProductSales::class.java)
    }

    override fun getFracturedProductPrice(productId: Long, fraction: Float): Float {
        return context.transactionResult { transactional ->
            val salePrice = SalePrice()
            salePrice.setListPrice(
                DSL.field(
                    DSL.select(PRODUCT.MSRP.coerce(Float::class.java))
                        .from(PRODUCT).where(PRODUCT.PRODUCT_ID.eq(productId))
                )
            )
            salePrice.setQuantity(
                DSL.field(
                    DSL.select(PRODUCT.QUANTITY_IN_STOCK).from(PRODUCT).where(PRODUCT.PRODUCT_ID.eq(productId))
                )
            )
            salePrice.setFractionOfPrice(fraction)
            salePrice.execute(DSL.using(transactional).configuration())
            salePrice
        }?.returnValue ?: Float.NaN
    }

    override fun getFracturedProductPrice2(productId: Long, fraction: Float): Float {
        return context.transactionResult { transactional ->
            DSL.using(transactional).fetchValue(
                salePrice(
                    DSL.field(
                        DSL.select(PRODUCT.QUANTITY_IN_STOCK).from(PRODUCT).where(PRODUCT.PRODUCT_ID.eq(productId))
                    ),
                    DSL.field(
                        DSL.select(PRODUCT.MSRP.coerce(Float::class.java)).from(PRODUCT)
                            .where(PRODUCT.PRODUCT_ID.eq(productId))
                    ),
                    DSL.value(fraction)
                )
            ) ?: Float.NaN
        }
    }

    override fun overrideMsrps(debit: Int): List<UpdatedProducts> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                PRODUCT.PRODUCT_ID,
                PRODUCT.PRODUCT_NAME,
                PRODUCT.MSRP.`as`("obsolete_msrp"),
                updateMsrp(PRODUCT.PRODUCT_ID, DSL.inline(debit)).coerce(BigDecimal::class.java).`as`("updated_msrp")
            ).from(PRODUCT).fetch()
        }.into(UpdatedProducts::class.java)
    }

    override fun getFunctionAsTable(productType: ProductLines): List<ProductAsTable> {
        return context.transactionResult { transactional ->
            DSL.using(transactional).selectFrom(PRODUCT_OF_PRODUCT_LINE.call(productType.description))
                .fetch()
        }.into(ProductAsTable::class.java)
    }

    override fun getCosTam(): Unit {
        val productLine = ProductLines.CLASSIC_CARS
        context.transaction { transactional ->
            DSL.using(transactional).select(PRODUCT.PRODUCT_ID, PRODUCT.PRODUCT_NAME, PRODUCT.BUY_PRICE)
                .from(PRODUCT)
                .where(PRODUCT.BUY_PRICE.coerce(BigDecimal::class.java)
                    .gt(getAvgPriceByProductLine(context.configuration(), productLine.description))
                    .and(PRODUCT.PRODUCT_LINE.eq(productLine))
                ).fetch()
                .forEach { logger.info("Result: ${it}") }
        }
    }
}