package ru.practicum.android.diploma.util.image

import android.graphics.Bitmap
import android.graphics.Canvas
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.ResourceDecoder
import com.bumptech.glide.load.engine.Resource
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapResource
import com.caverock.androidsvg.SVG
import com.caverock.androidsvg.SVGParseException
import java.io.FilterInputStream
import java.io.IOException
import java.io.InputStream

class SvgBitmapDecoder(
    private val bitmapPool: BitmapPool
) : ResourceDecoder<InputStream, Bitmap> {

    override fun handles(source: InputStream, options: Options): Boolean {
        if (!source.markSupported()) return false
        val header = ByteArray(HEADER_SIZE)
        source.mark(header.size)
        try {
            var count = 0
            while (count < header.size) {
                val read = source.read(header, count, header.size - count)
                if (read <= 0) break
                count += read
            }
            return SVG_TAG.containsMatchIn(String(header, 0, count, Charsets.UTF_8))
        } finally {
            source.reset()
        }
    }

    override fun decode(source: InputStream, width: Int, height: Int, options: Options): Resource<Bitmap>? {
        val svg = parse(source)
        val documentWidth = svg.documentWidth
        val documentHeight = svg.documentHeight
        if (svg.documentViewBox == null && validSize(documentWidth) && validSize(documentHeight)) {
            svg.setDocumentViewBox(0f, 0f, documentWidth, documentHeight)
        }
        svg.setDocumentWidth("100%")
        svg.setDocumentHeight("100%")
        val bitmap = bitmapPool.get(
            resolveSize(width, documentWidth),
            resolveSize(height, documentHeight),
            Bitmap.Config.ARGB_8888
        )
        var completed = false
        try {
            svg.renderToCanvas(Canvas(bitmap))
            val resource = BitmapResource.obtain(bitmap, bitmapPool)
            completed = true
            return resource
        } finally {
            if (!completed) bitmapPool.put(bitmap)
        }
    }

    private fun parse(source: InputStream): SVG {
        val stream = object : FilterInputStream(source) {
            override fun close() = Unit
        }
        return try {
            SVG.getFromInputStream(stream)
        } catch (error: SVGParseException) {
            throw IOException("Unable to decode SVG", error)
        }
    }

    private fun validSize(size: Float): Boolean = size.isFinite() && size > 0f

    private fun resolveSize(requested: Int, original: Float): Int = when {
        requested > 0 -> requested.coerceAtMost(MAX_SIZE)
        validSize(original) -> original.toInt().coerceIn(1, MAX_SIZE)
        else -> DEFAULT_SIZE
    }

    private companion object {
        const val HEADER_SIZE = 4096
        const val DEFAULT_SIZE = 256
        const val MAX_SIZE = 2048
        val SVG_TAG = Regex("<(?:[\\w.-]+:)?svg(?:\\s|/|>)")
    }
}
