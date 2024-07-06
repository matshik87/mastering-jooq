package org.packt.jooq.model.department.department

data class SimpleDepartment(val departmentName: String, val departmentCode: Int, val departmentTopics: Array<String>?) {
    constructor(departmentName: String?, departmentCode: Int?, departmentTopics: String?) :
            this(
                departmentName!!,
                departmentCode!!,
                departmentTopics?.let { it.split(",").map { it.trim() }.toTypedArray() })
}
