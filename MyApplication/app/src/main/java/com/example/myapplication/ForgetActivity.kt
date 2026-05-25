package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ForgetActivity : AppCompatActivity() {

    lateinit var emailEditText: EditText
    lateinit var otpEditText: EditText
    lateinit var sendOtpTextView: TextView
    lateinit var resetBtn: Button

    private val FIXED_OTP = "111111" // Test OTP

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forget)

        emailEditText = findViewById(R.id.editTextText)
        otpEditText = findViewById(R.id.editTextText2)
        sendOtpTextView = findViewById(R.id.textView4)
        resetBtn = findViewById(R.id.button2)

        auth = FirebaseAuth.getInstance()

        // Send OTP click (just shows toast for testing)
        sendOtpTextView.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Enter registered email", Toast.LENGTH_SHORT).show()
            } else {
                // For testing, we just show a toast that OTP is sent
                Toast.makeText(this, "OTP Sent: 111111", Toast.LENGTH_SHORT).show()
            }
        }

        // Reset button click
        resetBtn.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val otp = otpEditText.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Enter registered email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (otp.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (otp != FIXED_OTP) {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // OTP correct → send password reset email
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    Toast.makeText(this, "Password reset email sent", Toast.LENGTH_SHORT).show()
                    // Redirect to login page
                    val intent = Intent(this, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}