package org.packt.jooq.model.managers

import java.util.*

data class IndividualDetails(
    val firstName: String?,
    val lastName: String?,
    val gender: String?,
    val dob: Date?,
    val email: String?,
    val age: Int
)
