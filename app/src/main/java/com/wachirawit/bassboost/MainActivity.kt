package com.wachirawit.bassboost

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val bg = Color.parseColor("#0E0B14")
    private val panel = Color.parseColor("#1A1524")
    private val ink = Color.parseColor("#F3EEFA")
    private val mute = Color.parseColor("#A89CBB")
    private val acc = Color.parseColor("#FF3D6E")

    private lateinit var s: Settings
    private lateinit var status: TextView
    private lateinit var power: Switch
    private lateinit var bassBar: SeekBar
    private lateinit var bassVal: TextView
    private lateinit var loudBar: SeekBar
    private lateinit var loudVal: TextView
    private val bandBars = mutableListOf<SeekBar>()
    private val bandVals = mutableListOf<TextView>()
    private lateinit var bands: Engine.Bands

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        s = Settings(this)
        window.statusBarColor = bg
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)

        bands = Engine.bands()
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(24), dp(18), dp(32)) }

        root.addView(text("เบสหนัก", 34f, ink, bold = true))
        root.addView(text("เพิ่มเบสและความดังให้ทุกแอพ เช่น YouTube", 15f, mute))

        // สวิตช์เปิด/ปิด
        val powerRow = card()
        power = Switch(this).apply {
            text = "เปิดใช้งาน"; textSize = 20f; setTextColor(ink); typeface = Typeface.DEFAULT_BOLD
            isChecked = s.enabled
            setOnCheckedChangeListener { _, on -> s.enabled = on; toggleService(on) }
        }
        powerRow.addView(power)
        status = text("", 14f, mute)
        powerRow.addView(status)
        root.addView(powerRow)

        // พรีเซ็ต
        root.addView(header("พรีเซ็ต"))
        val row = LinearLayout(this)
        PRESETS.forEach { p ->
            row.addView(Button(this).apply {
                text = p.name; isAllCaps = false; setTextColor(ink); textSize = 15f
                background = round(panel, 14)
                setPadding(dp(16), 0, dp(16), 0)
                setOnClickListener { applyPreset(p) }
            }, LinearLayout.LayoutParams(-2, dp(48)).apply { marginEnd = dp(8) })
        }
        root.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false; addView(row) })

        // เบส
        val bassCard = card()
        bassVal = text("", 16f, acc, bold = true)
        bassCard.addView(labelRow("เพิ่มเบส (Bass Boost)", bassVal))
        bassBar = bar(100, s.bass) { v -> s.bass = v; refresh() }
        bassCard.addView(bassBar)
        root.addView(bassCard)

        // ความดัง
        val loudCard = card()
        loudVal = text("", 16f, acc, bold = true)
        loudCard.addView(labelRow("เพิ่มความดังหูฟัง", loudVal))
        loudBar = bar(15, s.loudMb / 100) { v -> s.loudMb = v * 100; refresh() }
        loudCard.addView(loudBar)
        loudCard.addView(text("ดันเสียงให้ดังกว่าปุ่มเพิ่มเสียงปกติสูงสุด +15 dB ระวังฟังดังนานเกินไป", 13f, mute))
        root.addView(loudCard)

        // EQ
        root.addView(header("อีควอไลเซอร์"))
        val eqCard = card()
        bands.centersHz.forEachIndexed { i, hz ->
            val v = text("", 15f, acc, bold = true)
            bandVals += v
            eqCard.addView(labelRow(if (hz >= 1000) "${hz / 1000} kHz" else "$hz Hz", v))
            val range = bands.maxMb - bands.minMb
            val b = bar(range / 50, (s.band(i) - bands.minMb) / 50) { p -> s.setBand(i, bands.minMb + p * 50); refresh() }
            bandBars += b
            eqCard.addView(b)
        }
        root.addView(eqCard)

        root.addView(Button(this).apply {
            text = "รีเซ็ตทั้งหมด"; isAllCaps = false; setTextColor(ink); background = round(panel, 14)
            setOnClickListener { applyPreset(PRESETS.first()) }
        }, LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(14) })

        root.addView(text(
            "หมายเหตุ: บางรุ่นของมือถือไม่ยอมให้แอพปรับเสียงทั้งระบบ ถ้าเปิดแล้วเสียงใน YouTube ไม่เปลี่ยน " +
            "ให้ปิด EQ อื่นในเครื่อง (เช่น Dolby Atmos, Samsung Sound/Adapt Sound) แล้วลองเปิดใหม่",
            13f, mute
        ).apply { setPadding(0, dp(18), 0, 0) })

        setContentView(ScrollView(this).apply { setBackgroundColor(bg); addView(root) })
        if (s.enabled) toggleService(true)
        refresh()
    }

    private fun applyPreset(p: Preset) {
        s.bass = p.bass; s.loudMb = p.loudDb * 100
        bands.centersHz.forEachIndexed { i, hz ->
            s.setBand(i, (p.curve(hz) * 100).roundToInt().coerceIn(bands.minMb, bands.maxMb))
        }
        bassBar.progress = s.bass
        loudBar.progress = s.loudMb / 100
        bandBars.forEachIndexed { i, b -> b.progress = (s.band(i) - bands.minMb) / 50 }
        refresh()
    }

    private fun toggleService(on: Boolean) {
        val i = Intent(this, BoostService::class.java)
        if (on) startForegroundService(i) else stopService(i)
        power.postDelayed({ refresh() }, 400)
    }

    private fun refresh() {
        bassVal.text = "${s.bass}%"
        loudVal.text = "+${s.loudMb / 100} dB"
        bandVals.forEachIndexed { i, v ->
            val db = s.band(i) / 100.0
            v.text = (if (db > 0) "+" else "") + String.format("%.1f dB", db)
        }
        status.text = when {
            !s.enabled -> "ปิดอยู่"
            !BoostService.ok -> "เครื่องนี้ไม่ยอมให้ปรับเสียงทั้งระบบ ลองปิด EQ อื่นในเครื่องแล้วเปิดใหม่"
            else -> "ทำงานอยู่ เปิด YouTube ได้เลย"
        }
        if (Engine.isActive) Engine.apply(this)
    }

    // ---------- ตัวช่วยสร้างหน้าจอ ----------
    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()
    private fun round(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }
    private fun text(t: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = t; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun header(t: String) = text(t, 20f, ink, bold = true).apply { setPadding(0, dp(20), 0, dp(8)) }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; background = round(panel, 18); setPadding(dp(16), dp(14), dp(16), dp(14))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) }
    }
    private fun labelRow(label: String, value: TextView) = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(text(label, 16f, ink), LinearLayout.LayoutParams(0, -2, 1f))
        addView(value)
    }
    private fun bar(max: Int, value: Int, on: (Int) -> Unit) = SeekBar(this).apply {
        this.max = max; progress = value
        progressTintList = android.content.res.ColorStateList.valueOf(acc)
        thumbTintList = android.content.res.ColorStateList.valueOf(acc)
        minimumHeight = dp(44)
        setPadding(dp(8), dp(12), dp(8), dp(12))
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(b: SeekBar?, p: Int, fromUser: Boolean) { if (fromUser) on(p) }
            override fun onStartTrackingTouch(b: SeekBar?) {}
            override fun onStopTrackingTouch(b: SeekBar?) {}
        })
    }
}
