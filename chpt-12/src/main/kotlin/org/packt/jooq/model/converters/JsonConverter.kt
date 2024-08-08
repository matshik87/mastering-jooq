package org.packt.jooq.model.converters

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import org.jooq.Converter
import org.jooq.JSON

class JsonConverter : Converter<JSON, JsonNode> {
    override fun from(databaseObject: JSON?): JsonNode {
        return databaseObject.let { ObjectMapper().readTree(it!!.data()) }
    }

    override fun to(userObject: JsonNode?): JSON {
        return userObject.let { JSON.json(it.toString()) }
    }

    override fun fromType(): Class<JSON> {
        return JSON::class.java
    }

    override fun toType(): Class<JsonNode> {
        return JsonNode::class.java
    }
}