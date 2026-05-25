package com.example.myapplication

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import okhttp3.*
import org.json.JSONObject
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import java.io.File
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent

class MissionActivity : AppCompatActivity() {

    private lateinit var beforeImage: ImageView
    private lateinit var afterImage: ImageView
    private lateinit var videoStatus: TextView

    private var beforeUri: Uri? = null
    private var afterUri: Uri? = null
    private var videoUri: Uri? = null

    private var beforeLat = 0.0
    private var beforeLng = 0.0
    private var afterLat = 0.0
    private var afterLng = 0.0

    private var beforeTime = 0L
    private var afterTime = 0L

    private lateinit var greenBtn: TextView
    private lateinit var waterBtn: TextView

    private lateinit var plantBtn: TextView
    private lateinit var saveWaterBtn: TextView
    private lateinit var cleanGarbageBtn: TextView

    private var selectedCategory: String? = null
    private var selectedMission: String? = null

    private val client = OkHttpClient()

    private val fusedLocation by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    // IMAGE - BEFORE
    private val beforeLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                beforeImage.setImageURI(beforeUri)
                captureLocation(true)
                beforeTime = System.currentTimeMillis()
            }
        }

    // IMAGE - AFTER
    private val afterLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                afterImage.setImageURI(afterUri)
                captureLocation(false)
                afterTime = System.currentTimeMillis()
            }
        }

    // VIDEO PICK
    private val videoPickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                videoUri = it
                videoStatus.text = "Video added ✔"
                toast("Video selected ✔")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mission)

        beforeImage = findViewById(R.id.beforeImage)
        afterImage = findViewById(R.id.afterImage)
        videoStatus = findViewById(R.id.videoStatus)

        val beforeBtn: Button = findViewById(R.id.captureBeforeBtn)
        val afterBtn: Button = findViewById(R.id.captureAfterBtn)
        val captureVideoBtn: Button = findViewById(R.id.captureVideoBtn)
        val submitBtn: Button = findViewById(R.id.submitBtn)

        greenBtn = findViewById(R.id.greenBtn)
        waterBtn = findViewById(R.id.waterBtn)

        plantBtn = findViewById(R.id.plantBtn)
        saveWaterBtn = findViewById(R.id.saveWaterBtn)
        cleanGarbageBtn = findViewById(R.id.cleanGarbageBtn)

        requestPermissions()

        // CATEGORY
        val categoryButtons = listOf(greenBtn, waterBtn)
        categoryButtons.forEach { button ->
            button.setOnClickListener {
                selectSingle(categoryButtons, button)

                selectedCategory = when (button.id) {
                    R.id.greenBtn -> "green"
                    R.id.waterBtn -> "blue"
                    else -> null
                }
            }
        }




        // MISSION
        val missionButtons = listOf(plantBtn, saveWaterBtn, cleanGarbageBtn)
        missionButtons.forEach { button ->
            button.setOnClickListener {
                selectSingle(missionButtons, button)

                selectedMission = when (button.id) {
                    R.id.plantBtn -> "plant"
                    R.id.saveWaterBtn -> "water"
                    R.id.cleanGarbageBtn -> "clean"
                    else -> null
                }
            }
        }

        beforeBtn.setOnClickListener {
            val uri = createImageUri()
            beforeUri = uri
            beforeLauncher.launch(uri)
        }

        afterBtn.setOnClickListener {
            val uri = createImageUri()
            afterUri = uri
            afterLauncher.launch(uri)
        }

        captureVideoBtn.setOnClickListener {
            videoPickerLauncher.launch("video/*")
        }

        submitBtn.setOnClickListener {
            validateAndSend()
        }
    }

    private fun selectSingle(buttons: List<TextView>, selected: TextView) {
        buttons.forEach {
            it.setBackgroundResource(R.drawable.unselected_bg)
        }
        selected.setBackgroundResource(R.drawable.selected_bg)
    }

    private fun captureLocation(isBefore: Boolean) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        fusedLocation.lastLocation.addOnSuccessListener { loc: Location? ->
            loc?.let {
                if (isBefore) {
                    beforeLat = it.latitude
                    beforeLng = it.longitude
                } else {
                    afterLat = it.latitude
                    afterLng = it.longitude
                }
            }
        }
    }

    private fun validateAndSend() {

        if (selectedCategory == null) {
            toast("Select category")
            return
        }

        if (selectedMission == null) {
            toast("Select mission type")
            return
        }

        if (beforeUri == null || afterUri == null) {
            toast("Capture both images")
            return
        }

        if (videoUri == null) {
            toast("Add video proof")
            return
        }

        val distance = FloatArray(1)
        Location.distanceBetween(
            beforeLat, beforeLng,
            afterLat, afterLng,
            distance
        )

        val timeDiff = (afterTime - beforeTime) / 1000

        if (distance[0] > 100) {
            toast("Too far (>100m)")
            return
        }

        if (timeDiff < 45 || timeDiff > 10800) {
            toast("Invalid time gap")
            return
        }

        sendToServer()
    }

    private fun sendToServer() {

        val user = FirebaseAuth.getInstance().currentUser
        val uid = user?.uid

        if (uid == null) {
            toast("User not logged in")
            return
        }

        val json = JSONObject()

        json.put("uid", uid)
        json.put("category", selectedCategory)
        json.put("missionType", selectedMission)

        json.put("beforeImage", uriToBase64(beforeUri!!))
        json.put("afterImage", uriToBase64(afterUri!!))

        // ✅ RAW VIDEO (NO COMPRESSION)
        val inputStream = contentResolver.openInputStream(videoUri!!)
        val videoBytes = inputStream!!.readBytes()
        inputStream.close()

        val videoBase64 = Base64.encodeToString(videoBytes, Base64.NO_WRAP)
        json.put("video", videoBase64)

        json.put("beforeLat", beforeLat)
        json.put("beforeLng", beforeLng)
        json.put("afterLat", afterLat)
        json.put("afterLng", afterLng)

        val body = json.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("http://10.40.6.88:3000/processMission")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    toast("Error: ${e.localizedMessage}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val res = response.body?.string()

                runOnUiThread {
                    val json = JSONObject(res ?: "{}")

                    if (json.optBoolean("success")) {
                        val score = json.optDouble("aiScore")
                        toast("Mission Completed! Score: $score ✅")

                        startActivity(Intent(this@MissionActivity, HomeActivity::class.java))
                        finish()
                    } else {
                        toast("Error: ${json.optString("error")}")
                    }
                }
            }
        })
    }

    private fun uriToBase64(uri: Uri): String {
        val input = contentResolver.openInputStream(uri) ?: return ""
        val bytes = input.readBytes()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun createImageUri(): Uri {
        val file = File.createTempFile("img_", ".jpg", cacheDir)
        return androidx.core.content.FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            file
        )
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.ACCESS_FINE_LOCATION
            ),
            101
        )
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}