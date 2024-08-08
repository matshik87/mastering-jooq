package org.packt.jooq.api.responses

import org.packt.jooq.model.sale.RateTypes
import org.packt.jooq.model.sale.Trends
import org.packt.jooq.model.sale.VatTypes

data class NewSale(var fiscalYear: Int,
                   var sale: Double,
                   var employeeNumber: Long,
                   var rate: RateTypes?,
                   var vat: VatTypes?,
                   var fiscalMonth: Int,
                   var revenueGrowth: Double,
                   var trend: Trends?)
