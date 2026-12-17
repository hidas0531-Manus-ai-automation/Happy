package com.acharya.adcontroller

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var networkInput: EditText
    private lateinit var toggleBtn: Button
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        networkInput = findViewById(R.id.networkInput)
        toggleBtn = findViewById(R.id.toggleBtn)
        statusText = findViewById(R.id.statusText)

        // Restore saved state
        networkInput.setText(AdState.networkId)
        refreshUi()

        toggleBtn.setOnClickListener {
            AdState.networkId = networkInput.text.toString().trim()
            if (AdState.running) {
                // STOP
                AdState.running = false
                AcharyaService.stopLoop()
                refreshUi()
            } else {
                // ON — ensure accessibility service enabled
                AdState.running = true
                if (!isAccessibilityEnabled()) {
                    statusText.text = getString(R.string.status_enable_accessibility)
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } else {
                    AcharyaService.startLoop()
                }
                refreshUi()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
    }

    private fun refreshUi() {
        if (AdState.running) {
            toggleBtn.text = getString(R.string.btn_stop)
            statusText.text = if (isAccessibilityEnabled())
                getString(R.string.status_running)
            else
                getString(R.string.status_waiting_service)
        } else {
            toggleBtn.text = getString(R.string.btn_start)
            statusText.text = getString(R.string.status_stopped)
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = "$packageName/${AcharyaService::class.java.name}"
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }
}

/**
 * Shared state between Activity and Service (same process).
 */
object AdState {
    @Volatile var running: Boolean = false
    @Volatile var networkId: String = ""
}
