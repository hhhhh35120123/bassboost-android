package com.wachirawit.bassboost

import kotlin.math.ln

/** พรีเซ็ต: ค่าเพิ่มเบส, ความดัง (dB) และกราฟ EQ เป็น dB ตามความถี่ */
data class Preset(val name: String, val bass: Int, val loudDb: Int, val curve: (Int) -> Double)

private fun lerp(hz: Int, pts: List<Pair<Int, Double>>): Double {
    if (hz <= pts.first().first) return pts.first().second
    if (hz >= pts.last().first) return pts.last().second
    for (k in 0 until pts.size - 1) {
        val (f0, g0) = pts[k]; val (f1, g1) = pts[k + 1]
        if (hz in f0..f1) {
            val t = (ln(hz.toDouble()) - ln(f0.toDouble())) / (ln(f1.toDouble()) - ln(f0.toDouble()))
            return g0 + (g1 - g0) * t
        }
    }
    return 0.0
}

val PRESETS = listOf(
    Preset("แบน", 0, 0) { 0.0 },
    Preset("เบสหนัก", 60, 4) { lerp(it, listOf(60 to 8.0, 230 to 3.0, 900 to -1.0, 3600 to 1.0, 14000 to 2.0)) },
    Preset("เบสสุดๆ", 100, 6) { lerp(it, listOf(60 to 12.0, 230 to 5.0, 900 to -2.0, 3600 to 1.0, 14000 to 3.0)) },
    Preset("ฮิปฮอป", 70, 4) { lerp(it, listOf(60 to 9.0, 230 to 4.0, 900 to -1.0, 3600 to 2.0, 14000 to 3.0)) },
    Preset("ลูกทุ่ง/หมอลำ", 50, 4) { lerp(it, listOf(60 to 5.0, 230 to 4.0, 900 to 1.0, 3600 to 3.0, 14000 to 1.0)) },
    Preset("เสียงร้องชัด", 15, 3) { lerp(it, listOf(60 to -1.0, 230 to 0.0, 900 to 3.0, 3600 to 4.0, 14000 to 1.0)) },
)
