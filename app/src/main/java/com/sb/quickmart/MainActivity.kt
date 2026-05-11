package com.sb.quickmart

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.sb.quickmart.Authentication.Authentication

class MainActivity : AppCompatActivity() {

    companion object {
        private const val PREF_NAME = "QuickMartPrefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_PHONE = "user_phone"
    }

    private lateinit var progressBar: LinearProgressIndicator
    private lateinit var tvProgress: TextView
    private lateinit var sharedPreferences: SharedPreferences

    private var progress = 0

    private val handler = Handler(Looper.getMainLooper())

    private val progressRunnable = object : Runnable {
        override fun run() {
            progress += 2

            progressBar.progress = progress
            tvProgress.text = "$progress%"

            if (progress < 100) {
                handler.postDelayed(this, 40) // ~2 seconds
            } else {
                openNextScreen()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(
            PREF_NAME,
            MODE_PRIVATE
        )

        // Handle system bar insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Initialize views
        progressBar = findViewById(R.id.progressBar)
        tvProgress = findViewById(R.id.tvProgress)

        // Configure progress bar
        progressBar.max = 100
        progressBar.progress = 0
        tvProgress.text = "0%"

        // Start splash loading
        startProgress()
    }

    private fun startProgress() {
        handler.post(progressRunnable)
    }

    private fun openNextScreen() {
        val isLoggedIn = sharedPreferences.getBoolean(
            KEY_IS_LOGGED_IN,
            false
        )

        val nextIntent = if (isLoggedIn) {
            // User already logged in -> open HomeActivity
            Intent(this, HomeActivity::class.java).apply {
                // Optional: pass saved phone number
                putExtra(
                    "phone",
                    sharedPreferences.getString(KEY_USER_PHONE, "")
                )
            }
        } else {
            // User not logged in -> open Authentication
            // Authentication activity will load PhoneFragment by default
            Intent(this, Authentication::class.java)
        }

        startActivity(nextIntent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(progressRunnable)
    }
}