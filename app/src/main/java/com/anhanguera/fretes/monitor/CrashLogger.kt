package com.anhanguera.fretes.monitor

import android.content.Context
import android.os.Build
import android.text.TextUtils
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashLogger {
    private const val dirName = "logs"
    private const val fileName = "startup_crash.txt"

    fun logStartupCrash(context: Context, throwable: Throwable) {
        val dir = File(context.filesDir, dirName)
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        val stack = sw.toString()
        val info = StringBuilder()
            .append("time=")
            .append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()))
            .append("\n")
            .append("sdk=")
            .append(Build.VERSION.SDK_INT)
            .append("\n")
            .append("device=")
            .append(Build.MANUFACTURER).append(" ").append(Build.MODEL)
            .append("\n")
            .append("stack=\n")
            .append(stack)
            .toString()
        file.writeText(info)
    }

    fun readStartupCrash(context: Context): String? {
        val file = File(File(context.filesDir, dirName), fileName)
        if (!file.exists()) return null
        val text = file.readText()
        return if (TextUtils.isEmpty(text)) null else text
    }

    fun clearStartupCrash(context: Context) {
        val file = File(File(context.filesDir, dirName), fileName)
        if (file.exists()) file.delete()
    }
}