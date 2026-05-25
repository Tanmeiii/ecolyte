package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HomeActivity : AppCompatActivity() {

    private lateinit var tvUsername: TextView
    private lateinit var tvEcoScore: TextView
    private lateinit var tvBlueMission: TextView
    private lateinit var tvGreenMission: TextView
    private lateinit var tvRanking: TextView

    private lateinit var barefootIcon: ImageView
    private lateinit var statsIcon: ImageView
    private lateinit var profileIcon: ImageView

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home) //connect to XML

        // 🔹 Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val beginButton = findViewById<Button>(R.id.button3)

        beginButton.setOnClickListener {
            val intent = Intent(this, MissionActivity::class.java)
            startActivity(intent)
        }

        // 🔹 Connect Views
        tvUsername = findViewById(R.id.tvUsername)
        tvEcoScore = findViewById(R.id.tvEcoScore)
        tvBlueMission = findViewById(R.id.tvBlueMission)
        tvGreenMission = findViewById(R.id.tvGreenMission)
        tvRanking = findViewById(R.id.tvRanking)

        barefootIcon = findViewById(R.id.barefootIcon)
        statsIcon = findViewById(R.id.statsIcon)
        profileIcon = findViewById(R.id.profileIcon)

        //Load user data
        loadUserData()
        //Bottom Navigation Clicks
        setupNavigation()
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

                    var rankPosition = 0

                    for (i in users.indices) {
                        if (users[i].id == userId) {
                            rankPosition = i + 1
                            break
                        }
                    }

                    val userDoc = users.find { it.id == userId }

                    if (userDoc != null) {

                        val name = userDoc.getString("username") ?: "User"
                        val ecoScore = userDoc.getLong("ecoScore") ?: 0
                        val blueMission = userDoc.getLong("blueMission") ?: 0
                        val greenMission = userDoc.getLong("greenMission") ?: 0

                        tvUsername.text = "Hi, $name"
                        tvEcoScore.text = ecoScore.toString()
                        tvBlueMission.text = blueMission.toString()
                        tvGreenMission.text = greenMission.toString()

                        // ✅ REAL RANK (NOT Firestore field)
                        tvRanking.text = rankPosition.toString()
                    }
                }
        }
    }

    private fun setupNavigation() {

        // 🔹 Mission Activity
        barefootIcon.setOnClickListener {
            startActivity(Intent(this, MissionActivity::class.java))
        }

        // 🔹 Leaderboard Activity
        statsIcon.setOnClickListener {
            startActivity(Intent(this, LeaderboardsActivity::class.java))
        }

        // 🔹 Profile Activity
        profileIcon.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}