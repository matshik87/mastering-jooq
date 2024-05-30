package org.packt.jooq.model.converters

import com.vividsolutions.jts.geom.Geometry
import com.vividsolutions.jts.io.WKBReader
import org.jooq.Converter
import org.springframework.stereotype.Component
import java.awt.geom.Point2D
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.sql.Blob
import java.text.ParseException

@Component
class Point2DConverter : Converter<Any, Point2D> {
    override fun from(databaseObject: Any?): Point2D {
        return databaseObject.let {
            val blob = it as Blob
            val geometry = getGeometryFromInputStream(blob.binaryStream)
            val coordinate = geometry!!.coordinate
            return Point2D.Double(coordinate.x, coordinate.y)
        }
    }

    override fun to(userObject: Point2D?): Any {
        return userObject.let { "POINT(${it!!.x} ${it.y})" }
    }

    override fun fromType(): Class<Any> {
        return Any::class.java
    }

    override fun toType(): Class<Point2D> {
        return Point2D::class.java
    }

    @Throws(IOException::class, ParseException::class)
    private fun getGeometryFromInputStream(inputStream: InputStream?): Geometry? {
        var dbGeometry: Geometry? = null
        if (inputStream != null) {

            // convert the stream to a byte[] array
            // so it can be passed to the WKBReader
            val buffer = ByteArray(255)
            var bytesRead = 0
            val baos = ByteArrayOutputStream()
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                baos.write(buffer, 0, bytesRead)
            }
            val geometryAsBytes = baos.toByteArray()
            if (geometryAsBytes.size < 5) {
                throw IOException("Invalid geometry inputStream - less than five bytes")
            }

            // first four bytes of the geometry are the SRID,
            // followed by the actual WKB.  Determine the SRID here
            val sridBytes = ByteArray(4)
            System.arraycopy(geometryAsBytes, 0, sridBytes, 0, 4)
            val bigEndian = geometryAsBytes[4].toInt() == 0x00
            var srid = 0
            if (bigEndian) {
                for (i in sridBytes.indices) {
                    srid = (srid shl 8) + (sridBytes[i].toInt() and 0xff)
                }
            } else {
                for (i in sridBytes.indices) {
                    srid += sridBytes[i].toInt() and 0xff shl 8 * i
                }
            }

            // use the JTS WKBReader for WKB parsing
            val wkbReader = WKBReader()

            // copy the byte array, removing the first four SRID bytes
            val wkb = ByteArray(geometryAsBytes.size - 4)
            System.arraycopy(geometryAsBytes, 4, wkb, 0, wkb.size)
            dbGeometry = wkbReader.read(wkb)
            dbGeometry.setSRID(srid)
        }
        return dbGeometry
    }
}