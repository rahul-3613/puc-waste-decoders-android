package com.rahul.pucwastedecoders

import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.*

class EwasteFragment : Fragment(R.layout.fragment_ewaste) {

    private lateinit var ivEwasteImage: ImageView
    private lateinit var tvImageHint: TextView
    private lateinit var etSearchCategory: EditText
    private lateinit var tvSelectedCategory: TextView
    private lateinit var rvCategories: RecyclerView
    private lateinit var tvDepositStatus: TextView
    private lateinit var tvStatusSubtext: TextView
    private lateinit var tvStatusIcon: TextView
    private lateinit var btnSubmit: Button
    private lateinit var rvDepositHistory: RecyclerView

    private var selectedImageUri: Uri? = null
    private var selectedCategory: String = ""
    private var userId: String = ""

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val depositList = mutableListOf<DepositItem>()
    private lateinit var historyAdapter: DepositAdapter

    private val pickImageLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            ivEwasteImage.setImageURI(uri)
            tvImageHint.text = "✅ Photo selected"
            tvImageHint.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivEwasteImage = view.findViewById(R.id.ivEwasteImage)
        tvImageHint = view.findViewById(R.id.tvImageHint)
        etSearchCategory = view.findViewById(R.id.etSearchCategory)
        tvSelectedCategory = view.findViewById(R.id.tvSelectedCategory)
        rvCategories = view.findViewById(R.id.rvCategories)
        tvDepositStatus = view.findViewById(R.id.tvDepositStatus)
        tvStatusSubtext = view.findViewById(R.id.tvStatusSubtext)
        tvStatusIcon = view.findViewById(R.id.tvStatusIcon)
        btnSubmit = view.findViewById(R.id.btnSubmitEwaste)
        rvDepositHistory = view.findViewById(R.id.rvDepositHistory)

        userId = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        val categories = EwasteCategoryAdapter.getDefaultCategories()
        val categoryAdapter = EwasteCategoryAdapter(categories) { category ->
            selectedCategory = category
            tvSelectedCategory.text = category
            etSearchCategory.setText(category)
            updateStatus("Category selected", "Ready to submit", "✅")
        }
        rvCategories.layoutManager = LinearLayoutManager(requireContext())
        rvCategories.adapter = categoryAdapter

        etSearchCategory.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                categoryAdapter.filter(s.toString())
                val query = s.toString()
                if (query.isNotEmpty()) {
                    val match = categories.find { it.equals(query, ignoreCase = true) }
                    if (match != null) {
                        selectedCategory = match
                        tvSelectedCategory.text = match
                        updateStatus("Category selected", "Ready to submit", "✅")
                    }
                }
            }
        })

        ivEwasteImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnSubmit.setOnClickListener {
            submitDeposit()
        }

        historyAdapter = DepositAdapter(depositList)
        rvDepositHistory.layoutManager = LinearLayoutManager(requireContext())
        rvDepositHistory.adapter = historyAdapter

        loadDepositHistory()
        updateStatus("Ready", "Select a category and take photo", "⏳")
    }

    private fun updateStatus(main: String, sub: String, icon: String) {
        tvDepositStatus.text = main
        tvStatusSubtext.text = sub
        tvStatusIcon.text = icon
    }

    private fun submitDeposit() {
        if (selectedCategory.isEmpty()) {
            Toast.makeText(requireContext(), "Please select a category", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedImageUri == null) {
            Toast.makeText(requireContext(), "Please take a photo", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val userName = doc.getString("name") ?: "Unknown User"

                val depositData = hashMapOf(
                    "userId" to userId,
                    "userName" to userName,
                    "type" to "e-waste",
                    "category" to selectedCategory,
                    "status" to "pending",
                    "earnings" to 0,
                    "timestamp" to System.currentTimeMillis(),
                    "notified" to false
                )

                db.collection("deposits").add(depositData)
                    .addOnSuccessListener { docRef ->
                        Toast.makeText(requireContext(), "✅ Deposit submitted!", Toast.LENGTH_SHORT).show()
                        updateStatus("Pending approval", "Admin will verify your deposit", "⏳")
                        tvStatusIcon.text = "⏳"
                        tvStatusIcon.setTextColor(android.graphics.Color.parseColor("#FFA726"))

                        uploadImage(docRef.id)
                        resetForm()
                        loadDepositHistory()
                        sendWebNotification(userName, selectedCategory)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
    }

    private fun uploadImage(docId: String) {
        if (selectedImageUri == null) return

        val ref = storage.reference.child("deposits/$docId.jpg")
        ref.putFile(selectedImageUri!!)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    db.collection("deposits").document(docId)
                        .update("imageUrl", uri.toString())
                }
            }
    }

    private fun sendWebNotification(userName: String, category: String) {
        val notificationData = hashMapOf(
            "userId" to userId,
            "userName" to userName,
            "category" to category,
            "type" to "e-waste",
            "message" to "$userName deposited $category",
            "timestamp" to System.currentTimeMillis(),
            "read" to false
        )
        db.collection("web_notifications").add(notificationData)
    }

    private fun loadDepositHistory() {
        db.collection("deposits")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) {
                    depositList.clear()
                    for (doc in snapshots.documents) {
                        depositList.add(
                            DepositItem(
                                id = doc.id,
                                userName = doc.getString("userName") ?: "",
                                category = doc.getString("category") ?: "",
                                status = doc.getString("status") ?: "pending",
                                earnings = doc.getLong("earnings")?.toInt() ?: 0,
                                timestamp = doc.getLong("timestamp") ?: 0,
                                imageUrl = doc.getString("imageUrl") ?: "",
                                type = doc.getString("type") ?: "e-waste"
                            )
                        )
                    }
                    historyAdapter.notifyDataSetChanged()
                }
            }
    }

    private fun resetForm() {
        selectedCategory = ""
        selectedImageUri = null
        tvSelectedCategory.text = "None"
        etSearchCategory.text.clear()
        ivEwasteImage.setImageResource(android.R.drawable.ic_menu_camera)
        tvImageHint.text = "Tap to capture or select image"
        tvImageHint.setTextColor(android.graphics.Color.parseColor("#546E7A"))
    }
}

// Data Classes
data class DepositItem(
    val id: String = "",
    val userName: String = "",
    val category: String = "",
    val status: String = "pending",
    val earnings: Int = 0,
    val timestamp: Long = 0,
    val imageUrl: String = "",
    val type: String = "e-waste"
)

class DepositAdapter(
    private val items: List<DepositItem>
) : RecyclerView.Adapter<DepositAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategory: TextView = view.findViewById(android.R.id.text1)
        val tvStatus: TextView = view.findViewById(android.R.id.text2)
        val tvEarnings: TextView = view.findViewById(android.R.id.text3)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_3, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvCategory.text = "♻️ ${item.category}"
        holder.tvStatus.text = when (item.status) {
            "approved" -> "✅ Approved - ৳${item.earnings}"
            "collected" -> "📦 Collected"
            "rejected" -> "❌ Rejected"
            else -> "⏳ Pending"
        }
        holder.tvStatus.setTextColor(
            when (item.status) {
                "approved" -> android.graphics.Color.parseColor("#4CAF50")
                "collected" -> android.graphics.Color.parseColor("#42A5F5")
                "rejected" -> android.graphics.Color.parseColor("#EF5350")
                else -> android.graphics.Color.parseColor("#FFA726")
            }
        )
        holder.tvEarnings.text = dateFormat.format(Date(item.timestamp))
    }

    override fun getItemCount(): Int = items.size
}