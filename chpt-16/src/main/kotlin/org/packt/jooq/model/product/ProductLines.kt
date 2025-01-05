package org.packt.jooq.model.product

import com.fasterxml.jackson.annotation.JsonValue
import org.packt.jooq.model.error.ResourceNotFoundException

enum class ProductLines(@get:JsonValue val description: String) {
    CLASSIC_CARS("Classic Cars"),
    TRAINS("Trains"),
    PLAINS("Planes"),
    TRUCKS_AND_BUSSES("Trucks and Buses"),
    MOTORCYCLES("Motorcycles"),
    VINTAGE_CARS("Vintage Cars"),
    VESSELS("Ships");

    companion object {
        fun fromString(description: String): ProductLines = entries.firstOrNull { it.description == description }
            ?: throw ResourceNotFoundException("Unsupported product line: [$description]")
    }
}