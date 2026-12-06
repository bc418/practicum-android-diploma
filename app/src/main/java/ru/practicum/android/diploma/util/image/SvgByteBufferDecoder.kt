package ru.practicum.android.diploma.util.image

import android.graphics.Bitmap
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.ResourceDecoder
import com.bumptech.glide.load.engine.Resource
import com.bumptech.glide.util.ByteBufferUtil
import java.nio.ByteBuffer

class SvgByteBufferDecoder(
    private val decoder: SvgBitmapDecoder
) : ResourceDecoder<ByteBuffer, Bitmap> {

    override fun handles(source: ByteBuffer, options: Options): Boolean =
        decoder.handles(ByteBufferUtil.toStream(source.asReadOnlyBuffer()), options)

    override fun decode(source: ByteBuffer, width: Int, height: Int, options: Options): Resource<Bitmap>? =
        decoder.decode(ByteBufferUtil.toStream(source.asReadOnlyBuffer()), width, height, options)
}
