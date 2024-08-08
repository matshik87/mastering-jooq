package org.packt.jooq.repository.views

import org.packt.jooq.model.views.CustomerWithOffice

interface ViewsRepository {
    fun getAllCustomersWithOffices(): List<CustomerWithOffice>
    fun getAllCustomersWithOfficesUsingSynthKey(): List<CustomerWithOffice>
}