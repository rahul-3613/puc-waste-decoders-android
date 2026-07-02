package com.rahul.pucwastedecoders

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore

class RewardsFragment : Fragment(R.layout.fragment_rewards) {

    private lateinit var tvCurrentEarnings: TextView
    private lateinit var tvNextMilestone: TextView
    private lateinit var progressReward: ProgressBar
    private lateinit var tvProgressText: TextView

    private val db = FirebaseFirestore.getInstance()
    private var userId: String = ""
    private var currentEarnings: Int = 0

    private val rewardTiers = mapOf(
        1 to 50,
        2 to 100,
        3 to 200,
        4 to 350,
        5 to 500
    )

    private val tierNames = mapOf(
        1 to "BRONZE",
        2 to "SILVER",
        3 to "GOLD",
        4 to "PLATINUM",
        5 to "ECO CHAMPION"
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCurrentEarnings = view.findViewById(R.id.tvCurrentEarnings)
        tvNextMilestone = view.findViewById(R.id.tvNextMilestone)
        progressReward = view.findViewById(R.id.progressReward)
        tvProgressText = view.findViewById(R.id.tvProgressText)

        userId = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        loadEarnings()
        setupRewardButtons(view)
    }

    private fun loadEarnings() {
        db.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                currentEarnings = snapshot.getLong("totalEarnings")?.toInt() ?: 0
                tvCurrentEarnings.text = "৳ $currentEarnings"

                updateProgress()
                updateRewardStatus()
            }
    }

    private fun updateProgress() {
        val nextTier = rewardTiers.entries.firstOrNull { it.value > currentEarnings }
        val previousTier = rewardTiers.entries.lastOrNull { it.value <= currentEarnings }

        if (nextTier == null) {
            tvNextMilestone.text = "🎉 You've unlocked all rewards!"
            progressReward.progress = 100
            tvProgressText.text = "🏆 MAX LEVEL"
        } else {
            val nextAmount = nextTier.value
            val prevAmount = previousTier?.value ?: 0
            val tierName = tierNames[nextTier.key] ?: "Next Reward"

            tvNextMilestone.text = "Earn ৳$nextAmount to unlock $tierName"

            val range = nextAmount - prevAmount
            val earned = currentEarnings - prevAmount
            val progress = if (range > 0) ((earned.toFloat() / range) * 100).toInt() else 0

            progressReward.progress = progress.coerceIn(0, 100)
            tvProgressText.text = "৳$currentEarnings / ৳$nextAmount"
        }
    }

    private fun updateRewardStatus() {
        val statusIds = listOf(
            R.id.tvRewardStatus1,
            R.id.tvRewardStatus2,
            R.id.tvRewardStatus3,
            R.id.tvRewardStatus4,
            R.id.tvRewardStatus5
        )

        val btnIds = listOf(
            R.id.btnReward1,
            R.id.btnReward2,
            R.id.btnReward3,
            R.id.btnReward4,
            R.id.btnReward5
        )

        statusIds.forEachIndexed { index, statusId ->
            val threshold = rewardTiers[index + 1] ?: 0
            val tvStatus = view?.findViewById<TextView>(statusId)
            val btnClaim = view?.findViewById<Button>(btnIds[index])

            tvStatus?.let {
                if (currentEarnings >= threshold) {
                    it.text = "✅ UNLOCKED"
                    it.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
                    it.setBackgroundColor(android.graphics.Color.parseColor("#1B2E1B"))
                    btnClaim?.visibility = View.VISIBLE
                } else {
                    it.text = "🔒 LOCKED"
                    it.setTextColor(android.graphics.Color.parseColor("#546E7A"))
                    it.setBackgroundColor(android.graphics.Color.parseColor("#0A1628"))
                    btnClaim?.visibility = View.GONE
                }
            }
        }
    }

    private fun setupRewardButtons(view: View) {
        val websiteUrl = "https://puc-ecohealth.netlify.app/"

        val btnIds = listOf(
            R.id.btnReward1,
            R.id.btnReward2,
            R.id.btnReward3,
            R.id.btnReward4,
            R.id.btnReward5
        )

        for (btnId in btnIds) {
            val btn = view.findViewById<Button>(btnId)
            btn?.setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(websiteUrl)))
            }
        }
    }
}