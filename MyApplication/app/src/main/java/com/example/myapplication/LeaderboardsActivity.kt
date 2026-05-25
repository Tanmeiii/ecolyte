package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class LeaderboardsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    // Top 3
    private lateinit var top1Name: TextView
    private lateinit var top1Score: TextView

    private lateinit var top2Name: TextView
    private lateinit var top2Score: TextView

    private lateinit var top3Name: TextView
    private lateinit var top3Score: TextView

    private lateinit var listContainer: LinearLayout

    // Bottom Nav
    private lateinit var homeIcon: ImageView
    private lateinit var barefootIcon: ImageView
    private lateinit var statsIcon: ImageView
    private lateinit var profileIcon: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboards)

        db = FirebaseFirestore.getInstance()

        // Link views
        top1Name = findViewById(R.id.top1Name)
        top1Score = findViewById(R.id.top1Score)

        top2Name = findViewById(R.id.top2Name)
        top2Score = findViewById(R.id.top2Score)

        top3Name = findViewById(R.id.top3Name)
        top3Score = findViewById(R.id.top3Score)

        listContainer = findViewById(R.id.listContainer)

        homeIcon = findViewById(R.id.homeIcon)
        barefootIcon = findViewById(R.id.barefootIcon)
        statsIcon = findViewById(R.id.statsIcon)
        profileIcon = findViewById(R.id.profileIcon)

        setupBottomNav()
    }

    override fun onResume() {
        super.onResume()
        loadLeaderboard()
    }

    private fun loadLeaderboard() {
        listContainer.removeAllViews()

        db.collection("users")
            .orderBy("ecoScore", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(10)
            .get()
            .addOnSuccessListener { result ->

                val users = result.documents

                fun name(i: Int) = users[i].getString("username") ?: "N/A"
                fun score(i: Int) = users[i].getLong("ecoScore") ?: 0

                // Top 1
                if (users.size > 0) {
                    top1Name.text = users[0].getString("username")
                    top1Score.text = "⭐ ${users[0].getLong("ecoScore") ?: 0}"
                }

                // Top 2
                if (users.size > 1) {
                    top2Name.text = users[1].getString("username")
                    top2Score.text = "⭐ ${users[1].getLong("ecoScore") ?: 0}"
                }

                // Top 3
                if (users.size > 2) {
                    top3Name.text = users[2].getString("username")
                    top3Score.text = "⭐ ${users[2].getLong("ecoScore") ?: 0}"
                }

                // Remaining users (4–10)
                for (i in 3 until users.size) {

                    val view: View = LayoutInflater.from(this)
                        .inflate(R.layout.item_user, listContainer, false)

                    val rank = view.findViewById<TextView>(R.id.rankText)
                    val name = view.findViewById<TextView>(R.id.nameText)
                    val score = view.findViewById<TextView>(R.id.scoreText)

                    rank.text = (i + 1).toString()
                    name.text = users[i].getString("username")
                    score.text = "⭐ ${users[i].getLong("ecoScore") ?: 0}"

                    listContainer.addView(view)
                }
            }
    }

    private fun setupBottomNav() {

        homeIcon.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        barefootIcon.setOnClickListener {
            startActivity(Intent(this, MissionActivity::class.java))
            finish()
        }

        statsIcon.setOnClickListener {
            // Already here
        }

        profileIcon.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
}