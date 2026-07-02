package com.rahul.pucwastedecoders

import com.google.firebase.firestore.FirebaseFirestore

class WebSyncHelper {

    private val db = FirebaseFirestore.getInstance()

    // ============================================================
    // SYNC E-WASTE DEPOSIT TO WEB
    // ============================================================
    fun syncEwasteToWeb(
        userId: String,
        userName: String,
        category: String,
        imageUrl: String
    ) {
        val data = hashMapOf(
            "userId" to userId,
            "userName" to userName,
            "category" to category,
            "imageUrl" to imageUrl,
            "status" to "pending",
            "type" to "e-waste",
            "timestamp" to System.currentTimeMillis(),
            "synced" to true
        )
        db.collection("web_deposits").add(data)
    }

    // ============================================================
    // SYNC MEDICINE DONATION TO WEB
    // ============================================================
    fun syncMedicineToWeb(
        userId: String,
        userName: String,
        medicineName: String,
        quantity: String,
        location: String,
        imageUrl: String
    ) {
        val data = hashMapOf(
            "userId" to userId,
            "userName" to userName,
            "medicineName" to medicineName,
            "quantity" to quantity,
            "location" to location,
            "imageUrl" to imageUrl,
            "status" to "pending",
            "type" to "medicine",
            "timestamp" to System.currentTimeMillis(),
            "synced" to true
        )
        db.collection("web_donations").add(data)
    }

    // ============================================================
    // SYNC USER PROFILE TO WEB
    // ============================================================
    fun syncUserToWeb(
        userId: String,
        name: String,
        email: String,
        photoUrl: String
    ) {
        val data = hashMapOf(
            "userId" to userId,
            "name" to name,
            "email" to email,
            "photoUrl" to photoUrl,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("web_users").document(userId).set(data)
    }

    // ============================================================
    // SYNC EARNINGS TO WEB
    // ============================================================
    fun syncEarningsToWeb(userId: String, earnings: Int) {
        db.collection("web_earnings").document(userId)
            .set(
                hashMapOf(
                    "userId" to userId,
                    "totalEarnings" to earnings,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
    }
}