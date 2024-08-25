package org.packt.jooq.model

data class PageIt(val page: Int, val size: Int) {
    fun getOffset() = page * size
}
