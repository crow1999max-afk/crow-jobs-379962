package com.crowbuilt.app

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Luxury multi-screen navigation shell: home, searchable
 *  history and settings behind a bottom navigation bar. */
object CrowNav {
    private val bg = Color.rgb(11, 5, 7)
    private val surface = Color.rgb(28, 16, 22)
    private val surfaceHigh = Color.rgb(42, 24, 32)
    private val accent = Color.rgb(224, 27, 60)
    private val gold = Color.rgb(212, 175, 55)
    private val text = Color.WHITE
    private val dim = Color.rgb(190, 175, 182)
    private val arabicFont: Typeface =
        Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val arabicFontBold: Typeface =
        Typeface.create("sans-serif-medium", Typeface.BOLD)
    private val screens = listOf("الرئيسية", "السجل", "الإعدادات")
    private val screenIcons = listOf("✦", "◷", "⚙")

    private fun navCard(active: Boolean = false) =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            if (active) intArrayOf(accent,
                Color.rgb(150, 10, 45))
            else intArrayOf(surface, surfaceHigh)).apply {
            cornerRadius = 20f
            setStroke(2, if (active) gold
                else Color.rgb(90, 48, 62)) }

    private fun chip(active: Boolean) = GradientDrawable()
        .apply {
            setColor(if (active) accent else surfaceHigh)
            cornerRadius = 999f
            setStroke(2, if (active) gold
                else Color.rgb(90, 48, 62)) }

    private fun label(ctx: Context, t: String,
                      size: Float = 16f,
                      color: Int = dim,
                      bold: Boolean = false) =
        TextView(ctx).apply {
            text = t; textSize = size; setTextColor(color)
            typeface = if (bold) arabicFontBold else arabicFont
            setPadding(0, 10, 0, 6) }

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences("crow_nav",
            Context.MODE_PRIVATE)

    private fun history(ctx: Context): List<String> =
        prefs(ctx).getString("opens", "")!!.split("\n")
            .filter { it.isNotBlank() }

    private fun recordOpen(ctx: Context) {
        val stamp = SimpleDateFormat(
            "yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val items = (listOf("فتح التطبيق — " + stamp) +
            history(ctx)).take(60)
        prefs(ctx).edit()
            .putString("opens", items.joinToString("\n"))
            .apply()
    }

    private fun motionOn(ctx: Context): Boolean =
        prefs(ctx).getBoolean("motion", true)

    private fun animateIn(ctx: Context, view: View) {
        if (!motionOn(ctx)) return
        view.alpha = 0f; view.translationY = 42f
        view.animate().alpha(1f).translationY(0f)
            .setDuration(420).start()
    }

    private fun historyScreen(ctx: Context): View {
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg); setPadding(36, 44, 36, 36) }
        root.addView(label(ctx, "السجل", 28f, text, true))
        val search = EditText(ctx).apply {
            hint = "ابحث في السجل…"
            setTextColor(text); setHintTextColor(dim)
            background = chip(false); typeface = arabicFont
            setPadding(28, 22, 28, 22) }
        val listBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL }
        fun render(filter: String) {
            listBox.removeAllViews()
            val shown = history(ctx).filter {
                filter.isBlank() ||
                    it.contains(filter, ignoreCase = true) }
            if (shown.isEmpty()) {
                val empty = LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    background = navCard()
                    setPadding(40, 56, 40, 56)
                    gravity = Gravity.CENTER }
                empty.addView(label(ctx, "✦", 38f, gold, true)
                    .apply { gravity = Gravity.CENTER })
                empty.addView(label(ctx,
                    "لا عناصر بعد — سجلّك يظهر هنا",
                    17f, text, true)
                    .apply { gravity = Gravity.CENTER })
                listBox.addView(empty); animateIn(ctx, empty)
            }
            shown.forEachIndexed { i, item ->
                val card = LinearLayout(ctx).apply {
                    orientation = LinearLayout.HORIZONTAL
                    background = navCard()
                    setPadding(24, 20, 24, 20)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                        .apply { setMargins(0, 8, 0, 8) } }
                card.addView(label(ctx, "◷", 20f, gold, true))
                card.addView(label(ctx, "  " + item, 16f, text))
                listBox.addView(card); animateIn(ctx, card) }
        }
        root.addView(search)
        root.addView(Button(ctx).apply {
            text = "بحث"; textSize = 17f
            typeface = arabicFontBold; setTextColor(text)
            background = navCard(true)
            setOnClickListener {
                render(search.text.toString().trim()) } })
        root.addView(ScrollView(ctx).apply { addView(listBox) },
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        render("")
        return root
    }

    private fun settingsScreen(ctx: Context): View {
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg); setPadding(36, 44, 36, 36) }
        root.addView(label(ctx, "الإعدادات", 28f, text, true))
        val about = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = navCard(); setPadding(28, 24, 28, 24) }
        about.addView(label(ctx, "Vireo", 22f, text, true))
        about.addView(label(ctx,
            "تجربة فخمة سريعة بخط عربي وتصميم داكن أنيق.",
            16f, dim))
        root.addView(about); animateIn(ctx, about)
        lateinit var motionBtn: Button
        motionBtn = Button(ctx).apply {
            textSize = 17f; typeface = arabicFontBold
            setTextColor(text); background = navCard()
            fun refresh() {
                text = if (motionOn(ctx))
                    "✓ التأثيرات الحركية مفعّلة"
                else "التأثيرات الحركية متوقفة" }
            refresh()
            setOnClickListener {
                prefs(ctx).edit()
                    .putBoolean("motion", !motionOn(ctx))
                    .apply(); refresh() } }
        root.addView(motionBtn)
        root.addView(Button(ctx).apply {
            text = "مسح السجل"; textSize = 17f
            typeface = arabicFontBold; setTextColor(text)
            background = navCard()
            setOnClickListener {
                prefs(ctx).edit().remove("opens").apply()
                Toast.makeText(ctx, "انمسح السجل ✓",
                    Toast.LENGTH_SHORT).show() } })
        return root
    }

    /** Wrap the app's home view in bottom navigation with
     *  real history/settings screens. */
    fun wrap(activity: Activity, home: View): View {
        recordOpen(activity)
        val frame = FrameLayout(activity)
        val pages = listOf(home, historyScreen(activity),
            settingsScreen(activity))
        pages.forEachIndexed { i, page ->
            page.visibility =
                if (i == 0) View.VISIBLE else View.GONE
            frame.addView(page, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT)) }
        val bottomBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(surface)
            setPadding(16, 12, 16, 20) }
        val tabs = mutableListOf<Button>()
        fun showScreen(index: Int) {
            pages.forEachIndexed { i, page ->
                page.visibility = if (i == index)
                    View.VISIBLE else View.GONE }
            animateIn(activity, pages[index])
            tabs.forEachIndexed { i, tab ->
                tab.background = chip(i == index) } }
        screens.forEachIndexed { i, name ->
            val tab = Button(activity).apply {
                text = screenIcons[i] + " " + name
                textSize = 15f; typeface = arabicFontBold
                setTextColor(text); background = chip(i == 0)
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { setMargins(6, 0, 6, 0) }
                setOnClickListener { showScreen(i) } }
            tabs += tab; bottomBar.addView(tab) }
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            addView(frame, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
            addView(bottomBar) }
    }
}
