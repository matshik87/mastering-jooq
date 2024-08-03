package org.packt.jooq.model.managers

import jakarta.persistence.Column
import java.util.*

data class ManagerDetails(
    @Column(name = "manager_id") val id: Long?,
    @Column(name = "name") val projectName: String?,
    @Column(name = "start") val projectStart: Date?,
    @Column(name = "end") val projectEnd: Date?,
    @Column(name = "role") val role: String?,
    @Column(name = "type") val projectType: String?,
    @Column(name = "details") val projectDetails: String?
)