package com.rahul.pucwastedecoders

import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

class NotificationsFragment : Fragment(R.layout.fragment_notifications) {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var tvNotificationCount: TextView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var btnMarkAllRead: Button

    private val db = FirebaseFirestore.getInstance()
    private val notificationList = mutableListOf<NotifItem>()
    private lateinit var adapter: NotifAdapter
    private var userId: String = ""

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvNotifications = view.findViewById(R.id.rvNotifications)
        tvNotificationCount = view.findViewById(R.id.tvNotificationCount)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)
        btnMarkAllRead = view.findViewById(R.id.btnMarkAllRead)

        userId = Settings.Secure.getString(
            requireContext().contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        adapter = NotifAdapter(notificationList)
        rvNotifications.layoutManager = LinearLayoutManager(requireContext())
        rvNotifications.adapter = adapter

        loadNotifications()

        btnMarkAllRead.setOnClickListener {
            markAllRead()
        }
    }

    private fun loadNotifications() {
        db.collection("notifications")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null || snapshots == null) return@addSnapshotListener

                notificationList.clear()

                for (doc in snapshots.documents) {
                    val title = doc.getString("title") ?: "Notification"
                    val body = doc.getString("body") ?: ""
                    val read = doc.getBoolean("read") ?: false
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val type = doc.getString("type") ?: "general"

                    notificationList.add(
                        NotifItem(
                            id = doc.id,
                            icon = getIconForType(type),
                            title = title,
                            description = body,
                            time = dateFormat.format(Date(timestamp)),
                            timestamp = timestamp,
                            read = read,
                            status = if (read) "Read" else "Unread",
                            statusColor = if (read) "#546E7A" else "#4CAF50"
                        )
                    )
                }

                val unreadCount = notificationList.count { !it.read }
                tvNotificationCount.text = "$unreadCount unread"

                if (notificationList.isEmpty()) {
                    layoutEmpty.visibility = View.VISIBLE
                    rvNotifications.visibility = View.GONE
                } else {
                    layoutEmpty.visibility = View.GONE
                    rvNotifications.visibility = View.VISIBLE
                    adapter.notifyDataSetChanged()
                }
            }
    }

    private fun getIconForType(type: String): String {
        return when (type) {
            "earnings" -> "💰"
            "deposit" -> "✅"
            "medicine" -> "💊"
            "e-waste" -> "♻️"
            "bin" -> "🗑️"
            "withdraw" -> "💳"
            else -> "📱"
        }
    }

    private fun markAllRead() {
        val batch = db.batch()
        val unreadDocs = notificationList.filter { !it.read }

        if (unreadDocs.isEmpty()) {
            Toast.makeText(requireContext(), "No unread notifications", Toast.LENGTH_SHORT).show()
            return
        }

        for (item in unreadDocs) {
            val ref = db.collection("notifications").document(item.id)
            batch.update(ref, "read", true)
        }

        batch.commit()
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "✅ All marked as read", Toast.LENGTH_SHORT).show()
                notificationList.forEach { it.read = true }
                adapter.notifyDataSetChanged()
                tvNotificationCount.text = "0 unread"
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "❌ Failed to mark all read", Toast.LENGTH_SHORT).show()
            }
    }
}

// Data Class
data class NotifItem(
    val id: String = "",
    val icon: String = "📱",
    val title: String = "",
    val description: String = "",
    val time: String = "",
    val timestamp: Long = 0,
    var read: Boolean = false,
    val status: String = "Unread",
    val statusColor: String = "#4CAF50"
)

// Adapter
class NotifAdapter(
    private val items: List<NotifItem>
) : RecyclerView.Adapter<NotifAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvIcon)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvBody: TextView = view.findViewById(R.id.tvBody)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val viewUnread: View = view.findViewById(R.id.viewUnread)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvIcon.text = item.icon
        holder.tvTitle.text = item.title
        holder.tvBody.text = item.description
        holder.tvTime.text = item.time

        holder.viewUnread.visibility = if (item.read) View.GONE else View.VISIBLE

        holder.itemView.setBackgroundColor(
            if (item.read) {
                android.graphics.Color.parseColor("#1A2744")
            } else {
                android.graphics.Color.parseColor("#0D2137")
            }
        )

        holder.itemView.setOnClickListener {
            if (!item.read) {
                markAsRead(item.id)
                item.read = true
                holder.viewUnread.visibility = View.GONE
                holder.itemView.setBackgroundColor(android.graphics.Color.parseColor("#1A2744"))
            }
        }
    }

    override fun getItemCount(): Int = items.size

    private fun markAsRead(docId: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("notifications").document(docId)
            .update("read", true)
    }
}