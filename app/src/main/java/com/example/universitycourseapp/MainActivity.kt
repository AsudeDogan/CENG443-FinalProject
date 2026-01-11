package com.example.universitycourseapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.universitycourseapp.view.RegistrationActivity
import com.example.universitycourseapp.view.VerificationActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.buttonStudentLogin).apply {
            text = getString(R.string.btn_goto_registration)
            setOnClickListener {
                startActivity(Intent(this@MainActivity, RegistrationActivity::class.java))
            }
        }

        findViewById<Button>(R.id.buttonAdminLogin).apply {
            text = getString(R.string.btn_goto_verification)
            setOnClickListener {
                startActivity(Intent(this@MainActivity, VerificationActivity::class.java))
            }
        }
    }
}