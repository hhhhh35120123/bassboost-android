package com.wachirawit.bassboost

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.util.Log

/** ถือเอฟเฟกต์เสียงทั้งหมด: session 0 = ทั้งระบบ, เลขอื่น = session ที่แอพเล่นเพลงประกาศมา */
object Engine {
    private const val TAG = "BassEngine"
    private const val PRIORITY = 1000

    private class Fx(val eq: Equalizer?, val bass: BassBoost?, val loud: LoudnessEnhancer?) {
        fun release() { eq?.release(); bass?.release(); loud?.release() }
    }

    private val sessions = mutableMapOf<Int, Fx>()

    /** ข้อมูลย่านความถี่ของเครื่อง (อ่านจาก Equalizer จริง หรือค่าเริ่มต้นถ้าอ่านไม่ได้) */
    data class Bands(val centersHz: List<Int>, val minMb: Int, val maxMb: Int)

    fun bands(): Bands {
        sessions.values.firstNotNullOfOrNull { it.eq }?.let { return read(it) }
        return try {
            val e = Equalizer(0, 0)
            val b = read(e); e.release(); b
        } catch (t: Throwable) {
            Bands(listOf(60, 230, 910, 3600, 14000), -1500, 1500)
        }
    }

    private fun read(e: Equalizer): Bands {
        val n = e.numberOfBands.toInt()
        val r = e.bandLevelRange
        return Bands((0 until n).map { e.getCenterFreq(it.toShort()) / 1000 }, r[0].toInt(), r[1].toInt())
    }

    /** คืนค่า true ถ้าเกาะเอฟเฟกต์ได้อย่างน้อยหนึ่งตัว */
    fun attach(ctx: Context, session: Int): Boolean {
        if (sessions.containsKey(session)) return true
        val eq = tryMake { Equalizer(PRIORITY, session) }
        val bass = tryMake { BassBoost(PRIORITY, session) }
        val loud = tryMake { LoudnessEnhancer(session) }
        if (eq == null && bass == null && loud == null) return false
        sessions[session] = Fx(eq, bass, loud)
        apply(ctx)
        return true
    }

    fun detach(session: Int) { sessions.remove(session)?.release() }

    fun releaseAll() { sessions.values.forEach { it.release() }; sessions.clear() }

    val isActive get() = sessions.isNotEmpty()

    fun apply(ctx: Context) {
        val s = Settings(ctx)
        for (fx in sessions.values) {
            safe {
                fx.bass?.let {
                    if (it.strengthSupported) it.setStrength((s.bass * 10).coerceIn(0, 1000).toShort())
                    it.enabled = s.bass > 0
                }
            }
            safe {
                fx.eq?.let { e ->
                    val r = e.bandLevelRange
                    for (i in 0 until e.numberOfBands) {
                        val mb = s.band(i).coerceIn(r[0].toInt(), r[1].toInt())
                        e.setBandLevel(i.toShort(), mb.toShort())
                    }
                    e.enabled = true
                }
            }
            safe {
                fx.loud?.let {
                    it.setTargetGain(s.loudMb)
                    it.enabled = s.loudMb > 0
                }
            }
        }
    }

    private fun <T> tryMake(f: () -> T): T? = try { f() } catch (t: Throwable) { Log.w(TAG, "effect unavailable", t); null }
    private fun safe(f: () -> Unit) = try { f() } catch (t: Throwable) { Log.w(TAG, "apply failed", t) }
}
