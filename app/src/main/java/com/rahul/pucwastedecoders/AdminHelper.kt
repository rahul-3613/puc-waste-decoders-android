package com.rahul.pucwastedecoders

import com.google.firebase.firestore.FirebaseFirestore

class AdminHelper {

    private val db = FirebaseFirestore.getInstance()

    // ============================================================
    // APPROVE E-WASTE DEPOSIT
    // ============================================================
    fun approveEwaste(
        depositId: String,
        userId: String,
        userName: String,
        category: String,
        earnings: Int
    ) {
        // Update deposit status
        db.collection("deposits").document(depositId)
            .update(
                "status", "approved",
                "earnings", earnings
            )
            .addOnSuccessListener {
                // Update user earnings
                updateUserEarnings(userId, earnings)

                // Send notification to user
                val notificationHelper = NotificationHelper(context)
                notificationHelper.notifyDepositApproved(userId, category, earnings)

                // Send notification to web
                val webData = hashMapOf(
                    "userName" to userName,
                    "type" to "e-waste",
                    "item" to category,
                    "message" to "$userName's deposit approved! Earned ৳$earnings",
                    "timestamp" to System.currentTimeMillis(),
                    "read" to false
                )
                db.collection("web_notifications").add(webData)
            }
    }

    // ============================================================
    // APPROVE MEDICINE DONATION
    // ============================================================
    fun approveMedicine(
        donationId: String,
        userId: String,
        userName: String,
        medicineName: String
    ) {
        db.collection("donations").document(donationId)
            .update("status", "approved")
            .addOnSuccessListener {
                // Send notification to user
                val notificationHelper = NotificationHelper(context)
                notificationHelper.notifyMedicineApproved(userId, medicineName)

                // Send notification to web
                val webData = hashMapOf(
                    "userName" to userName,
                    "type" to "medicine",
                    "item" to medicineName,
                    "message" to "$userName's $medicineName donation approved!",
                    "timestamp" to System.currentTimeMillis(),
                    "read" to false
                )
                db.collection("web_notifications").add(webData)
            }
    }

    // ============================================================
    // COLLECT MEDICINE (Patient collected)
    // ============================================================
    fun collectMedicine(
        donationId: String,
        userId: String,
        medicineName: String
    ) {
        db.collection("donations").document(donationId)
            .update("status", "collected")
            .addOnSuccessListener {
                // Send notification to user
                val notificationHelper = NotificationHelper(context)
                notificationHelper.notifyMedicineCollected(userId, medicineName)
            }
    }

    // ============================================================
    // REJECT DEPOSIT/DONATION
    // ============================================================
    fun rejectItem(itemId: String, collection: String, userId: String, reason: String) {
        db.collection(collection).document(itemId)
            .update(
                "status", "rejected",
                "rejectionReason", reason
            )
            .addOnSuccessListener {
                // Send rejection notification
                val data = hashMapOf(
                    "userId" to userId,
                    "title" to "❌ Item Rejected",
                    "body" to "Reason: $reason",
                    "type" to "rejected",
                    "read" to false,
                    "timestamp" to System.currentTimeMillis()
                )
                db.collection("notifications").add(data)
            }
    }

    // ============================================================
    // UPDATE USER EARNINGS
    // ============================================================
    private fun updateUserEarnings(userId: String, amount: Int) {
        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val current = doc.getLong("totalEarnings")?.toInt() ?: 0
                val deposits = doc.getLong("totalDeposits")?.toInt() ?: 0
                val newTotal = current + amount

                db.collection("users").document(userId)
                    .update(
                        "totalEarnings", newTotal,
                        "totalDeposits", deposits + 1
                    )
                    .addOnSuccessListener {
                        // Send earnings notification
                        val notificationHelper = NotificationHelper(context)
                        notificationHelper.notifyEarningsAdded(userId, amount, newTotal)
                    }
            }
    }

    companion object {
        private lateinit var context: android.content.Context

        fun init(context: android.content.Context) {
            this.context = context
        }
    }
}