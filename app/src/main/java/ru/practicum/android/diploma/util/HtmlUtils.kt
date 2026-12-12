package ru.practicum.android.diploma.util

import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.BulletSpan

object HtmlUtils {
    private const val BULLET_GAP_DP = 8

    fun widenBulletGap(source: CharSequence, density: Float): CharSequence {
        if (source !is Spanned) return source

        val builder = SpannableStringBuilder(source)
        val gapPx = (BULLET_GAP_DP * density).toInt()

        builder.getSpans(0, builder.length, BulletSpan::class.java).forEach { span ->
            val start = builder.getSpanStart(span)
            val end = builder.getSpanEnd(span)
            val flags = builder.getSpanFlags(span)

            builder.removeSpan(span)
            builder.setSpan(BulletSpan(gapPx), start, end, flags)
        }

        return builder
    }
}
