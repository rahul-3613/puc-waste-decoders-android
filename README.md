# PUC Waste Decoders - Android App

A native Android application that lets users deposit e-waste, donate unused medicine, earn coins, track rewards, and manage their account, built as part of the PUC Waste Decoders platform, a Smart E-Waste and Medicine Donation Management System.

**APK Download:** https://drive.google.com/file/d/1zr0XXqrzQdE_i4DCK5uCe7QPE52UlQpA/view?usp=sharing

**Repository:** https://github.com/rahul-3613/puc-waste-decoders-android

---

## Project Background

This Android App was developed for the **Premier University Project Showcase**, a competition held at Premier University Chittagong (PUC). It is one of four connected components in the PUC Waste Decoders ecosystem:

1. **ESP32 IoT Smart Bin** - Hardware unit with an ultrasonic sensor and servo motor that verifies deposits in real time.
2. **Web Application** - Browser-based version of the user platform.
3. **Android Application (this repository)** - The native mobile app where users deposit e-waste, donate medicine, and track rewards.
4. **Admin Dashboard** - The central control panel for monitoring all platform activity.

All four components share a common Firebase backend, keeping deposits, donations, and rewards synced in real time across the physical smart bin and every software layer.

---

## Project Structure and Code

The app is built natively in Kotlin using Android Studio, organized following standard Android project architecture with clearly separated activities, layouts, and Firebase integration logic.

<p align="center">
  <img width="700" alt="Android Studio Project and Kotlin Code Overview" src="https://github.com/user-attachments/assets/a18e6d66-d1d7-4461-b2b1-c26a82bcaa63" />
</p>

<br/>

---

## Login and Sign In

This screen allows users to sign in to their existing account or register as a new user using their email and password. It is the entry point of the app, connecting each user to their personal deposit history, coin balance, and rewards.

<p align="center">
  <img width="260" alt="Login Page" src="https://github.com/user-attachments/assets/45bdf2e2-3fa4-4fef-a4f7-e810438f520d" />
</p>

<br/>

---

## Earn Coins and Income

This screen shows the user's coin balance and total income earned from e-waste deposits. Every verified deposit from the IoT smart bin adds coins to the user's account, which can later be withdrawn as real money through supported payment methods.

<p align="center">
  <img width="260" alt="Earn Coins and Income Page" src="https://github.com/user-attachments/assets/6fed9c85-3d2c-478a-9e53-dcb5b182ff0d" />
</p>

<br/>

---

## Medicine Donation

This screen lets users donate unused medicine by entering the medicine name, quantity, and expiry date. Users choose a donation method, either a direct visit to a nearby health complex or a home pickup by an authorized collector, with multiple hospital and city corporation booth locations available across Chittagong.

<p align="center">
  <img width="260" alt="Medicine Donation Page" src="https://github.com/user-attachments/assets/6b4cf1d6-9917-49e0-9083-874d8380a6b7" />
</p>

<br/>

<p align="center">
  <img width="260" alt="Medicine Donation Details Page" src="https://github.com/user-attachments/assets/9d0b3468-1ae1-4d6d-809f-f75a4c93b114" />
</p>

<br/>

---

## Rewards and Reward Ranking

This screen displays the rewards a user has earned based on their deposit and donation activity, along with a ranking system that shows how the user compares to other contributors on the platform. Higher activity levels unlock better rewards and higher ranks.

<p align="center">
  <img width="260" alt="Rewards Page" src="https://github.com/user-attachments/assets/777d8971-fec2-4b3c-95d2-b8632ebe79cd" />
</p>

<br/>

<p align="center">
  <img width="260" alt="Reward Ranking Page" src="https://github.com/user-attachments/assets/8578255a-4997-44ed-af2a-f0868d36918b" />
</p>

<br/>

---

## Notifications

This screen keeps users updated in real time whenever a deposit is verified by the IoT smart bin, a donation is received, or their coin balance changes. Notifications are pushed directly from Firebase as events happen on the platform.

<p align="center">
  <img width="260" alt="Notifications Page" src="https://github.com/user-attachments/assets/3e582980-c4f4-4b77-9cc3-8dda878a1e07" />
</p>

<br/>

---

## System Data Flow

```
ESP32 IoT Smart Bin (Sensor Verification)
        |
        v
   Firebase Realtime Database
        |
        v
   Android App (Deposits, Donations, Coins, Notifications)
        |
        v
   Admin Dashboard (Monitoring & Management)
```

---

## Features

- User registration and authentication
- E-waste deposit tracking with coin rewards
- Real-time IoT smart bin verification and notifications
- Medicine donation with hospital and pickup location selection
- Coin-based earnings and income tracking
- Reward system with user ranking
- Real-time notifications synced with Firebase
- Clean, mobile-first native Android interface

---

## Tech Stack

- **Language:** Kotlin
- **Backend / Database:** Firebase Realtime Database, Firebase Firestore, Firebase Authentication
- **IDE:** Android Studio
- **Hardware Integration:** ESP32 (Arduino), Ultrasonic Sensor, Servo Motor
- **Architecture:** Standard Android app structure with activity-based navigation

---

## Related Repositories

This Android App is one part of the complete PUC Waste Decoders ecosystem. Related repositories:

- **Admin Dashboard:** https://github.com/rahul-3613/puc-waste-decoders-admin-dashboard
- **Web Application:** https://github.com/rahul-3613/puc-waste-decoders-web-app-
- **ESP32 IoT Firmware** - Coming soon

---

## Installation and Usage

1. Clone the repository:
   ```
   git clone https://github.com/rahul-3613/puc-waste-decoders-android.git
   ```
2. Open the project in Android Studio.
3. Add your own Firebase configuration file (`google-services.json`) to the app module to enable authentication and real-time data sync.
4. Build and run the app on an emulator or physical Android device.

Alternatively, download the pre-built APK directly:

**APK Download:** https://drive.google.com/file/d/1zr0XXqrzQdE_i4DCK5uCe7QPE52UlQpA/view?usp=sharing

---

## Author

**Rahul Singha**
Lead Developer, PUC Waste Decoders
Premier University Chittagong (PUC)
