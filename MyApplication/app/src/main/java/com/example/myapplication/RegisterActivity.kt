package com.example.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider

import java.util.concurrent.TimeUnit
import android.content.Intent

import com.google.firebase.firestore.FirebaseFirestore
class RegisterActivity : AppCompatActivity() {

    lateinit var username: EditText
    lateinit var password: EditText
    lateinit var email: EditText
    lateinit var mobile: EditText
    lateinit var otp: EditText

    lateinit var sendOtp: TextView
    lateinit var registerBtn: Button

    lateinit var auth: FirebaseAuth

    lateinit var db: FirebaseFirestore

    var verificationId: String? = null
    lateinit var termsCheckBox: CheckBox
    private val FIXED_OTP = "111111"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        username = findViewById(R.id.editTextText)
        password = findViewById(R.id.editTextText2)
        email = findViewById(R.id.editTextText4)
        mobile = findViewById(R.id.editTextText5)
        otp = findViewById(R.id.editTextText7)

        sendOtp = findViewById(R.id.textView8)
        registerBtn = findViewById(R.id.button2)
        termsCheckBox = findViewById(R.id.checkboxTerms)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // SEND OTP
        sendOtp.setOnClickListener {
            val phone = mobile.text.toString()

            if (phone.isEmpty()) {
                Toast.makeText(this, "Enter phone number", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "OTP is 111111", Toast.LENGTH_SHORT).show()
            }
        }

        // REGISTER BUTTON
        registerBtn.setOnClickListener {

            val userText = username.text.toString()
            val passText = password.text.toString()
            val emailText = email.text.toString()
            val phoneText = mobile.text.toString()
            val code = otp.text.toString()

            if (!termsCheckBox.isChecked) {
                Toast.makeText(this, "Please accept Terms & Conditions", Toast.LENGTH_SHORT).show()
            } else if (userText.isEmpty() || passText.isEmpty() || emailText.isEmpty() || phoneText.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
            } else if (code.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
            } else {
                verifyOTP(code)
            }
        }
    }

    // SEND OTP FUNCTION
    private fun sendOTP(phoneNumber: String) {

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(callbacks)
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    // CALLBACKS
    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            signInWithPhone(credential)
        }

        override fun onVerificationFailed(e: FirebaseException) {
            Toast.makeText(applicationContext, "Error: " + e.message, Toast.LENGTH_LONG).show()
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            this@RegisterActivity.verificationId = verificationId
            Toast.makeText(applicationContext, "OTP Sent", Toast.LENGTH_SHORT).show()
        }
    }

    // VERIFY OTP
    private fun verifyOTP(code: String) {
        if (code == FIXED_OTP) {
            // OTP matches, continue registration
            createEmailUser()
        } else {
            Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show()
        }
    }

    // SIGN IN WITH PHONE
    private fun signInWithPhone(credential: PhoneAuthCredential) {

        auth.signInWithCredential(credential)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    createEmailUser()
                } else {
                    Toast.makeText(this, "OTP Failed", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // CREATE EMAIL USER
    private fun createEmailUser() {

        val emailText = email.text.toString()
        val passText = password.text.toString()
        val usernameText = username.text.toString()
        val phoneText = mobile.text.toString()

        auth.createUserWithEmailAndPassword(emailText, passText)
            .addOnCompleteListener {
                if (it.isSuccessful) {

                    val userId = auth.currentUser?.uid

                    val userMap = hashMapOf(
                        "username" to usernameText,
                        "email" to emailText,
                        "phone" to phoneText,
                        "uid" to userId,

                        "ecoScore" to 0,
                        "blueMission" to 0,
                        "greenMission" to 0,
                        "ranking" to 0
                    )

                    if (userId != null) {
                        db.collection("users")
                            .document(userId)
                            .set(userMap)
                            .addOnSuccessListener {

                                Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show()

                                val intent = Intent(this, LoginActivity::class.java)
                                startActivity(intent)
                                finish()

                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "Firestore Error", Toast.LENGTH_SHORT).show()
                            }
                    }

                } else {
                    Toast.makeText(this, "Registration Failed", Toast.LENGTH_SHORT).show()
                }
            }
    }
}