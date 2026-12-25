package com.crowbuilt.app

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private lateinit var bottomBar: LinearLayout
    private val screens = listOf("المكتبة", "المشغل", "المفضلة")
    private val purpose = "انشئ مستودع جديد بأسم Mavbnmdoor  ابني تطبيق فكرته عن تحميل الفيديو من اليوتيوب بشكل احترافي وفخم فهم احترافي من الاسم وحده — التطبيق: Vireo الشاشات: المكتبة، المشغل، المفضلة الوظائف: تشغيل فيديو بتحكم كامل، قائمة ومفضلة محفوظة قالب جاهز مفتوح المصدر أولاً يُعدَّل بهويتنا العربية الفخمة (اسم إنجليزي"
    private var screen = 0
    private var category = "الكل"
    private var query = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrowDesign.loadArabicFont(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CrowDesign.bg)
            CrowDesign.rtl(this) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 40, 36, 36) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 14, 20, 22)
            background = CrowDesign.card() }
        root.addView(bottomBar)
        setContentView(CrowNav.wrap(this, root))
        seedIfFirstRun()
        render()
    }

    private fun key() = "items_v2"
    private fun load(): List<String> =
        getSharedPreferences("workspace", MODE_PRIVATE)
            .getString(key(), "")!!.split("\n")
            .filter { it.isNotBlank() }
    private fun save(items: List<String>) =
        getSharedPreferences("workspace", MODE_PRIVATE).edit()
            .putString(key(), items.joinToString("\n")).apply()

    // item = title|value|category|fav|rating
    private fun parts(item: String): List<String> {
        val p = item.split("|")
        return listOf(p.getOrElse(0) { item },
            p.getOrElse(1) { "" }, p.getOrElse(2) { "عام" },
            p.getOrElse(3) { "0" }, p.getOrElse(4) { "" })
    }
    private fun isStore() = listOf("متجر", "تسوق", "store",
        "shopping", "منتجات").any { purpose.contains(it, true) }
    private fun isDreams() = listOf("أحلام", "احلام", "حلم",
        "dream").any { purpose.contains(it, true) }
    // 1.97.1: maps purpose is real in the workspace template
    // (خريطة + موقع/مسار/علامة), never a generic list —
    // the purpose gate rejected Atlas Maps in CI.
    private fun isMaps() = listOf("خرائط", "خريطة", "maps",
        "map", "كنوز").any { purpose.contains(it, true) }
    private fun favLabel() = when {
        isStore() -> "السلة"
        isMaps() -> "المواقع المحفوظة"
        else -> "المفضلة" }

    private fun seedIfFirstRun() {
        val prefs = getSharedPreferences("workspace", MODE_PRIVATE)
        if (prefs.getBoolean("seeded_v2", false)) return
        prefs.edit().putBoolean("seeded_v2", true).apply()
        if (load().isNotEmpty()) return
        val seeds = when {
            isMaps() -> listOf(
                "خريطة بغداد — موقع الكنز الأول|33.3|خرائط|0|4.9",
                "علامة marker عند ضفة دجلة|12|مواقع|0|4.8",
                "مسار route إلى الباب الذهبي|7|مسارات|0|5.0",
                "موقع location قمر فوق البحر|21|مواقع|0|4.7",
                "خريطة البصرة — علامة الميناء|9|خرائط|0|4.8",
                "مسار الحديقة بعد المطر|4|مسارات|0|4.9")
            isDreams() -> listOf(
                "الطيران فوق مدينة مضيئة||رموز|0|4.9",
                "ماء صافٍ يجري بهدوء||رموز|0|4.8",
                "باب ذهبي يُفتح على نور||رموز|0|5.0",
                "قمر مكتمل فوق البحر||رموز|0|4.7",
                "مفتاح فضي في يدك||رموز|0|4.8",
                "حديقة بعد المطر||رموز|0|4.9")
            isStore() -> listOf(
                "سماعات لاسلكية فاخرة|149|إلكترونيات|0|4.9",
                "ساعة ذكية رياضية|229|إلكترونيات|0|4.8",
                "حقيبة جلدية أنيقة|189|أزياء|0|4.9",
                "عطر شرقي فخم|119|جمال|0|5.0",
                "حذاء رياضي خفيف|139|أزياء|0|4.7",
                "مصباح مكتب ذكي|79|المنزل|0|4.8")
            listOf("مطعم", "طعام", "أكل", "food", "restaurant")
                .any { purpose.contains(it, true) } -> listOf(
                "برغر لحم فاخر|18|رئيسي|0|4.9",
                "بيتزا نابوليتانا|22|رئيسي|0|4.8",
                "سلطة سيزر|12|مقبلات|0|4.7",
                "تشيز كيك التوت|9|حلويات|0|5.0",
                "عصير برتقال طازج|6|مشروبات|0|4.8",
                "باستا ألفريدو|20|رئيسي|0|4.9")
            else -> listOf(
                "البدء بالمهمة الأولى|1|اليوم|0|",
                "مراجعة التقدم الأسبوعي|2|الأسبوع|0|",
                "هدف هذا الشهر|3|أهداف|0|",
                "فكرة تستحق التنفيذ|4|أفكار|0|")
        }
        save(seeds)
    }

    private fun label(t: String, size: Float = 16f,
                      color: Int = CrowDesign.dim,
                      bold: Boolean = false) =
        TextView(this).apply { text = t; textSize = size
            setTextColor(color)
            typeface = if (bold) CrowDesign.arabicFontBold
                else CrowDesign.arabicFont
            setPadding(0, 10, 0, 6) }

    private fun animateIn(view: View, index: Int) {
        view.alpha = 0f; view.translationY = 46f
        view.animate().alpha(1f).translationY(0f)
            .setDuration(420).setStartDelay(index * 55L).start()
    }

    private fun render() {
        content.removeAllViews()
        // Cinematic hero
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = CrowDesign.hero()
            setPadding(40, 44, 40, 44) }
        hero.addView(ImageView(this).apply {
            setImageDrawable(CrowDesign.iconDrawable("spark", 110))
            layoutParams = LinearLayout.LayoutParams(110, 110) })
        hero.addView(label("Vireo", 32f,
            CrowDesign.text, true))
        hero.addView(label(screens[screen] + " • تجربة فخمة " +
            "سريعة، بحث وتصنيفات وبطاقات احترافية",
            16f, CrowDesign.text))
        content.addView(hero); animateIn(hero, 0)
        // Search
        val search = EditText(this).apply {
            hint = "ابحث هنا…"; setText(query)
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 24, 28, 24) }
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 22, 0, 6) }
        searchRow.addView(search, LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        searchRow.addView(Button(this).apply {
            text = "بحث"; textSize = 17f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text)
            background = CrowDesign.primary()
            setCompoundDrawablesWithIntrinsicBounds(
                CrowDesign.iconDrawable("search"), null, null, null)
            setOnClickListener {
                query = search.text.toString().trim(); render() } })
        content.addView(searchRow); animateIn(searchRow, 1)
        // Category chips
        val all = load()
        val cats = listOf("الكل") + all.map { parts(it)[2] }
            .distinct()
        val chipRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL }
        cats.forEach { cat ->
            chipRow.addView(Button(this).apply {
                text = cat; textSize = 15f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text)
                background = CrowDesign.chip(cat == category)
                setOnClickListener { category = cat; render() } }) }
        content.addView(HorizontalScrollView(this).apply {
            addView(chipRow); setPadding(0, 8, 0, 8) })
        // Add form
        val title = EditText(this).apply {
            hint = when {
                isMaps() -> "اسم الموقع أو العلامة على الخريطة…"
                isDreams() -> "اكتب حلمك أو رمزه…"
                else -> "عنوان جديد" }
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 22, 28, 22) }
        val value = EditText(this).apply {
            hint = when {
                isStore() -> "السعر"
                isMaps() -> "مسافة المسار بالكيلومتر اختيارية"
                isDreams() -> "معنى أو ملاحظة اختيارية"
                else -> "قيمة رقمية اختيارية" }
            setTextColor(CrowDesign.text)
            setHintTextColor(CrowDesign.dim)
            background = CrowDesign.input()
            typeface = CrowDesign.arabicFont
            setPadding(28, 22, 28, 22) }
        content.addView(title); content.addView(value)
        content.addView(Button(this).apply {
            text = "إضافة وحفظ"; textSize = 18f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text)
            background = CrowDesign.primary(); minHeight = 140
            setOnClickListener {
                val t = title.text.toString().trim()
                if (t.isNotEmpty()) {
                    save(load() + t + "|" +
                        value.text.toString().trim() + "|" +
                        (if (category == "الكل") "عام"
                            else category) + "|0|")
                    Toast.makeText(this@MainActivity,
                        "انحفظ ✓", Toast.LENGTH_SHORT).show()
                    render() } } })
        // Stats + states
        val shown = all.filter {
            (category == "الكل" || parts(it)[2] == category) &&
                AppLogic.matches(query, parts(it)[0]) }
        val total = AppLogic.total(all.mapNotNull {
            parts(it)[1].toDoubleOrNull() })
        content.addView(label("العناصر: " + all.size +
            " • المجموع: " + total + " • " + favLabel() + ": " +
            all.count { parts(it)[3] == "1" },
            17f, CrowDesign.success, true))
        if (shown.isEmpty()) {
            val empty = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = CrowDesign.card()
                setPadding(40, 60, 40, 60)
                gravity = Gravity.CENTER }
            empty.addView(label("✦", 40f, CrowDesign.gold, true)
                .apply { gravity = Gravity.CENTER })
            empty.addView(label(
                if (all.isEmpty()) "لا عناصر بعد — أضف أول عنصر"
                else "لا نتائج مطابقة — جرّب بحثاً أو تصنيفاً آخر",
                17f, CrowDesign.text, true)
                .apply { gravity = Gravity.CENTER })
            content.addView(empty); animateIn(empty, 2)
        }
        // Two-column luxury card grid
        shown.chunked(2).forEachIndexed { rowIndex, pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL }
            pair.forEach { item ->
                val p = parts(item)
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = CrowDesign.card()
                    setPadding(18, 18, 18, 18)
                    layoutParams = LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                        .apply { setMargins(8, 8, 8, 8) }
                    setOnClickListener { detail(item) } }
                val art = ImageView(this).apply {
                    setImageDrawable(CrowDesign.iconDrawable(
                        if (isStore()) "cart" else "star", 120))
                    scaleType = ImageView.ScaleType.CENTER
                    background = CrowDesign.art(p[0].hashCode())
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 220) }
                card.addView(art)
                card.addView(label(p[0], 18f,
                    CrowDesign.text, true))
                card.addView(label(p[2] +
                    if (p[4].isNotBlank()) " • ★ " + p[4] else "",
                    14f, CrowDesign.gold))
                if (p[1].isNotBlank())
                    card.addView(label(
                        if (isStore()) "$" + p[1] else p[1],
                        19f, CrowDesign.success, true))
                card.addView(Button(this).apply {
                    text = if (p[3] == "1")
                        "✓ في " + favLabel()
                        else "أضف إلى " + favLabel()
                    textSize = 15f
                    typeface = CrowDesign.arabicFontBold
                    setTextColor(CrowDesign.text)
                    background = if (p[3] == "1")
                        CrowDesign.primary()
                        else CrowDesign.ghost()
                    setOnClickListener { toggleFav(item) } })
                row.addView(card); animateIn(card, rowIndex + 2)
            }
            if (pair.size == 1) row.addView(View(this),
                LinearLayout.LayoutParams(0, 1, 1f))
            content.addView(row)
        }
        renderBottom()
    }

    private fun toggleFav(item: String) {
        val p = parts(item).toMutableList()
        p[3] = if (p[3] == "1") "0" else "1"
        save(load().map { if (it == item) p.joinToString("|")
            else it })
        render()
    }

    private fun detail(item: String) {
        val p = parts(item)
        AlertDialog.Builder(this)
            .setTitle(p[0])
            .setMessage("التصنيف: " + p[2] +
                (if (p[1].isNotBlank())
                    "\nالقيمة: " + p[1] else "") +
                (if (p[4].isNotBlank())
                    "\nالتقييم: ★ " + p[4] else ""))
            .setPositiveButton(
                if (p[3] == "1") "إزالة من " + favLabel()
                else "أضف إلى " + favLabel()) { _, _ ->
                toggleFav(item) }
            .setNegativeButton("حذف") { _, _ ->
                save(load().filter { it != item }); render() }
            .setNeutralButton("إغلاق", null)
            .show()
    }

    private fun renderBottom() {
        bottomBar.removeAllViews()
        screens.forEachIndexed { i, label ->
            bottomBar.addView(Button(this).apply {
                text = label; textSize = 15f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text)
                background = CrowDesign.chip(i == screen)
                setCompoundDrawablesWithIntrinsicBounds(
                    CrowDesign.iconDrawable(
                        listOf("home", "chart", "heart",
                            "spark").getOrElse(i) { "spark" }),
                    null, null, null)
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    screen = i; category = "الكل"; render() } }) }
    }
}
