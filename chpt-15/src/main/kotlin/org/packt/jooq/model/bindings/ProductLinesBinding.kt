package org.packt.jooq.model.bindings

import org.jooq.*
import org.jooq.conf.ParamType
import org.jooq.impl.DSL
import org.packt.jooq.model.converters.ProductLinesConverter
import org.packt.jooq.model.product.ProductLines
import java.sql.Types

class ProductLinesBinding : Binding<String, ProductLines> {
    companion object {
        val PRODUCT_LINES_CONVERTER = ProductLinesConverter()
    }

    override fun converter(): Converter<String, ProductLines> = PRODUCT_LINES_CONVERTER

    override fun sql(ctx: BindingSQLContext<ProductLines>?) {
        ctx?.let { context ->
            val renderer = context.render()
            when (renderer.paramType()) {
                ParamType.INLINED -> renderer.visit(DSL.inline(context.convert(converter()).value()))
                else -> renderer.sql(context.variable())
            }
        }
    }

    override fun register(ctx: BindingRegisterContext<ProductLines>?) {
        ctx?.let { context -> context.statement().registerOutParameter(context.index(), Types.VARCHAR) }
    }

    override fun set(ctx: BindingSetStatementContext<ProductLines>?) {
        ctx?.let { context ->
            context.statement().setString(context.index(), context.value().description)
        }
    }

    override fun set(ctx: BindingSetSQLOutputContext<ProductLines>?) {
        ctx?.let { context ->
            context.output().writeString(context.value().description)
        }
    }

    override fun get(ctx: BindingGetResultSetContext<ProductLines>?) {
        ctx?.let { context ->
            context.convert(converter()).value(context.resultSet().getString(context.index()))
        }
    }

    override fun get(ctx: BindingGetStatementContext<ProductLines>?) {
        ctx?.let { context ->
            context.convert(converter()).value(context.statement().getString(context.index()))
        }
    }

    override fun get(ctx: BindingGetSQLInputContext<ProductLines>?) {
        ctx?.let { context ->
            context.input().readString()
        }
    }
}