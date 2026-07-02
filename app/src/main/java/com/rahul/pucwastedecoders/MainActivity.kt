package com.rahul.pucwastedecoders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private val realtimeDb = FirebaseDatabase.getInstance()
    private var userId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Get device ID
        userId = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown"

        // Create notification channel
        createNotificationChannel()

        // Request notification permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        // Setup bottom navigation
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        // Set default fragment
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeFragment())
                .commit()
        }

        // Navigation listener
        bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_ewaste -> EwasteFragment()
                R.id.nav_medicine -> MedicineFragment()
                R.id.nav_notifications -> NotificationsFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> HomeFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()
            true
        }

        // Start IoT bin listener
        startBinListener()
    }

    private fun startBinListener() {
        val binRef = realtimeDb.getReference("bin/opened")

        binRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isOpened = snapshot.getValue(Boolean::class.java) ?: false

                if (isOpened) {
                    // Update HomeFragment if visible
                    val homeFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
                    if (homeFragment is HomeFragment) {
                        homeFragment.onBinOpened()
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "puc_channel",
                "PUC Waste Decoders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for e-waste deposits, medicine donations, and earnings"
                enableLights(true)
                enableVibration(true)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Navigation functions
    fun navigateToEwaste() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, EwasteFragment())
            .commit()
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_ewaste
    }

    fun navigateToMedicine() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, MedicineFragment())
            .commit()
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_medicine
    }

    fun navigateToHome() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, HomeFragment())
            .commit()
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_home
    }

    fun navigateToNotifications() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, NotificationsFragment())
            .commit()
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_notifications
    }

    fun navigateToProfile() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ProfileFragment())
            .commit()
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_profile
    }

    fun navigateToRewards() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, RewardsFragment())
            .commit()
        findViewById<BottomNavigationView>(R.id.bottomNav).selectedItemId = R.id.nav_rewards
    }
}