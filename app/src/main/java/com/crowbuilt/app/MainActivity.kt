package com.crowbuilt.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private var status: TextView? = null
    private var progress: ProgressBar? = null
    private var downloadBtn: Button? = null
    private val qualities = listOf("أفضل جودة", "720p", "480p", "360p", "صوت فقط")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CrowDesign.bg); setPadding(36, 48, 36, 36)
        }
        root.addView(TextView(this).apply {
            text = "Vireo"; textSize = 30f
            setTextColor(CrowDesign.accent); gravity = Gravity.CENTER
        })
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("تحميل", "التحميلات", "السجل").forEachIndexed { i, label ->
            tabs.addView(Button(this).apply {
                text = label; textSize = 17f
                typeface = CrowDesign.arabicFontBold
                setTextColor(CrowDesign.text); background = CrowDesign.ghost()
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { showScreen(i) }
            })
        }
        root.addView(tabs)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(content) })
        setContentView(root); showScreen(0)
    }

    private fun label(t: String, size: Float = 16f, color: Int = CrowDesign.dim) =
        TextView(this).apply { text = t; textSize = size; setTextColor(color)
            setPadding(0, 14, 0, 6) }

    private fun showScreen(i: Int) {
        content.removeAllViews()
        when (i) { 0 -> screenDownload(); 1 -> screenDownloads(); else -> screenHistory() }
    }

    private fun screenDownload() {
        content.addView(label("رابط الفيديو", 18f, CrowDesign.text))
        val urlInput = EditText(this).apply {
            hint = "الصق رابط يوتيوب هنا"; setTextColor(CrowDesign.text)
            background = CrowDesign.input(); setPadding(24, 20, 24, 20)
            setHintTextColor(CrowDesign.dim); setSingleLine(true)
        }
        content.addView(urlInput)
        content.addView(label("الجودة", 18f, CrowDesign.text))
        val quality = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item, qualities)
        }
        content.addView(quality)
        progress = ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progress = 0; visibility = View.GONE
        }
        content.addView(progress)
        status = label("جاهز. نزّل فقط ما تملك حق تنزيله أو يسمح به صاحب الحقوق؛ " +
            "المقاطع الخاصة/المقيدة قد ترفضها يوتيوب ولا نتجاوز حمايتها.")
        content.addView(status)
        downloadBtn = Button(this).apply {
            text = "تحميل"; textSize = 20f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text); background = CrowDesign.primary()
            minHeight = 150
            setOnClickListener {
                startDownload(urlInput.text.toString().trim(),
                    quality.selectedItemPosition)
            }
        }
        content.addView(downloadBtn)
    }

    private fun downloadsDir(): File =
        File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "CrowTube")
            .apply { mkdirs() }

    private fun screenDownloads() {
        val files = downloadsDir().listFiles()?.sortedByDescending { it.lastModified() }
            ?: emptyList()
        if (files.isEmpty()) {
            content.addView(label("لا تحميلات بعد. نزّل أول فيديو من شاشة تحميل."))
            return
        }
        files.forEach { f ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; setPadding(0, 12, 0, 12)
            }
            row.addView(TextView(this).apply {
                text = f.name + "\n" + (f.length() / 1024) + "KB"
                setTextColor(CrowDesign.text); textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            row.addView(Button(this).apply {
                text = "حذف"; setTextColor(CrowDesign.text)
                background = CrowDesign.ghost()
                setOnClickListener { f.delete(); showScreen(1) }
            })
            content.addView(row)
        }
    }

    private fun historyItems(): List<String> =
        getSharedPreferences("crowtube", MODE_PRIVATE)
            .getString("history", "")!!.split("\n").filter { it.isNotBlank() }

    private fun screenHistory() {
        val items = historyItems()
        if (items.isEmpty()) {
            content.addView(label("السجل فارغ بعد."))
            return
        }
        items.forEach { content.addView(label(it, 15f, CrowDesign.text)) }
        content.addView(Button(this).apply {
            text = "مسح السجل"; setTextColor(CrowDesign.text)
            background = CrowDesign.ghost()
            setOnClickListener {
                getSharedPreferences("crowtube", MODE_PRIVATE).edit()
                    .remove("history").apply(); showScreen(2)
            }
        })
    }

    private fun videoId(url: String): String? {
        val m = Regex("(?:v=|youtu\\.be/|shorts/|embed/)([A-Za-z0-9_-]{6,})")
            .find(url) ?: return null
        return m.groupValues[1]
    }

    private data class Fmt(val url: String, val height: Int, val audio: Boolean)

    private fun fetchFormats(id: String): Pair<String, List<Fmt>> {
        val clients = listOf(
            Triple("ANDROID_VR", "1.56.21",
                "com.google.android.apps.youtube.vr.oculus/1.56.21"),
            Triple("ANDROID", "19.09.37", "com.google.android.youtube/19.09.37"),
            Triple("IOS", "19.09.3", "com.google.ios.youtube/19.09.3"))
        var reason = ""
        for ((client, version, ua) in clients) {
            try {
                val body = JSONObject().put("videoId", id).put("context",
                    JSONObject().put("client", JSONObject()
                        .put("clientName", client).put("clientVersion", version)
                        .put("hl", "en").put("gl", "US"))).toString()
                val conn = URL("https://www.youtube.com/youtubei/v1/player" +
                    "?prettyPrint=false").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"; conn.doOutput = true
                conn.connectTimeout = 30000; conn.readTimeout = 30000
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("User-Agent", ua)
                conn.outputStream.use { it.write(body.toByteArray()) }
                val resp = conn.inputStream.bufferedReader().readText()
                conn.disconnect()
                val root = JSONObject(resp)
                val title = root.optJSONObject("videoDetails")
                    ?.optString("title") ?: ""
                val sd = root.optJSONObject("streamingData")
                val out = mutableListOf<Fmt>()
                val muxed = sd?.optJSONArray("formats")
                if (muxed != null) for (i in 0 until muxed.length()) {
                    val f = muxed.getJSONObject(i)
                    if (f.optString("url").isNotBlank())
                        out.add(Fmt(f.optString("url"), f.optInt("height"), false))
                }
                val adaptive = sd?.optJSONArray("adaptiveFormats")
                if (adaptive != null) for (i in 0 until adaptive.length()) {
                    val f = adaptive.getJSONObject(i)
                    if (f.optString("url").isNotBlank() &&
                        f.optString("mimeType").startsWith("audio/mp4"))
                        out.add(Fmt(f.optString("url"), 0, true))
                }
                if (out.isNotEmpty()) return title to out
                reason = root.optJSONObject("playabilityStatus")
                    ?.optString("reason") ?: reason
            } catch (e: Exception) { reason = e.message ?: client }
        }
        throw IllegalStateException("تعذّر جلب بث الفيديو" +
            if (reason.isNotBlank()) " (" + reason + ")" else "" +
            ". قد يكون خاصاً/مقيداً أو يوتيوب منع هذا الجهاز.")
    }

    private fun startDownload(url: String, qualityIndex: Int) {
        val id = videoId(url)
        if (id == null) { status?.text = "رابط يوتيوب غير مفهوم."; return }
        downloadBtn?.isEnabled = false
        progress?.visibility = View.VISIBLE; progress?.progress = 0
        status?.text = "جارٍ جلب معلومات الفيديو…"
        Thread {
            try {
                val (title, formats) = fetchFormats(id)
                val target = listOf(0, 720, 480, 360, -1)[qualityIndex]
                val chosen = if (target == -1)
                    formats.firstOrNull { it.audio }
                else formats.filter { !it.audio }
                    .sortedByDescending { it.height }
                    .firstOrNull { target == 0 || it.height <= target }
                    ?: formats.firstOrNull { !it.audio }
                if (chosen == null)
                    throw IllegalStateException("لا صيغة تنزيل متاحة لهذه الجودة.")
                val safe = title.ifBlank { id }
                    .replace(Regex("[^\\p{L}\\p{N} _-]"), "").take(60)
                    .ifBlank { id }
                val file = File(downloadsDir(),
                    safe + if (chosen.audio) ".m4a" else ".mp4")
                val conn = URL(chosen.url).openConnection() as HttpURLConnection
                conn.connectTimeout = 30000; conn.readTimeout = 120000
                conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) Chrome/131 Mobile Safari/537.36")
                if (conn.responseCode !in 200..299)
                    throw IllegalStateException("فشل التنزيل HTTP " + conn.responseCode)
                val total = conn.contentLengthLong
                var done = 0L
                conn.inputStream.buffered().use { input ->
                    file.outputStream().buffered().use { out ->
                        val buf = ByteArray(1024 * 1024); var r = input.read(buf)
                        while (r > 0) {
                            out.write(buf, 0, r); done += r
                            val pct = if (total > 0) (done * 100 / total).toInt() else 0
                            runOnUiThread {
                                progress?.progress = pct
                                status?.text = "جارٍ التحميل " + pct + "% — " +
                                    (done / 1024) + "KB"
                            }
                            r = input.read(buf)
                        }
                    }
                }
                conn.disconnect()
                if (!file.exists() || file.length() < 10000) {
                    file.delete()
                    throw IllegalStateException("التنزيل لم يكتمل بملف صالح.")
                }
                val entry = title.ifBlank { id } + " — " + file.name +
                    " (" + (file.length() / 1024) + "KB)"
                val prefs = getSharedPreferences("crowtube", MODE_PRIVATE)
                prefs.edit().putString("history",
                    (listOf(entry) + historyItems()).take(100)
                        .joinToString("\n")).apply()
                runOnUiThread {
                    progress?.progress = 100
                    status?.text = "اكتمل التحميل ✓ " + entry +
                        "\nتجده في شاشة التحميلات."
                    downloadBtn?.isEnabled = true
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status?.text = "فشل: " + (e.message ?: "خطأ غير معروف")
                    downloadBtn?.isEnabled = true
                }
            }
        }.start()
    }
}
