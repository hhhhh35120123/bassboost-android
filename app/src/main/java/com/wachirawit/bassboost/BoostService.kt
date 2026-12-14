package com.wachirawit.bassboost

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/** บริการเบื้องหลัง ทำให้เอฟเฟกต์ยังทำงานตอนสลับไปเปิด YouTube */
class BoostService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH, "เบสหนักทำงานอยู่", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, CH)
            .setSmallIcon(R.drawable.ic_note)
            .setContentTitle("เบสหนัก เปิดอยู่")
            .setContentText("แตะเพื่อปรับเสียง")
            .setContentIntent(open)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
        ok = Engine.attach(this, 0)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Engine.apply(this)
        return START_STICKY
    }

    override fun onDestroy() {
        Engine.releaseAll()
        super.onDestroy()
    }

    companion object {
        const val CH = "boost"
        /** false = เครื่องนี้ไม่ยอมให้ใส่เอฟเฟกต์ทั้งระบบ */
        var ok = true
    }
}
