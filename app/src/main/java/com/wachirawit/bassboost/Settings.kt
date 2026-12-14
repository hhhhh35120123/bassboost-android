package com.wachirawit.bassboost

import android.content.Context

/** ค่าที่ผู้ใช้ตั้ง เก็บไว้ในเครื่อง */
class Settings(ctx: Context) {
    private val p = ctx.getSharedPreferences("boost", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = p.getBoolean("enabled", false)
        set(v) = p.edit().putBoolean("enabled", v).apply()

    /** เพิ่มเบส 0..100 */
    var bass: Int
        get() = p.getInt("bass", 0)
        set(v) = p.edit().putInt("bass", v).apply()

    /** เพิ่มความดัง หน่วย millibel (100 = 1 dB) */
    var loudMb: Int
        get() = p.getInt("loud", 0)
        set(v) = p.edit().putInt("loud", v).apply()

    fun band(i: Int) = p.getInt("band$i", 0)
    fun setBand(i: Int, mb: Int) = p.edit().putInt("band$i", mb).apply()
}
