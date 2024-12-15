package org.packt.jooq.model.bindings

import org.jooq.Binding
import org.jooq.BindingGetResultSetContext
import org.jooq.BindingGetSQLInputContext
import org.jooq.BindingGetStatementContext
import org.jooq.BindingRegisterContext
import org.jooq.BindingSQLContext
import org.jooq.BindingSetSQLOutputContext
import org.jooq.BindingSetStatementContext
import org.jooq.Converter
import org.jooq.conf.ParamType
import org.jooq.impl.DSL
import org.packt.jooq.model.converters.Point2DConverter
import java.awt.geom.Point2D
import java.sql.SQLFeatureNotSupportedException
import java.sql.Types
import java.util.*

class Point2DBinding : Binding<Any, Point2D> {
    override fun converter(): Converter<Any, Point2D> {
        return Point2DConverter()
    }

    override fun sql(ctx: BindingSQLContext<Point2D>?) {
        ctx.let {
            val render = it!!.render()
            if (render.paramType() == ParamType.INLINED) {
                render.sql("ST_PointFromText(")
                        .visit(DSL.inline(ctx!!.convert(converter()).value()))
                        .sql(")")
            } else {
                render.sql("ST_PointFromText(?)")
            }
        }
    }

    override fun register(ctx: BindingRegisterContext<Point2D>?) {
        ctx!!.statement().registerOutParameter(ctx.index(), Types.BLOB)
    }

    override fun set(ctx: BindingSetStatementContext<Point2D>?) {
        ctx!!.statement().setString(ctx.index(), Objects.toString(ctx.convert(converter()).value(), null))
    }

    override fun set(ctx: BindingSetSQLOutputContext<Point2D>?) {
        throw SQLFeatureNotSupportedException("Not supported yet.")
    }

    override fun get(ctx: BindingGetResultSetContext<Point2D>?) {
        ctx!!.convert(converter()).value(ctx.resultSet().getBlob(ctx.index()))
    }

    override fun get(ctx: BindingGetStatementContext<Point2D>?) {
        ctx!!.convert(converter()).value(ctx.statement().getBlob(ctx.index()))
    }

    override fun get(ctx: BindingGetSQLInputContext<Point2D>?) {
        throw SQLFeatureNotSupportedException("Not supported yet.")
    }
}