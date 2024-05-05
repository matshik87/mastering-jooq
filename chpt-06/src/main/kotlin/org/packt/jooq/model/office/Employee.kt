package org.packt.jooq.model.office

class Employee(
        var employeeNumber: Long?,
        var firstName: String?,
        var lastName: String?,
        var extension: String?,
        var email: String?,
        var officeCode: String?,
        var salary: Int?,
        var commission: Int?,
        var reportsTo: Long?,
        var jobTitle: String?,
        var employeeOfYear: String?,
        var monthlyBonus: String?
) {
    constructor() : this(null, null, null, null, null, null,
            null, null, null, null, null, null)
}