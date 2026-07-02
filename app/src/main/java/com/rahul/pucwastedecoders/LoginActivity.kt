package com.rahul.pucwastedecoders

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class LoginActivity : AppCompatActivity() {

    private lateinit var ivProfileImage: ImageView
    private lateinit var ivEditPhoto: ImageView
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvDeviceId: TextView

    private var selectedImageUri: Uri? = null
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val pickImageLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            ivProfileImage.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Init views
        ivProfileImage = findViewById(R.id.ivProfileImage)
        ivEditPhoto = findViewById(R.id.ivEditPhoto)
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        btnLogin = findViewById(R.id.btnLogin)
        tvDeviceId = findViewById(R.id.tvDeviceId)

        // Get device ID
        val deviceId = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"
        tvDeviceId.text = deviceId

        // Check if user already exists
        checkExistingUser(deviceId)

        // Photo picker
        ivProfileImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        ivEditPhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Login button
        btnLogin.setOnClickListener {
            loginUser(deviceId)
        }
    }

    private fun checkExistingUser(deviceId: String) {
        db.collection("users").document(deviceId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // User exists, auto-fill
                    etName.setText(document.getString("name") ?: "")
                    etEmail.setText(document.getString("email") ?: "")

                    // Load profile image if exists
                    val photoUrl = document.getString("photoUrl")
                    if (!photoUrl.isNullOrEmpty()) {
                        // Load image using Glide or Picasso
                        // For now, just show placeholder
                    }

                    Toast.makeText(this, "Welcome back!", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun loginUser(deviceId: String) {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty()) {
            etName.error = "Name is required"
            etName.requestFocus()
            return
        }

        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            return
        }

        // Save to Firestore
        val userData = hashMapOf(
            "name" to name,
            "email" to email,
            "deviceId" to deviceId,
            "totalEarnings" to 0,
            "totalDeposits" to 0,
            "updatedAt" to System.currentTimeMillis()
        )

        db.collection("users").document(deviceId)
            .set(userData)
            .addOnSuccessListener {
                // Upload profile image if selected
                if (selectedImageUri != null) {
                    uploadProfileImage(deviceId)
                } else {
                    // No image, proceed to main
                    goToMainActivity()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun uploadProfileImage(deviceId: String) {
        if (selectedImageUri == null) return

        val ref = storage.reference.child("profile_images/$deviceId.jpg")
        ref.putFile(selectedImageUri!!)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    // Save photo URL to Firestore
                    db.collection("users").document(deviceId)
                        .update("photoUrl", uri.toString())
                        .addOnSuccessListener {
                            goToMainActivity()
                        }
                }
            }
            .addOnFailureListener {
                // Image upload failed, but user is still saved
                goToMainActivity()
            }
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}