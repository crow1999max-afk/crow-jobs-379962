package com.crowbuilt.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.provider.FontRequest
import androidx.core.provider.FontsContractCompat

/** نظام تصميم الغراب: هوية داكنة فخمة، RTL، Material 3 بروحه،
 *  خط عربي مميز (Cairo/Tajawal OFL يُدمج في res/font عند توفره،
 *  وإلا خط النظام العربي بوزن واضح). */
object CrowDesign {
    val bg = Color.rgb(11, 5, 7)
    val surface = Color.rgb(28, 16, 22)
    val surfaceHigh = Color.rgb(42, 24, 32)
    val accent = Color.rgb(224, 27, 60)
    val gold = Color.rgb(212, 175, 55)
    val text = Color.WHITE
    val dim = Color.rgb(190, 175, 182)
    val success = Color.rgb(155, 231, 196)
    const val spaceS = 8; const val spaceM = 16; const val spaceL = 24
    const val radius = 20f; const val touchMin = 48
    // Real distinctive Arabic font: Cairo (OFL) via Google
    // Fonts downloadable provider; system Arabic until it
    // arrives / if the provider is unavailable. Never fake.
    var arabicFont: Typeface =
        Typeface.create("sans-serif-medium", Typeface.NORMAL)
    var arabicFontBold: Typeface =
        Typeface.create("sans-serif-medium", Typeface.BOLD)
    fun loadArabicFont(context: Context) {
        try {
            val request = FontRequest(
                "com.google.android.gms.fonts",
                "com.google.android.gms",
                "name=Cairo&weight=400&italic=0",
                androidx.core.R.array
                    .com_google_android_gms_fonts_certs)
            FontsContractCompat.requestFont(context, request,
                object : FontsContractCompat.FontRequestCallback() {
                    override fun onTypefaceRetrieved(
                        typeface: Typeface) {
                        arabicFont = typeface
                        arabicFontBold = Typeface.create(
                            typeface, Typeface.BOLD)
                    }
                    override fun onTypefaceRequestFailed(
                        reason: Int) { }
                }, Handler(Looper.getMainLooper()))
        } catch (e: Exception) { }
    }
    /** Real drawn vector-style icons (never emoji, never a
     *  blank box): image, search, home, heart, cart, chart,
     *  history, star, settings, spark. */
    fun iconDrawable(kind: String, sizePx: Int = 56): Drawable {
        return object : Drawable() {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
                .apply { color = Color.WHITE
                    style = Paint.Style.STROKE
                    strokeWidth = sizePx * 0.09f
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND }
            private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
                .apply { color = gold
                    style = Paint.Style.FILL }
            override fun draw(canvas: Canvas) {
                val w = bounds.width().toFloat()
                val h = bounds.height().toFloat()
                val u = minOf(w, h) / 24f
                fun pt(x: Float, y: Float) =
                    android.graphics.PointF(x * u, y * u)
                when (kind) {
                    "search" -> {
                        canvas.drawCircle(10.5f * u, 10.5f * u,
                            6.5f * u, paint)
                        canvas.drawLine(15.5f * u, 15.5f * u,
                            21f * u, 21f * u, paint) }
                    "home" -> {
                        val p = Path()
                        p.moveTo(3f * u, 11f * u)
                        p.lineTo(12f * u, 3f * u)
                        p.lineTo(21f * u, 11f * u)
                        p.lineTo(19f * u, 11f * u)
                        p.lineTo(19f * u, 21f * u)
                        p.lineTo(5f * u, 21f * u)
                        p.lineTo(5f * u, 11f * u)
                        p.close(); canvas.drawPath(p, paint) }
                    "heart" -> {
                        val p = Path()
                        p.moveTo(12f * u, 20f * u)
                        p.cubicTo(4f * u, 14f * u, 3f * u,
                            9f * u, 6.5f * u, 5.5f * u)
                        p.cubicTo(9f * u, 3f * u, 12f * u,
                            5f * u, 12f * u, 7f * u)
                        p.cubicTo(12f * u, 5f * u, 15f * u,
                            3f * u, 17.5f * u, 5.5f * u)
                        p.cubicTo(21f * u, 9f * u, 20f * u,
                            14f * u, 12f * u, 20f * u)
                        canvas.drawPath(p, paint) }
                    "cart" -> {
                        canvas.drawLine(2f * u, 3f * u,
                            5f * u, 3f * u, paint)
                        canvas.drawLine(5f * u, 3f * u,
                            7f * u, 16f * u, paint)
                        canvas.drawLine(7f * u, 16f * u,
                            19f * u, 16f * u, paint)
                        canvas.drawLine(19f * u, 16f * u,
                            21f * u, 7f * u, paint)
                        canvas.drawLine(5.5f * u, 7f * u,
                            21f * u, 7f * u, paint)
                        canvas.drawCircle(8f * u, 20f * u,
                            1.6f * u, fill)
                        canvas.drawCircle(17f * u, 20f * u,
                            1.6f * u, fill) }
                    "chart" -> {
                        canvas.drawLine(4f * u, 20f * u,
                            20f * u, 20f * u, paint)
                        listOf(7f to 12f, 12f to 6f, 17f to 15f)
                            .forEach { (x, top) ->
                                canvas.drawLine(x * u, 20f * u,
                                    x * u, top * u, paint) } }
                    "history" -> {
                        canvas.drawArc(RectF(4f * u, 4f * u,
                            20f * u, 20f * u), 40f, 300f,
                            false, paint)
                        canvas.drawLine(12f * u, 8f * u,
                            12f * u, 12f * u, paint)
                        canvas.drawLine(12f * u, 12f * u,
                            16f * u, 14f * u, paint) }
                    "star" -> {
                        val p = Path()
                        for (i in 0 until 10) {
                            val r = if (i % 2 == 0) 9f else 4f
                            val a = Math.toRadians(
                                -90.0 + i * 36.0)
                            val x = 12f + r *
                                kotlin.math.cos(a).toFloat()
                            val y = 12f + r *
                                kotlin.math.sin(a).toFloat()
                            if (i == 0) p.moveTo(x * u, y * u)
                            else p.lineTo(x * u, y * u) }
                        p.close(); canvas.drawPath(p, fill) }
                    "image" -> {
                        canvas.drawRoundRect(RectF(3f * u,
                            5f * u, 21f * u, 19f * u),
                            2f * u, 2f * u, paint)
                        canvas.drawCircle(8.5f * u, 10f * u,
                            1.8f * u, fill)
                        val p = Path()
                        p.moveTo(4f * u, 18f * u)
                        p.lineTo(10f * u, 12f * u)
                        p.lineTo(14f * u, 16f * u)
                        p.lineTo(17f * u, 13f * u)
                        p.lineTo(20f * u, 18f * u)
                        canvas.drawPath(p, paint) }
                    else -> {
                        val p = Path()
                        p.moveTo(12f * u, 2f * u)
                        p.lineTo(14.5f * u, 9.5f * u)
                        p.lineTo(22f * u, 12f * u)
                        p.lineTo(14.5f * u, 14.5f * u)
                        p.lineTo(12f * u, 22f * u)
                        p.lineTo(9.5f * u, 14.5f * u)
                        p.lineTo(2f * u, 12f * u)
                        p.lineTo(9.5f * u, 9.5f * u)
                        p.close(); canvas.drawPath(p, fill) }
                }
            }
            override fun setAlpha(alpha: Int) {
                paint.alpha = alpha; fill.alpha = alpha }
            override fun setColorFilter(
                cf: android.graphics.ColorFilter?) {
                paint.colorFilter = cf; fill.colorFilter = cf }
            override fun getOpacity(): Int =
                android.graphics.PixelFormat.TRANSLUCENT
            override fun getIntrinsicWidth() = sizePx
            override fun getIntrinsicHeight() = sizePx
        }
    }
    fun card(): GradientDrawable = GradientDrawable().apply {
        setColor(surface); cornerRadius = radius
        setStroke(2, Color.rgb(70, 38, 48))
    }
    fun primary(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(accent, Color.rgb(150, 10, 45))).apply {
        cornerRadius = radius }
    fun ghost(): GradientDrawable = GradientDrawable().apply {
        setColor(surfaceHigh); cornerRadius = radius
        setStroke(2, Color.rgb(90, 48, 62)) }
    fun input(): GradientDrawable = GradientDrawable().apply {
        setColor(Color.rgb(20, 10, 14)); cornerRadius = 14f
        setStroke(2, Color.rgb(90, 48, 62)) }
    fun hero(): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.rgb(94, 10, 28), accent,
            Color.rgb(212, 175, 55))).apply { cornerRadius = 28f }
    fun chip(active: Boolean): GradientDrawable =
        GradientDrawable().apply {
            setColor(if (active) accent else surfaceHigh)
            cornerRadius = 999f
            setStroke(2, if (active) gold
                else Color.rgb(90, 48, 62)) }
    fun art(seed: Int): GradientDrawable {
        val palettes = arrayOf(
            intArrayOf(Color.rgb(94,10,28), accent),
            intArrayOf(Color.rgb(20,40,80), Color.rgb(40,140,220)),
            intArrayOf(Color.rgb(60,30,110), Color.rgb(160,90,255)),
            intArrayOf(Color.rgb(10,80,60), Color.rgb(40,200,150)),
            intArrayOf(Color.rgb(120,70,10), gold),
            intArrayOf(Color.rgb(90,20,70), Color.rgb(255,90,170)))
        val pair = palettes[Math.abs(seed) % palettes.size]
        return GradientDrawable(
            GradientDrawable.Orientation.TL_BR, pair).apply {
            cornerRadius = radius } }
    fun rtl(view: View) { view.layoutDirection = View.LAYOUT_DIRECTION_RTL }
}
