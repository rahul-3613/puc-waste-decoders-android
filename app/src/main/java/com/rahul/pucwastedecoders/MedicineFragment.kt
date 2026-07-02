package com.rahul.pucwastedecoders

import android.app.DatePickerDialog
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.text.SimpleDateFormat
import java.util.*

class MedicineFragment : Fragment(R.layout.fragment_medicine) {

    private lateinit var ivMedicineImage: ImageView
    private lateinit var tvImageHint: TextView
    private lateinit var etMedicineName: EditText
    private lateinit var etQuantity: EditText
    private lateinit var etExpiry: EditText
    private lateinit var etDescription: EditText
    private lateinit var spinnerLocation: Spinner
    private lateinit var tvDonationStatus: TextView
    private lateinit var tvStatusSubtext: TextView
    private lateinit var tvStatusIcon: TextView
    private lateinit var btnSubmit: Button
    private lateinit var rvDonationHistory: RecyclerView

    private var selectedImageUri: Uri? = null
    private var selectedType = "Tablet"
    private var selectedLocation = ""
    private var userId: String = ""

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val donationList = mutableListOf<MedicineDonationItem>()
    private lateinit var historyAdapter: MedicineHistoryAdapter

    private val locations = listOf(
        "-- Select Donation Location --",
        "Chittagong General Hospital",
        "Chittagong Medical College",
        "250 Bed General Hospital",
        "Pahartali Health Complex",
        "Hathazari Upazila Health Complex",
        "Sitakunda Upazila Health Complex",
        "Boalkhali Upazila Health Complex",
        "Rangunia Upazila Health Complex",
        "City Corp Booth - CDA Avenue (Fri 3-5PM)",
        "City Corp Booth - Jubilee Road (Sat 10-12PM)",
        "City Corp Booth - Tiger Pass (Sun 9-11AM)"
    )

    private val pickImageLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            ivMedicineImage.setImageURI(uri)
            tvImageHint.text = "✅ Photo selected"
            tvImageHint.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Init views
        ivMedicineImage = view.findViewById(R.id.ivMedicineImage)
        tvImageHint = view.findViewById(R.id.tvImageHint)
        etMedicineName = view.findViewById(R.id.etMedicineName)
        etQuantity = view.findViewById(R.id.etQuantity)
        etExpiry = view.findViewById(R.id.etExpiry)
        etDescription = view.findViewById(R.id.etDescription)
        spinnerLocation = view.findViewById(R.id.spinnerLocation)
        tvDonationStatus = view.findViewById(R.id.tvDonationStatus)
        tvStatusSubtext = view.findViewById(R.id.tvStatusSubtext)
        tvStatusIcon = view.findViewById(R.id.tvStatusIcon)
        btnSubmit = view.findViewById(R.id.btnSubmitMedicine)
        rvDonationHistory = view.findViewById(R.id.rvDonationHistory)

