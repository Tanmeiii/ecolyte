require("dotenv").config();

const express = require("express");
const cors = require("cors");
const admin = require("firebase-admin");
const ImageKit = require("imagekit");

// ======================
// FIREBASE INIT
// ======================
const serviceAccount = require("./serviceAccountKey.json");

admin.initializeApp({
  credential: admin.credential.cert(serviceAccount),
});

const db = admin.firestore();

// ======================
// IMAGEKIT INIT
// ======================
const imagekit = new ImageKit({
  publicKey: process.env.IMAGEKIT_PUBLIC,
  privateKey: process.env.IMAGEKIT_PRIVATE,
  urlEndpoint: process.env.IMAGEKIT_URL,
});

// ======================
// APP INIT
// ======================
const app = express();

// ⚡ IMPORTANT: allow large video payload
app.use(cors());
app.use(express.json({ limit: "100mb" }));

app.use((req, res, next) => {
  console.log(`📡 ${req.method} ${req.url}`);
  next();
});

// ======================
// CLEANUP JOB
// ======================
async function deleteOldTempFiles() {
  try {
    console.log("🧹 Running temp cleanup job...");

    let skip = 0;
    let hasMore = true;

    while (hasMore) {
      const files = await imagekit.listFiles({
        path: "/temp",
        limit: 100,
        skip,
      });

      if (!files || files.length === 0) {
        hasMore = false;
        break;
      }

      for (const file of files) {
        const createdAt = new Date(file.createdAt);
        const diffMinutes = (Date.now() - createdAt) / (1000 * 60);

        if (diffMinutes > 60) {
          try {
            await imagekit.deleteFile(file.fileId);
            console.log(`🗑 Deleted: ${file.name}`);
          } catch (err) {
            console.error(`❌ Delete failed: ${file.name}`, err.message);
          }
        }
      }

      skip += 100;
    }

    console.log("✅ Cleanup complete");
  } catch (err) {
    console.error("🔥 Cleanup error:", err.message);
  }
}

setInterval(deleteOldTempFiles, 15 * 60 * 1000);

// ======================
// HEALTH CHECK
// ======================
app.get("/", (req, res) => {
  res.send("🚀 Backend running fine");
});

// ======================
// SAFE CLEANERS
// ======================
const cleanImageBase64 = (data = "") =>
  data.replace(/^data:image\/\w+;base64,/, "");

const cleanVideoBase64 = (data = "") =>
  data
    .replace(/^data:video\/\w+;base64,/, "")
    .replace(/^data:application\/octet-stream;base64,/, "")
    .replace(/\s/g, ""); // ⚡ removes hidden spaces (fixes invalid format)

// ======================
// MAIN API
// ======================
app.post("/processMission", async (req, res) => {
  console.log("🔥 REQUEST RECEIVED");

  try {
    const {
      uid,
      category,
      missionType,
      beforeImage,
      afterImage,
      video,
    } = req.body;

    // ======================
    // VALIDATION
    // ======================
    if (!uid || !beforeImage || !afterImage || !category || !video) {
      return res.status(400).json({
        success: false,
        error: "Missing required fields",
      });
    }

    // ======================
    // MOCK AI SCORE
    // ======================
    const aiScore = Math.floor(Math.random() * 40) + 60;
    const ecoScore = aiScore * 0.6 + 40;

    // ======================
    // IMAGE UPLOAD
    // ======================
    let beforeUpload, afterUpload;

    try {
      beforeUpload = await imagekit.upload({
        file: cleanImageBase64(beforeImage),
        fileName: `${uid}_before.jpg`,
        folder: "/temp",
      });

      afterUpload = await imagekit.upload({
        file: cleanImageBase64(afterImage),
        fileName: `${uid}_after.jpg`,
        folder: "/temp",
      });

      console.log("📸 Images uploaded");
    } catch (err) {
      console.error("🔥 Image upload error:", err.message);
      return res.status(500).json({
        success: false,
        error: "Image upload failed",
      });
    }

    // ======================
    // VIDEO UPLOAD (FIXED + SAFE)
    // ======================
    let videoUpload;

    try {
      const cleanedVideo = cleanVideoBase64(video);

      videoUpload = await imagekit.upload({
        file: cleanedVideo,
        fileName: `${uid}_video.mp4`,
        folder: "/temp",
      });

      console.log("🎥 Video uploaded");
    } catch (err) {
      console.error("🔥 Video upload error:", err.message);
      return res.status(500).json({
        success: false,
        error: "Video upload failed (invalid format or too large)",
      });
    }

    // ======================
    // FIRESTORE UPDATE
    // ======================
    const userRef = db.collection("users").doc(uid);

    await db.runTransaction(async (transaction) => {
      const doc = await transaction.get(userRef);
      const data = doc.exists ? doc.data() : {};

      const updateData = {
        ecoScore: (data.ecoScore || 0) + Math.floor(ecoScore),
        ranking: (data.ranking || 0) + Math.floor(aiScore),
        greenMission:
          category === "green"
            ? (data.greenMission || 0) + 1
            : data.greenMission || 0,
        blueMission:
          category === "blue"
            ? (data.blueMission || 0) + 1
            : data.blueMission || 0,
      };

      transaction.set(userRef, updateData, { merge: true });
    });

    // ======================
    // RESPONSE
    // ======================
    return res.json({
      success: true,
      uid,
      category,
      aiScore,
      ecoScore,
      message: "Mission processed successfully 🚀",
    });

  } catch (err) {
    console.error("🔥 SERVER ERROR:", err);
    return res.status(500).json({
      success: false,
      error: err.message,
    });
  }
});

// ======================
// START SERVER
// ======================
const PORT = process.env.PORT || 3000;

app.listen(PORT, "0.0.0.0", () => {
  console.log(`🚀 Server running on http://0.0.0.0:${PORT}`);
});