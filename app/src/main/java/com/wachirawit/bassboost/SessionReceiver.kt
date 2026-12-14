package com.wachirawit.bassboost

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect

/** แอพเล่นเพลงที่ประกาศ audio session จะถูกใส่เอฟเฟกต์ให้ตรงๆ (ได้ผลแน่นอนกว่า session 0) */
class SessionReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, i: Intent) {
        val session = i.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1)
        if (session <= 0 || !Settings(ctx).enabled) return
        when (i.action) {
            AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION -> Engine.attach(ctx.applicationContext, session)
            AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION -> Engine.detach(session)
        }
    }
}
