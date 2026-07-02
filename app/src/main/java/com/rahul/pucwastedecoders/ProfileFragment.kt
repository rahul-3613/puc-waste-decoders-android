package com.rahul.pucwastedecoders

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var ivProfileImage: ImageView
    private lateinit var ivEditPhoto: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvEarnings: TextView
    private lateinit var tvDeposits: TextView
    private lateinit var tvRating: TextView
    private lateinit var tvBadge: TextView
    private lateinit var tvTier: TextView
    private lateinit var tvUniversity: TextView
    private lateinit var tvDepartment: TextView
    private lateinit var btnEdit: Button
    private lateinit var btnLogout: Button
    private lateinit var btnVisitWebsite: Button

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private var userId: String = ""
    private var selectedImageUri: Uri? = null

    private val WEBSITE_URL = "https://puc-ecohealth.netlify.app/"

    private val pickImageLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            ivProfileImage.setImageURI(uri)
            uploadProfileImage()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivProfileImage = view.findViewById(R.id.ivProfileImage)
        ivEditPhoto = view.findViewById(R.id.ivEditPhoto)
        tvName = view.findViewById(R.id.tvName)
        tvEmail = view.findViewById(R.id.tvEmail)
        tvEarnings = view.findViewById(R.id.tvEarnings)
        tvDeposits = view.findViewById(R.id.tvDeposits)
        tvRating = view.findViewById(R.id.tvRating)
        tvBadge = view.findViewById(R.id.tvBadge)
        tvTier = view.findViewById(R.id.tvTier)
        tvUniversity = view.findViewById(R.id.tvUniversity)
        tvDepartment = view.findViewById(R.id.tvDepartment)
        btnEdit = view.findViewById(R.id.btnEditProfile)
        btnLogout = view.findViewById(R.id.btnLogout)
        btnVisitWebsite = view.findViewById(R.id.btnVisitWebsite)

        userId = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        loadUserData()
        loadProfileImage()

        ivProfileImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        ivEditPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnEdit.setOnClickListener {
            showEditDialog()
        }

        btnLogout.setOnClickListener {
            logout()
        }

        btnVisitWebsite.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(WEBSITE_URL)))
        }
    }

    private fun loadUserData() {
        db.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val name = snapshot.getString("name") ?: "User"
                val email = snapshot.getString("email") ?: "user@email.com"
                val earnings = snapshot.getLong("totalEarnings")?.toInt() ?: 0
                val deposits = snapshot.getLong("totalDeposits")?.toInt() ?: 0
                val uni = snapshot.getString("university") ?: "PUC"
                val dept = snapshot.getString("department") ?: "CSE"

                tvName.text = name
                tvEmail.text = email
                tvEarnings.text = "৳ $earnings"
                tvDeposits.text = deposits.toString()
                tvUniversity.text = uni
                tvDepartment.text = dept

                updateBadges(earnings)
            }

        db.collection("donations")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshots, _ ->
                val count = snapshots?.size() ?: 0
                tvDeposits.text = count.toString()
            }
    }

    private fun loadProfileImage() {
        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val photoUrl = doc.getString("photoUrl")
                if (!photoUrl.isNullOrEmpty()) {
                    // You can add Glide here: implementation 'com.github.bumptech.glide:glide:4.16.0'
                    // Glide.with(this).load(photoUrl).into(ivProfileImage)
                }
            }
    }

    private fun updateBadges(earnings: Int) {
        when {
            earnings >= 500 -> {
                tvTier.text = "👑 GRAND MASTER"
                tvTier.setTextColor(android.graphics.Color.parseColor("#FFD700"))
                tvBadge.text = "🏅 LEGEND"
            }
            earnings >= 300 -> {
                tvTier.text = "💎 PLATINUM"
                tvTier.setTextColor(android.graphics.Color.parseColor("#E5E4E2"))
                tvBadge.text = "🌟 ELITE"
            }
            earnings >= 200 -> {
                tvTier.text = "🥇 GOLD"
                tvTier.setTextColor(android.graphics.Color.parseColor("#FFD700"))
                tvBadge.text = "⚡ WARRIOR"
            }
            earnings >= 100 -> {
                tvTier.text = "🥈 SILVER"
                tvTier.setTextColor(android.graphics.Color.parseColor("#C0C0C0"))
                tvBadge.text = "🌿 ECO WARRIOR"
            }
            earnings >= 50 -> {
                tvTier.text = "🥉 BRONZE"
                tvTier.setTextColor(android.graphics.Color.parseColor("#CD7F32"))
                tvBadge.text = "🌱 GREEN LEARNER"
            }
            else -> {
                tvTier.text = "⭐ BEGINNER"
                tvTier.setTextColor(android.graphics.Color.parseColor("#78909C"))
                tvBadge.text = "🌱 STARTER"
            }
        }
    }

    private fun uploadProfileImage() {
        if (selectedImageUri == null) return

        val ref = storage.reference.child("profile_images/$userId.jpg")
        ref.putFile(selectedImageUri!!)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    db.collection("users").document(userId)
                        .update("photoUrl", uri.toString())
                        .addOnSuccessListener {
                            Toast.makeText(requireContext(), "✅ Profile photo updated!", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "❌ Failed to upload image", Toast.LENGTH_SHORT).show()
            }
    }

    private fun showEditDialog() {
        val container = LinearLayout(requireContext())
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(40, 20, 40, 0)

        val inputName = EditText(requireContext()).apply {
            hint = "Name"
            setText(tvName.text)
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#78909C"))
        }
        val inputEmail = EditText(requireContext()).apply {
            hint = "Email"
            setText(tvEmail.text)
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#78909C"))
        }
        val inputUni = EditText(requireContext()).apply {
            hint = "University"
            setText(tvUniversity.text)
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#78909C"))
        }
        val inputDept = EditText(requireContext()).apply {
            hint = "Department"
            setText(tvDepartment.text)
            setTextColor(android.graphics.Color.WHITE)
            setHintTextColor(android.graphics.Color.parseColor("#78909C"))
        }

        container.addView(inputName)
        container.addView(inputEmail)
        container.addView(inputUni)
        container.addView(inputDept)

        AlertDialog.Builder(requireContext())
            .setTitle("✎ Edit Profile")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val name = inputName.text.toString().trim()
                val email = inputEmail.text.toString().trim()
                val uni = inputUni.text.toString().trim()
                val dept = inputDept.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val updates = mapOf(
                    "name" to name,
                    "email" to email,
                    "university" to uni,
                    "department" to dept
                )

                db.collection("users").document(userId)
                    .update(updates as Map<String, Any>)
                    .addOnSuccessListener {
                        tvName.text = name
                        tvEmail.text = email
                        tvUniversity.text = uni
                        tvDepartment.text = dept
                        Toast.makeText(requireContext(), "✅ Profile updated!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "❌ Update failed", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logout() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                val prefs = requireContext().getSharedPreferences("puc_profile", Context.MODE_PRIVATE)
                prefs.edit().clear().apply()

                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}