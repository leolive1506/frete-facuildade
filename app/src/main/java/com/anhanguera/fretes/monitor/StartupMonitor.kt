package com.anhanguera.fretes.monitor

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.anhanguera.fretes.StartupErrorActivity

object StartupMonitor {
    fun init(context: Context) {
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            try {
                CrashLogger.logStartupCrash(context, e)
                val intent = Intent(context, StartupErrorActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                context.startActivity(intent)
            } catch (_: Throwable) {
            }
        }
        logEnvironment(context)
    }

    private fun logEnvironment(context: Context) {
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mi)
            Log.i("StartupMonitor", "sdk=" + Build.VERSION.SDK_INT + ", availMem=" + mi.availMem + ", lowMemory=" + mi.lowMemory)
        } catch (_: Throwable) {
        }
    }
}