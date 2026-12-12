package ru.practicum.android.diploma.util.image

import android.content.Context
import android.graphics.Bitmap
import android.widget.ImageView
import com.bumptech.glide.Glide
import ru.practicum.android.diploma.R
import java.io.InputStream
import java.nio.ByteBuffer

fun Context.registerSvgDecoder() {
    val glide = Glide.get(this)
    val decoder = SvgBitmapDecoder(glide.bitmapPool)
    glide.registry
        .prepend(InputStream::class.java, Bitmap::class.java, decoder)
        .prepend(ByteBuffer::class.java, Bitmap::class.java, SvgByteBufferDecoder(decoder))
}

fun ImageView.loadVacancyLogo(url: String?) {
    Glide.with(this)
        .load(url)
        .placeholder(R.drawable.logo_placeholder_32px)
        .error(R.drawable.logo_placeholder_32px)
        .fallback(R.drawable.logo_placeholder_32px)
        .into(this)
}
