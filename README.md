# 🎓 Namma Skill — Android App

**Self-Employment & Vocational Training Discovery Platform**  
Powered by GenAI · Firebase · Google Maps · Android 8.0+

---

## 📋 Project Overview

Namma Skill connects job-seekers with government vocational training programs (Skill Development Centers). It supports real-time batch listings, AI-powered course recommendations, geolocation-based center discovery, multilingual support, and an admin portal for center managers.

---

## 🏗️ Architecture

```
MVVM + Clean Architecture + Hilt DI
├── data/
│   ├── model/          → Data classes (CourseBatch, Candidate, etc.)
│   ├── repository/     → Firebase + GenAI repositories
│   └── firebase/       → FCM Service
├── viewmodel/          → All ViewModels (StateFlow-based)
├── ui/
│   ├── home/           → HomeFragment, MapFragment, Adapters
│   ├── courses/        → CoursesFragment, CourseDetailFragment
│   ├── apply/          → ApplyActivity (one-click apply + AI summary)
│   ├── stories/        → SuccessStories
│   ├── profile/        → User profile & preferences
│   └── admin/          → AdminActivity (batch CRUD)
├── di/                 → Hilt modules
└── utils/              → PrefsManager, LocationUtils
```

---

## ✨ Features Implemented

| Feature | Status | Details |
|---|---|---|
| Real-time Batch Listings | ✅ | Firebase Realtime Database, Flow-based |
| Course Filtering | ✅ | Trade, Duration, District, Availability |
| Geolocation Center Discovery | ✅ | Haversine distance, Google Maps markers |
| One-click Apply Workflow | ✅ | GenAI summary → FirebaseDB submission |
| Interest Ping / Callback | ✅ | Stored in Firebase, admin-visible |
| Push Notifications | ✅ | FCM with trade preference filtering |
| Success Stories | ✅ | Real + simulated, photo/video support |
| GenAI Course Recommender | ✅ | Anthropic Claude API, top-5 ranked |
| GenAI Candidate Summary | ✅ | Language-aware profile generation |
| Multilingual UI | ✅ | EN, HI, KN, TA, TE (Android resources) |
| Admin Portal | ✅ | Post / Edit / Delete batches |
| Firebase Auth | ✅ | Phone OTP based |
| Offline Support | ✅ | Firebase disk persistence enabled |

---

## 🚀 Setup Instructions

### 1. Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- Firebase project (Blaze plan recommended for Functions)

### 2. Firebase Setup
1. Create a Firebase project at https://console.firebase.google.com
2. Add an Android app with package name `com.nammaskill`
3. Download `google-services.json` and place it in `app/`
4. Enable:
   - **Authentication** → Phone Sign-In
   - **Realtime Database** → create database
   - **Cloud Messaging** (FCM)
   - **Storage** (for photo/video uploads)
5. Apply the database rules from `firebase-database-rules.json`

### 3. API Keys
Edit `app/src/main/res/values/strings.xml`:
```xml
<string name="google_maps_key">YOUR_GOOGLE_MAPS_API_KEY</string>
```

Edit `GenAIRepository.kt`:
```kotlin
private const val API_KEY_PLACEHOLDER = "YOUR_ANTHROPIC_API_KEY"
```

> **Security**: For production, store API keys in `local.properties` and read via `BuildConfig` using the Secrets Gradle Plugin.

### 4. Build
```bash
./gradlew assembleDebug
```

---

## 🗄️ Firebase Database Structure

```
namma-skill-db/
├── batches/
│   └── {batchId}/
│       ├── tradeName, tradeId, centerId, centerName
│       ├── district, state
│       ├── startDate, endDate, durationMonths
│       ├── totalSeats, availableSeats
│       ├── eligibility, minAge, maxAge, minEducation
│       ├── stipendPerMonth, certificationType
│       └── isActive, postedAt
├── centers/
│   └── {centerId}/
│       ├── name, address, district, state, pincode
│       ├── latitude, longitude
│       └── contactPhone, contactEmail, adminUid
├── trades/
│   └── {tradeId}/ → name, sector, descriptions (en/hi/kn/ta/te)
├── users/
│   └── {uid}/ → Candidate profile
├── applications/
│   └── {appId}/ → CourseApplication
├── interest_pings/
│   └── {pingId}/ → InterestPing
├── success_stories/
│   └── {storyId}/ → SuccessStory
└── admins/
    └── {uid}: true
```

---

## 🤖 GenAI Integration

Uses **Anthropic Claude** API for:

1. **Candidate Summary Generator** — Generates a personalized 150–200 word profile summary for a trade application in the user's preferred language.

2. **Course Recommender** — Analyzes candidate profile against available batches and returns top-5 ranked recommendations with reasoning.

3. **Dynamic Translation** — For dynamic strings not covered by Android resource files.

### API Call Flow
```
User Triggers → ViewModel → GenAIRepository → OkHttp → Anthropic API
                                                    ↓
                                         Response Parsed → StateFlow → UI
```

---

## 🌐 Multilingual Support

| Language | Code | Resource Folder |
|---|---|---|
| English | en | values/ |
| Hindi | hi | values-hi/ |
| Kannada | kn | values-kn/ |
| Tamil | ta | values-ta/ |
| Telugu | te | values-te/ |

Runtime language switching is handled by restarting the Activity with updated `Locale` configuration.

---

## 🔔 Push Notifications

FCM is used for batch alerts. Notification payload:
```json
{
  "to": "<fcm_token>",
  "notification": { "title": "New Batch!", "body": "Electrician course in Mysuru" },
  "data": { "batchId": "abc123", "tradeId": "electrician" }
}
```

Trade preference matching is done server-side via Firebase Cloud Functions (to be implemented separately).

---

## 📱 Minimum Requirements

- **Android 8.0** (API 26) and above
- **RAM**: 2 GB recommended
- **Internet**: Required for real-time data; Firebase offline persistence handles brief outages

---

## 🔒 Security Notes

- Firebase rules enforce per-user data access
- Admin writes are gated by the `admins/` node
- API keys must be moved to secure config before production release
- Use Firebase App Check to prevent abuse of the Realtime Database

---

## 📦 Key Dependencies

| Library | Purpose |
|---|---|
| Firebase Realtime DB | Live batch management |
| Firebase Auth | Phone OTP sign-in |
| Firebase Messaging | Push notifications |
| Google Maps SDK | Center map view |
| Google Play Location | GPS-based discovery |
| Hilt | Dependency injection |
| Retrofit + OkHttp | Anthropic API calls |
| Glide | Image loading |
| ExoPlayer | Video playback (stories) |
| Room | Local caching |
| DataStore | User preferences |
| Coroutines + Flow | Async data streams |
| Lottie | Animations |

---

## 👥 Admin Portal

Admins access `AdminActivity` (web-equivalent on Android):
- Post new batch listings
- Edit existing batches (seats, dates, eligibility)
- Delete inactive batches
- View interest pings and applications

For a **web-based admin portal**, consider deploying a React/Firebase Hosting app using the same Firebase project.

---

## 📄 License

MIT License — Free for government and non-profit use.

---

*Built for India's Skill India Mission — empowering vocational learners across states.*
