package com.rahul.pucwastedecoders

import com.google.firebase.firestore.FirebaseFirestore

class StatusHelper {

    private val db = FirebaseFirestore.getInstance()

    // ============================================================
    // CHECK DEPOSIT STATUS
    // ============================================================
    fun checkDepositStatus(
        depositId: String,
        onStatusUpdate: (String, Int) -> Unit
    ) {
        db.collection("deposits").document(depositId)
            .addSnapshotListener { doc, _ ->
                val status = doc?.getString("status") ?: "pending"
                val earnings = doc?.getLong("earnings")?.toInt() ?: 0
                onStatusUpdate(status, earnings)
            }
    }

    // ============================================================
    // CHECK DONATION STATUS
    // ============================================================
    fun checkDonationStatus(
        donationId: String,
        onStatusUpdate: (String) -> Unit
    ) {
        db.collection("donations").document(donationId)
            .addSnapshotListener { doc, _ ->
                val status = doc?.getString("status") ?: "pending"
                onStatusUpdate(status)
            }
    }

    // ============================================================
    // GET USER EARNINGS (Real-time)
    // ============================================================
    fun getUserEarnings(
        userId: String,
        onEarningsUpdate: (Int) -> Unit
    ) {
        db.collection("users").document(userId)
            .addSnapshotListener { doc, _ ->
                val earnings = doc?.getLong("totalEarnings")?.toInt() ?: 0
                onEarningsUpdate(earnings)
            }
    }

    // ============================================================
    // GET ALL DEPOSITS (For admin)
    // ============================================================
    fun getAllDeposits(
        onDepositsUpdate: (List<Map<String, Any>>) -> Unit
    ) {
        db.collection("deposits")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                val deposits = snapshots?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
                onDepositsUpdate(deposits)
            }
    }

    // ============================================================
    // GET ALL DONATIONS (For admin)
    // ============================================================
    fun getAllDonations(
        onDonationsUpdate: (List<Map<String, Any>>) -> Unit
    ) {
        db.collection("donations")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                val donations = snapshots?.documents?.map { it.data ?: emptyMap() } ?: emptyList()
                onDonationsUpdate(donations)
            }
    }

    // ============================================================
    // GET RECENT ACTIVITY
    // ============================================================
    fun getRecentActivity(
        userId: String,
        onActivityUpdate: (List<Map<String, Any>>) -> Unit
    ) {
        val activities = mutableListOf<Map<String, Any>>()

        // Get deposits
        db.collection("deposits")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { snapshots ->
                for (doc in snapshots.documents) {
                    val data = doc.data ?: emptyMap()
                    activities.add(
                        mapOf(
                            "id" to doc.id,
                            "type" to "e-waste",
                            "category" to (data["category"] ?: "Unknown"),
                            "status" to (data["status"] ?: "pending"),
                            "timestamp" to (data["timestamp"] ?: 0)
                        )
                    )
                }
                onActivityUpdate(activities)
            }
    }
}