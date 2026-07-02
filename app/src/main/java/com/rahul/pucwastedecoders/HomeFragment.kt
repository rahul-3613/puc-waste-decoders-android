package com.rahul.pucwastedecoders

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var tvEarnings: TextView
    private lateinit var tvDeposits: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvStatusSub: TextView
    private lateinit var tvBinIndicator: TextView

    private val db = FirebaseFirestore.getInstance()
    private val realtimeDb = FirebaseDatabase.getInstance()
    private var binListener: ValueEventListener? = null
    private var userId: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Init views
        tvEarnings = view.findViewById(R.id.tvEarnings)
        tvDeposits = view.findViewById(R.id.tvDeposits)
        tvStatus = view.findViewById(R.id.tvStatus)
        tvStatusSub = view.findViewById(R.id.tvStatusSub)
        tvBinIndicator = view.findViewById(R.id.tvBinIndicator)

        // Get device ID
        userId = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        // Load user data
        loadUserData()

        // Listen to IoT bin status
        listenToBinStatus()

        // Button clicks
        view.findViewById<Button>(R.id.btnDonate)?.setOnClickListener {
            (activity as? MainActivity)?.navigateToMedicine()
        }

        view.findViewById<Button>(R.id.btnRewards)?.setOnClickListener {
            (activity as? MainActivity)?.navigateToRewards()
        }

        view.findViewById<Button>(R.id.btnNotifications)?.setOnClickListener {
            (activity as? MainActivity)?.navigateToNotifications()
        }

        view.findViewById<Button>(R.id.btnProfile)?.setOnClickListener {
            (activity as? MainActivity)?.navigateToProfile()
        }

        // Withdraw buttons
        view.findViewById<TextView>(R.id.btnBkash)?.setOnClickListener {
            openWithdraw("bkash")
        }

        view.findViewById<TextView>(R.id.btnNagad)?.setOnClickListener {
            openWithdraw("nagad")
        }

        view.findViewById<TextView>(R.id.btnUpay)?.setOnClickListener {
            openWithdraw("upay")
        }

        // QR Scan button
        view.findViewById<Button>(R.id.btnScanQR)?.setOnClickListener {
            // TODO: Implement QR Scanner
            Toast.makeText(requireContext(), "QR Scanner coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadUserData() {
        db.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val earnings = snapshot.getLong("totalEarnings")?.toInt() ?: 0
                val deposits = snapshot.getLong("totalDeposits")?.toInt() ?: 0

                tvEarnings.text = "৳ $earnings"
                tvDeposits.text = deposits.toString()
            }
    }

    private fun listenToBinStatus() {
        val binRef = realtimeDb.getReference("bin/opened")

        binListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isOpened = snapshot.getValue(Boolean::class.java) ?: false

                if (isOpened) {
                    tvBinIndicator.text = "●"
                    tvBinIndicator.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                    tvStatus.text = "✅ Bin is OPEN — deposit now!"
                    tvStatusSub.text = "Place your e-waste inside"
                } else {
                    tvBinIndicator.text = "●"
                    tvBinIndicator.setTextColor(android.graphics.Color.parseColor("#546E7A"))
                    tvStatus.text = "⏳ Waiting for deposit..."
                    tvStatusSub.text = "Scan QR code on the bin"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvStatus.text = "❌ Connection error"
                tvStatusSub.text = "Check internet connection"
            }
        }

        binRef.addValueEventListener(binListener!!)
    }

    private fun openWithdraw(method: String) {
        val url = when (method.lowercase()) {
            "bkash" -> "https://www.bkash.com/"
            "nagad" -> "https://www.nagad.com.bd/"
            "upay" -> "https://www.upay.com.bd/"
            else -> "https://www.bkash.com/"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binListener?.let {
            realtimeDb.getReference("bin/opened").removeEventListener(it)
        }
    }

    fun onBinOpened() {
        tvStatus.text = "✅ Bin is OPEN — deposit now!"
        tvStatusSub.text = "Place your e-waste inside"
        tvBinIndicator.text = "●"
        tvBinIndicator.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
    }
}