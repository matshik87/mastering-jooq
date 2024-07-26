package org.packt.jooq.repository.extractions

import org.jooq.*
import org.jooq.impl.DSL
import org.packt.jooq.model.schema.tables.references.DEPARTMENT
import org.packt.jooq.model.schema.tables.references.OFFICE
import org.packt.jooq.model.schema.tables.references.PRODUCT
import org.packt.jooq.model.schema.tables.references.PRODUCTLINE
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Repository
import java.io.StringWriter

@Repository
class ExtractionsRepositoryImpl(private val context: DSLContext) : ExtractionsRepository {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    override fun extractProductsAsString(): String {
        logger.info("Returning result in text format")
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                PRODUCTLINE.PRODUCT_LINE,
                PRODUCT.PRODUCT_NAME, PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_DESCRIPTION
            )
                .from(PRODUCTLINE)
                .join(PRODUCT).onKey()
                .fetch()
                .format()
        }
    }

    override fun extractProductsAsString2(): String {
        logger.info("Returning result in text format with buffered writter")
        return StringWriter().use { writer ->
            context.transactionResult { transactional ->
                DSL.using(transactional).select(
                    PRODUCTLINE.PRODUCT_LINE,
                    PRODUCT.PRODUCT_NAME, PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_DESCRIPTION
                )
                    .from(PRODUCTLINE)
                    .join(PRODUCT).onKey()
                    .fetch()
                    .format(writer, TXTFormat().maxRows(25).minColWidth(20))
            }
            writer.toString()
        }
    }

    override fun extractProductsAsJson(): String {
        logger.info("Retrieving products as json")
        return context.transactionResult { transactional ->
            fetchProductLines(transactional)
                .formatJSON(JSONFormat().header(false).indent(4).newline("\n"))
        }
    }

    override fun extractCsv(): String {
        logger.info("Extracting departments as csv")
        return context.transactionResult { transactional ->
            DSL.using(transactional).select(
                OFFICE.CITY, OFFICE.COUNTRY, DEPARTMENT.DEPARTMENT_ID.`as`("dept_id"),
                DEPARTMENT.NAME.`as`("dept_name")
            )
                .from(DEPARTMENT)
                .join(OFFICE).on(DEPARTMENT.OFFICE_CODE.eq(OFFICE.OFFICE_CODE))
                .fetchLazy()
                .formatCSV(
                    CSVFormat().header(true)
                        .delimiter("|")
                        .quoteString("'")
                        .nullString("{null}")
                )
        }
    }

    private fun fetchProductLines(transactional: Configuration?) = DSL.using(transactional).select(
        PRODUCTLINE.PRODUCT_LINE,
        PRODUCT.PRODUCT_NAME, PRODUCT.PRODUCT_VENDOR, PRODUCT.PRODUCT_DESCRIPTION
    )
        .from(PRODUCTLINE)
        .join(PRODUCT).onKey()
        .forShare()
        .fetch()
}