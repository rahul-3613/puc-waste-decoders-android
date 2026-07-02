package com.rahul.pucwastedecoders

import android.content.Intent
import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore

class WithdrawHelper {

    private val db = FirebaseFirestore.getInstance()

    // ============================================================
    // WITHDRAW METHODS
    // ============================================================
    fun withdraw(
        userId: String,
        amount: Int,
        method: String,
        accountNumber: String
    ) {
        // Check if user has enough earnings
        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val earnings = doc.getLong("totalEarnings")?.toInt() ?: 0

                if (earnings < amount) {
                    // Insufficient balance
                    sendWithdrawFailedNotification(userId, "Insufficient balance")
                    return@addOnSuccessListener
                }

                // Deduct earnings
                db.collection("users").document(userId)
                    .update("totalEarnings", earnings - amount)
                    .addOnSuccessListener {
                        // Save withdrawal record
                        val withdrawData = hashMapOf(
                            "userId" to userId,
                            "userName" to doc.getString("name") ?: "User",
                            "amount" to amount,
                            "method" to method,
                            "accountNumber" to accountNumber,
                            "status" to "pending",
                            "timestamp" to System.currentTimeMillis()
                        )
                        db.collection("withdrawals").add(withdrawData)

                        // Send notification
                        val notificationHelper = NotificationHelper(context)
                        notificationHelper.notifyWithdrawalRequested(userId, amount, method)

                        // Notify admin
                        val adminData = hashMapOf(
                            "userId" to userId,
                            "userName" to doc.getString("name") ?: "User",
                            "amount" to amount,
                            "method" to method,
                            "message" to "Withdrawal request: ৳$amount via $method",
                            "timestamp" to System.currentTimeMillis(),
                            "read" to false
                        )
                        db.collection("web_withdrawals").add(adminData)
                    }
            }
    }

    // ============================================================
    // OPEN WITHDRAW LINK (bKash/Nagad/Upay)
    // ============================================================
    fun openWithdrawLink(context: android.content.Context, method: String) {
        val links = mapOf(
            "bkash" to "https://www.bkash.com/",
            "nagad" to "https://www.nagad.com.bd/",
            "upay" to "https://www.upay.com.bd/"
        )

        val url = links[method.lowercase()] ?: "https://www.bkash.com/"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }

    // ============================================================
    // SEND FAILED NOTIFICATION
    // ============================================================
    private fun sendWithdrawFailedNotification(userId: String, reason: String) {
        val data = hashMapOf(
            "userId" to userId,
            "title" to "❌ Withdrawal Failed",
            "body" to reason,
            "type" to "withdraw_failed",
            "read" to false,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("notifications").add(data)
    }

    companion object {
        private lateinit var context: android.content.Context

        fun init(context: android.content.Context) {
            this.context = context
        }
    }
}