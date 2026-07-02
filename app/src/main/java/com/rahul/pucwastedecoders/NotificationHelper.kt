package com.rahul.pucwastedecoders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.firestore.FirebaseFirestore

class NotificationHelper(private val context: Context) {

    private val db = FirebaseFirestore.getInstance()
    private val channelId = "puc_waste_channel"
    private val channelName = "PUC Waste Decoders"

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for e-waste deposits, medicine donations, and earnings"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }

            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    // ============================================================
    // 1. E-WASTE DEPOSIT NOTIFICATION
    // ============================================================
    fun notifyEwasteDeposit(userId: String, userName: String, category: String) {
        val title = "♻️ New E-Waste Deposit"
        val body = "$userName deposited $category"

        // Save to Firestore
        saveToFirestore(userId, title, body, "e-waste")

        // Show system notification
        showSystemNotification(title, body, "♻️")
    }

    // ============================================================
    // 2. MEDICINE DONATION NOTIFICATION
    // ============================================================
    fun notifyMedicineDonation(userId: String, userName: String, medicineName: String) {
        val title = "💊 New Medicine Donation"
        val body = "$userName donated $medicineName"

        // Save to Firestore
        saveToFirestore(userId, title, body, "medicine")

        // Show system notification
        showSystemNotification(title, body, "💊")
    }

    // ============================================================
    // 3. EARNINGS ADDED NOTIFICATION
    // ============================================================
    fun notifyEarningsAdded(userId: String, amount: Int, totalEarnings: Int) {
        val title = "💰 Earnings Added!"
        val body = "You earned ৳$amount! Total: ৳$totalEarnings"

        // Save to Firestore
        saveToFirestore(userId, title, body, "earnings")

        // Show system notification
        showSystemNotification(title, body, "💰")
    }

    // ============================================================
    // 4. DEPOSIT APPROVED NOTIFICATION
    // ============================================================
    fun notifyDepositApproved(userId: String, category: String, amount: Int) {
        val title = "✅ Deposit Approved!"
        val body = "Your $category deposit earned ৳$amount"

        // Save to Firestore
        saveToFirestore(userId, title, body, "approved")

        // Show system notification
        showSystemNotification(title, body, "✅")
    }

    // ============================================================
    // 5. MEDICINE APPROVED NOTIFICATION
    // ============================================================
    fun notifyMedicineApproved(userId: String, medicineName: String) {
        val title = "💊 Medicine Approved!"
        val body = "Your $medicineName donation is verified and ready for collection"

        // Save to Firestore
        saveToFirestore(userId, title, body, "medicine_approved")

        // Show system notification
        showSystemNotification(title, body, "💊")
    }

    // ============================================================
    // 6. MEDICINE COLLECTED NOTIFICATION
    // ============================================================
    fun notifyMedicineCollected(userId: String, medicineName: String) {
        val title = "📦 Medicine Collected!"
        val body = "Your $medicineName donation has been collected by a patient"

        // Save to Firestore
        saveToFirestore(userId, title, body, "medicine_collected")

        // Show system notification
        showSystemNotification(title, body, "📦")
    }

    // ============================================================
    // 7. SMART BIN OPENED NOTIFICATION
    // ============================================================
    fun notifyBinOpened(userId: String) {
        val title = "🗑️ Smart Bin Opened!"
        val body = "Place your e-waste inside the bin"

        // Save to Firestore
        saveToFirestore(userId, title, body, "bin")

        // Show system notification
        showSystemNotification(title, body, "🗑️")
    }

    // ============================================================
    // 8. WITHDRAWAL REQUEST NOTIFICATION
    // ============================================================
    fun notifyWithdrawalRequested(userId: String, amount: Int, method: String) {
        val title = "💳 Withdrawal Requested"
        val body = "৳$amount requested via $method. Processing..."

        // Save to Firestore
        saveToFirestore(userId, title, body, "withdraw")

        // Show system notification
        showSystemNotification(title, body, "💳")
    }

    // ============================================================
    // 9. WITHDRAWAL COMPLETED NOTIFICATION
    // ============================================================
    fun notifyWithdrawalCompleted(userId: String, amount: Int, method: String) {
        val title = "✅ Withdrawal Completed!"
        val body = "৳$amount sent to your $method account"

        // Save to Firestore
        saveToFirestore(userId, title, body, "withdraw_done")

        // Show system notification
        showSystemNotification(title, body, "✅")
    }

    // ============================================================
    // 10. ADMIN NOTIFICATION (Web Dashboard)
    // ============================================================
    fun notifyAdmin(userName: String, type: String, itemName: String) {
        val data = hashMapOf(
            "userName" to userName,
            "type" to type,
            "item" to itemName,
            "message" to "$userName submitted $itemName for $type",
            "timestamp" to System.currentTimeMillis(),
            "read" to false
        )
        db.collection("web_notifications").add(data)
    }

    // ============================================================
    // PRIVATE HELPER METHODS
    // ============================================================
    private fun saveToFirestore(userId: String, title: String, body: String, type: String) {
        val data = hashMapOf(
            "userId" to userId,
            "title" to title,
            "body" to body,
            "type" to type,
            "read" to false,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("notifications").add(data)
    }

    private fun showSystemNotification(title: String, body: String, icon: String) {
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("$icon $title")
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}