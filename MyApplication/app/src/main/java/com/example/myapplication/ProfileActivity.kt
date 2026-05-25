package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProfileActivity : AppCompatActivity() {

    // Firebase
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    // Views
    private lateinit var nameText: TextView
    private lateinit var emailText: TextView
    private lateinit var phoneText: TextView
    private lateinit var scoreText: TextView
    private lateinit var missionText: TextView
    private lateinit var rankText: TextView

    private lateinit var logoutBtn: Button
    private lateinit var editBtn: Button

    private lateinit var homeIcon: ImageView
    private lateinit var barefootIcon: ImageView
    private lateinit var statsIcon: ImageView
    private lateinit var profileIcon: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔴 IMPORTANT: connect XML
        setContentView(R.layout.activity_profile)

        // Firebase init
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Link Views
        nameText = findViewById(R.id.nameText)
        emailText = findViewById(R.id.emailText)
        phoneText = findViewById(R.id.phoneText)
        scoreText = findViewById(R.id.scoreText)
        missionText = findViewById(R.id.missionText)
        rankText = findViewById(R.id.rankText)

        logoutBtn = findViewById(R.id.logoutBtn)
        editBtn = findViewById(R.id.editBtn)

        homeIcon = findViewById(R.id.homeIcon)
        barefootIcon = findViewById(R.id.barefootIcon)
        statsIcon = findViewById(R.id.statsIcon)
        profileIcon = findViewById(R.id.profileIcon)

        // Load user data
        loadUserData()

        // Buttons
        setupButtons()

        // Bottom Navigation
        setupBottomNav()
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }
    private fun loadUserData() {
        val userId = auth.currentUser?.uid

        if (userId != null) {

            db.collection("users")
                .orderBy("ecoScore", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener { result ->

                    val users = result.documents

                    var currentRank = 0

                    for (i in users.indices) {
                        if (users[i].id == userId) {
                            currentRank = i + 1
                            break
                        }
                    }

                    val userDoc = users.find { it.id == userId }

                    if (userDoc != null) {

                        val username = userDoc.getString("username") ?: "N/A"
                        val email = userDoc.getString("email") ?: "N/A"
                        val phone = userDoc.getString("phone") ?: "N/A"

                        val score = userDoc.getLong("ecoScore") ?: 0
                        val green = userDoc.getLong("greenMission") ?: 0
                        val blue = userDoc.getLong("blueMission") ?: 0

                        val totalMission = green + blue

                        // UI update
                        nameText.text = username
                        emailText.text = email
                        phoneText.text = phone
                        scoreText.text = score.toString()
                        missionText.text = totalMission.toString()
                        rankText.text = currentRank.toString() // 🔥 REAL RANK
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun setupButtons() {

        // 🔴 LOGOUT
        logoutBtn.setOnClickListener {
            auth.signOut()

            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        // 🔴 EDIT PROFILE
//        editBtn.setOnClickListener {
//            val intent = Intent(this, EditProfileActivity::class.java)
//            startActivity(intent)
//        }
    }

    private fun setupBottomNav() {

        // HOME
        homeIcon.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        // MISSIONS
        barefootIcon.setOnClickListener {
            startActivity(Intent(this, MissionActivity::class.java))
            finish()
        }

        // LEADERBOARD
        statsIcon.setOnClickListener {
            startActivity(Intent(this, LeaderboardsActivity::class.java))
            finish()
        }

        // PROFILE (current screen)
        profileIcon.setOnClickListener {
            // Already here
        }
    }
}