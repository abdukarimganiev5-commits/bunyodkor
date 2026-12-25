package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class WelcomeActivity : ComponentActivity() {

    private var clickCount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)

        val root = findViewById<android.view.View>(R.id.welcomeRoot)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvGreeting = findViewById<TextView>(R.id.tvWelcomeGreeting)
        val tvStatus = findViewById<TextView>(R.id.tvWelcomeStatus)
        val btnGreet = findViewById<Button>(R.id.btnGreetAction)
        val btnOpenApp = findViewById<Button>(R.id.btnOpenApp)

        btnGreet.text = getString(R.string.welcome_btn_greet, clickCount)

        btnGreet.setOnClickListener {
            clickCount++
            tvGreeting.text = getString(R.string.welcome_title)
            tvStatus.text = getString(R.string.welcome_status_clicked, clickCount)
            btnGreet.text = getString(R.string.welcome_btn_greet, clickCount)
            Toast.makeText(this, R.string.welcome_toast_clicked, Toast.LENGTH_SHORT).show()
        }

        btnOpenApp.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }
}