        // Get device ID
        userId = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        // Setup location spinner
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            locations
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLocation.adapter = adapter
        spinnerLocation.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, v: View?, pos: Int, id: Long) {
                selectedLocation = if (pos == 0) "" else locations[pos]
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        // Medicine type buttons
        val btnTablet = view.findViewById<TextView>(R.id.btnTypeTablet)
        val btnSyrup = view.findViewById<TextView>(R.id.btnTypeSyrup)
        val btnInjection = view.findViewById<TextView>(R.id.btnTypeInjection)
        val btnOther = view.findViewById<TextView>(R.id.btnTypeOther)
        val typeBtns = listOf(btnTablet, btnSyrup, btnInjection, btnOther)
        val typeNames = listOf("Tablet", "Syrup", "Injection", "Other")

        typeBtns.forEachIndexed { index, btn ->
            btn.setOnClickListener {
                selectedType = typeNames[index]
                typeBtns.forEach {
                    it.setBackgroundColor(android.graphics.Color.parseColor("#0A1628"))
                    it.setTextColor(android.graphics.Color.parseColor("#78909C"))
                }
                btn.setBackgroundColor(android.graphics.Color.parseColor("#2E7D32"))
                btn.setTextColor(android.graphics.Color.WHITE)
            }
        }

        // Image picker
        ivMedicineImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Expiry date picker
        etExpiry.setOnClickListener { showDatePicker() }

        // Submit button
        btnSubmit.setOnClickListener {
            submitDonation()
        }

        // Setup history
        historyAdapter = MedicineHistoryAdapter(donationList) { item, position ->
            confirmDelete(item, position)
        }
        rvDonationHistory.layoutManager = LinearLayoutManager(requireContext())
        rvDonationHistory.adapter = historyAdapter

        // Load donation history
        loadDonationHistory()

        updateStatus("Ready to donate", "Fill all details and submit", "⏳")
    }

    private fun updateStatus(main: String, sub: String, icon: String) {
        tvDonationStatus.text = main
        tvStatusSubtext.text = sub
        tvStatusIcon.text = icon
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                etExpiry.setText(String.format("%02d/%02d/%04d", day, month + 1, year))
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun submitDonation() {
        val name = etMedicineName.text.toString().trim()
        val quantity = etQuantity.text.toString().trim()

        if (name.isEmpty()) {
            etMedicineName.error = "Medicine name is required"
            etMedicineName.requestFocus()
            return
        }

        if (quantity.isEmpty()) {
            etQuantity.error = "Quantity is required"
            etQuantity.requestFocus()
            return
        }

        if (selectedLocation.isEmpty()) {
            Toast.makeText(requireContext(), "Please select a donation location", Toast.LENGTH_SHORT).show()
            return
        }

        // Get user name
        db.collection("users").document(userId)
            .get()
            .addOnSuccessListener { doc ->
                val userName = doc.getString("name") ?: "Unknown User"

                val donationData = hashMapOf(
                    "userId" to userId,
                    "userName" to userName,
                    "name" to name,
                    "quantity" to quantity,
                    "expiry" to etExpiry.text.toString().trim(),
                    "type" to selectedType,
                    "description" to etDescription.text.toString().trim(),
                    "location" to selectedLocation,
                    "status" to "pending",
                    "timestamp" to System.currentTimeMillis(),
                    "notified" to false
                )

                db.collection("donations").add(donationData)
                    .addOnSuccessListener { docRef ->
                        Toast.makeText(requireContext(), "✅ Donation submitted!", Toast.LENGTH_SHORT).show()
                        updateStatus("Pending approval", "Admin will verify your donation", "⏳")
                        tvStatusIcon.text = "⏳"
                        tvStatusIcon.setTextColor(android.graphics.Color.parseColor("#FFA726"))

                        if (selectedImageUri != null) {
                            uploadImage(docRef.id)
                        }

                        resetForm()
                        loadDonationHistory()
                        sendWebNotification(userName, name)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Could not get user info", Toast.LENGTH_SHORT).show()
            }
    }

    private fun uploadImage(docId: String) {
        if (selectedImageUri == null) return

        val ref = storage.reference.child("donations/$docId.jpg")
        ref.putFile(selectedImageUri!!)
            .addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    db.collection("donations").document(docId)
                        .update("imageUrl", uri.toString())
                }
            }
    }

    private fun sendWebNotification(userName: String, medicineName: String) {
        val notificationData = hashMapOf(
            "userId" to userId,
            "userName" to userName,
            "medicineName" to medicineName,
            "type" to "medicine",
            "message" to "$userName donated $medicineName",
            "timestamp" to System.currentTimeMillis(),
            "read" to false
        )
        db.collection("web_notifications").add(notificationData)
    }

    private fun loadDonationHistory() {
        db.collection("donations")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, _ ->
                if (snapshots != null) {
                    donationList.clear()
                    for (doc in snapshots.documents) {
                        donationList.add(
                            MedicineDonationItem(
                                id = doc.id,
                                name = doc.getString("name") ?: "",
                                quantity = doc.getString("quantity") ?: "",
                                status = doc.getString("status") ?: "pending",
                                timestamp = doc.getLong("timestamp") ?: 0,
                                location = doc.getString("location") ?: "",
                                imageUrl = doc.getString("imageUrl") ?: "",
                                type = doc.getString("type") ?: ""
                            )
                        )
                    }
                    historyAdapter.notifyDataSetChanged()
                }
            }
    }

    private fun confirmDelete(item: MedicineDonationItem, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Donation")
            .setMessage("Delete this donation record?")
            .setPositiveButton("Delete") { _, _ ->
                if (item.id.isNotEmpty()) {
                    db.collection("donations").document(item.id).delete()
                        .addOnSuccessListener {
                            donationList.removeAt(position)
                            historyAdapter.notifyItemRemoved(position)
                            Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
                        }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetForm() {
        etMedicineName.text.clear()
        etQuantity.text.clear()
        etExpiry.text.clear()
        etDescription.text.clear()
        selectedImageUri = null
        ivMedicineImage.setImageResource(android.R.drawable.ic_menu_camera)
        tvImageHint.text = "Tap to capture medicine photo"
        tvImageHint.setTextColor(android.graphics.Color.parseColor("#546E7A"))
        spinnerLocation.setSelection(0)
        selectedLocation = ""
    }
}

// Data Class
data class MedicineDonationItem(
    val id: String = "",
    val name: String = "",
    val quantity: String = "",
    val status: String = "pending",
    val timestamp: Long = 0,
    val location: String = "",
    val imageUrl: String = "",
    val type: String = ""
)

// Adapter
class MedicineHistoryAdapter(
    private val items: MutableList<MedicineDonationItem>,
    private val onDelete: (MedicineDonationItem, Int) -> Unit
) : RecyclerView.Adapter<MedicineHistoryAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(android.R.id.text1)
        val tvStatus: TextView = view.findViewById(android.R.id.text2)
        val tvTime: TextView = view.findViewById(android.R.id.text3)
        val btnDelete: Button = view.findViewById(android.R.id.button1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_3, parent, false)
        val btnDelete = Button(parent.context)
        btnDelete.text = "Delete"
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = "💊 ${item.name} (${item.quantity})"
        holder.tvStatus.text = when (item.status) {
            "approved" -> "✅ Approved"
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
        holder.tvTime.text = dateFormat.format(Date(item.timestamp))
    }

    override fun getItemCount(): Int = items.size
}