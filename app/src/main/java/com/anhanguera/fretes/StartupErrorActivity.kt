package com.anhanguera.fretes

import android.os.Bundle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.anhanguera.fretes.databinding.ActivityStartupErrorBinding
import com.anhanguera.fretes.monitor.CrashLogger

class StartupErrorActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStartupErrorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStartupErrorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val text = CrashLogger.readStartupCrash(this) ?: "Unknown startup error"
        binding.textError.text = text

        binding.buttonCopy.setOnClickListener {
            try {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("startup_error", text))
                Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show()
            } catch (_: Throwable) {}
        }

        binding.buttonShare.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(Intent.EXTRA_TEXT, text)
                startActivity(Intent.createChooser(intent, "Share startup error"))
            } catch (_: Throwable) {}
        }

        binding.buttonClear.setOnClickListener {
            CrashLogger.clearStartupCrash(this)
            finish()
        }
    }
}