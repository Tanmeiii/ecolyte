package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import java.util.*

class LoginActivity : AppCompatActivity() {

    lateinit var email: EditText
    lateinit var password: EditText
    lateinit var loginBtn: Button
    lateinit var registerNow: TextView

    lateinit var tvCaptcha: TextView
    lateinit var etCaptcha: EditText

    lateinit var auth: FirebaseAuth

    // ✅ captcha variable
    var generatedCaptcha: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // connect XML IDs
        email = findViewById(R.id.editTextText)
        password = findViewById(R.id.editTextText2)
        loginBtn = findViewById(R.id.button2)
        registerNow = findViewById(R.id.textView6)
        val forgetPassword = findViewById<TextView>(R.id.textView4)

        tvCaptcha = findViewById(R.id.tvCaptcha)
        etCaptcha = findViewById(R.id.etCaptcha)

        auth = FirebaseAuth.getInstance()

        // ✅ generate captcha on start
        generateCaptcha()

        // ✅ refresh captcha on click
        tvCaptcha.setOnClickListener {
            generateCaptcha()
        }

        // LOGIN BUTTON
        loginBtn.setOnClickListener {

            val emailText = email.text.toString()
            val passText = password.text.toString()
            val userCaptcha = etCaptcha.text.toString()

            // ✅ check empty fields
            if (emailText.isEmpty() || passText.isEmpty() || userCaptcha.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ✅ validate captcha first
            if (!userCaptcha.equals(generatedCaptcha, ignoreCase = true)) {
                Toast.makeText(this, "Invalid Captcha", Toast.LENGTH_SHORT).show()

                generateCaptcha()
                etCaptcha.text.clear()
                return@setOnClickListener
            }

            // ✅ login if captcha correct
            loginUser(emailText, passText)
        }

        // GO TO REGISTER
        registerNow.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // GO TO FORGET PASSWORD
        forgetPassword.setOnClickListener {
            val intent = Intent(this, ForgetActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loginUser(email: String, password: String) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {

                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()

                    // regenerate captcha after success
                    generateCaptcha()

                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()

                } else {
                    Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show()

                    // regenerate captcha on failure
                    generateCaptcha()
                    etCaptcha.text.clear()
                }
            }
    }

    // ✅ captcha generator function
    private fun generateCaptcha() {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val random = Random()
        val captcha = StringBuilder()

        for (i in 0 until 5) {
            captcha.append(chars[random.nextInt(chars.length)])
        }

        generatedCaptcha = captcha.toString()
        tvCaptcha.text = generatedCaptcha
    }
}
