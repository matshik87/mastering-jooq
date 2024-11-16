package org.packt.jooq.model.batch

import jakarta.persistence.Column
import java.time.LocalDateTime

data class BatchWar(
    @Column(name = "batch_id") val id: Long?,
    val key: String?,
    val value: Int?,
    val version: Int?,
    val creationDate: LocalDateTime?,
    val updateDate: LocalDateTime?
)