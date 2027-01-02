# StayEase — Cambodia Stay & Room Booking Android App

**StayEase** is a modern Android application for discovering and booking **Hotels, Guesthouses, and Homestays across Cambodia** (Phnom Penh, Siem Reap, Kampot, Kep). Built with **Kotlin**, **Jetpack Compose (Material 3)**, **Jetpack Navigation 3**, **Firebase (Auth, Cloud Firestore, Cloud Messaging)**, and **Cloudinary** on a 100% free-tier cloud architecture, with automatic offline fallback to a pre-seeded mock repository.

---

## Features

### Traveller Experience
- **Animated Brand Splash & Edge-to-Edge UI**: Custom Compose `Canvas` + `PathMeasure` vector splash screen with Forest Green & Soft Sage Material 3 theme.
- **Guest & Authenticated Flows**: Browse properties freely as a guest, or sign in via **Email/Password** or **Google Sign-In (Android Credential Manager)**, with registration and password reset.
- **Discovery & Smart Search**:
  - Home screen with location/district selector, category chips, Featured carousel, Recommended properties, Recently Added list, and in-app notifications.
  - Explore screen with live text search, check-in/check-out date pickers, guest stepper, price range slider, amenity filters, availability toggle, and 5 sorting modes.
- **Property & Multi-Room Details**:
  - Swipeable `HorizontalPager` photo gallery, room-level real-time date availability (`Booked` / `Occupied` states), amenities, host contact dialog, Google Maps directions (`geo:` intent), and verified guest reviews with star ratings.
- **3-Step Instant Booking Flow**:
  - Room Selection → Guest Details (pre-filled from profile + validation) → Review & Backend-Verified Confirmation (double-booking prevention via Firestore atomic `WriteBatch`).
- **Favorites & My Bookings**:
  - Optimistic Firestore-synced saved stays with rollback on error.
  - Status-filtered bookings (`Confirmed`, `Completed`, `Cancelled`), cancellation flow, native **Share** sheet (`ACTION_SEND`), and **zero-permission on-device Receipt Photo** attachment stored in app-private `filesDir`.
- **Live Persistent Preferences**:
  - Instant **English / Khmer (`ភាសាខ្មែរ`)** UI localization via `CompositionLocal`.
  - Live **USD (`$`) / KHR (`៛`)** currency conversion (`1 USD = 4,100 KHR`) persisted via `SharedPreferences`.
  - Profile editing, notification preference toggles synced with OS runtime permissions, and support dialogs.

### Notifications & Permissions
- **Android 13+ 3-State Notification Permission Controller**: Auto-prompts once, displays a rationale dialog if denied once, and directs to Android Notification Settings if permanently denied, automatically refreshing on `ON_RESUME`.
- **Local & Push Notifications (FCM)**: High-importance `BigTextStyle` notifications for booking confirmations, cancellations, and remote push messages with deep-link routing (`singleTop` + `onNewIntent`).

### Admin Portal (Single-Admin RBAC)
- **KPI Dashboard**: Live metrics for active listings, confirmed bookings, and total revenue.
- **Listings & Multi-Room CRUD**: Create, edit, preview, pause/resume, and delete properties; upload up to 8 local photos directly to **Cloudinary** (auto-compressed & downscaled) or choose preset photos; manage multiple room types per property; one-tap starter data seeding.
- **All Bookings Management**: Inspect guest contact details & special requests and cancel reservations.
- **Income Analytics**: Interactive 6M / 12M custom Compose `Canvas` bar chart with animated bars, Month-over-Month (`MoM%`) trends, stay-type revenue breakdown, and monthly summary table.

---

## Tech Stack & Architecture

StayEase follows **MVVM (Model–View–ViewModel)** + **Repository Pattern** + **Unidirectional Data Flow (UDF)**:

| Layer | Technology |
| :--- | :--- |
| **Language & Build** | Kotlin `2.3.20`, Java 21 Toolchain, AGP `9.5.3`, Gradle Version Catalog (`libs.versions.toml`), `minSdk 26`, `compileSdk/targetSdk 37` |
| **UI & Theme** | Jetpack Compose (BOM `2026.03.01`), Material 3, Material Icons Extended, Coil `2.7.0`, Custom Canvas Animations |
| **Navigation** | Jetpack Navigation 3 (`1.0.1`) with type-safe `@Serializable NavKey` back stack |
| **Async & State** | Kotlin Coroutines (`1.10.2`), `StateFlow`, `combine`, `stateIn`, `collectAsStateWithLifecycle` |
| **Authentication** | Firebase Auth (Email/Password) + Android Credential Manager (`androidx.credentials` + `googleid` with SHA-256 nonce) |
| **Database & Rules** | Cloud Firestore (`asia-southeast1`) with real-time snapshot listeners, transactions, atomic `WriteBatch`, and Zero-Trust `firestore.rules` |
| **Media Hosting** | Cloudinary Unsigned REST Upload (`HttpURLConnection` multipart upload with 2-pass `BitmapFactory` downscaling & JPEG compression) |
| **Messaging** | Firebase Cloud Messaging (FCM) + Android `NotificationManager` channels |

---

## Project Structure

```text
StayEase/
├── firebase.json                        # Firebase Auth & Firestore config (asia-southeast1)
├── firestore.rules                      # Production Firestore security rules (RBAC & PII isolation)
├── firestore.indexes.json               # Firestore index configuration
├── gradle/libs.versions.toml            # Centralized dependency version catalog
└── app/src/main/java/com/example/stayease/
    ├── MainActivity.kt                  # Single-activity entry, edge-to-edge, splash crossfade, FCM deep-link intent
    ├── NavigationKeys.kt                # Type-safe @Serializable Navigation 3 NavKey routes
    ├── Navigation.kt                    # NavDisplay, back stack management, tab switching & admin route guard
    ├── model/
    │   └── Models.kt                    # Immutable domain models (Listing, RoomOption, Booking, User, Review, date utils)
    ├── data/
    │   ├── StayEaseRepository.kt        # Repository interface contract
    │   ├── StayEaseRepositoryProvider.kt# Thread-safe singleton (Firebase auto-detect with Mock fallback)
    │   ├── MockStayEaseRepository.kt    # Offline in-memory repository seeded with Cambodia stays
    │   ├── firebase/
    │   │   ├── FirebaseCollections.kt   # Firestore collection & field key constants
    │   │   ├── FirebaseMappers.kt       # R8-safe bidirectional Firestore document mappers
    │   │   ├── FirebaseStayEaseRepository.kt # Real-time listeners, atomic booking batches & review transactions
    │   │   └── GoogleSignInHelper.kt    # Credential Manager + Google ID token helper
    │   └── cloudinary/
    │       ├── CloudinaryConfig.kt      # Unsigned Cloudinary upload configuration
    │       └── CloudinaryImageUploader.kt # Multipart REST uploader with image compression
    ├── preferences/
    │   ├── StayEaseAppPreferences.kt    # Persistent SharedPreferences + StateFlow (currency, language, alerts)
    │   └── StayEaseLocalization.kt      # Live USD/KHR formatter & English/Khmer strings (CompositionLocal)
    ├── notifications/
    │   ├── StayEaseNotificationHelper.kt      # Channels, BigTextStyle builders & PendingIntent routing
    │   ├── NotificationPermissionController.kt# 3-state Android 13+ runtime permission controller & banner
    │   └── StayEaseFirebaseMessagingService.kt# FCM token & incoming push handler
    ├── util/
    │   └── StayEaseDeviceActions.kt     # Implicit ACTION_SEND sharing & atomic local receipt storage
    └── ui/
        ├── StayEaseViewModel.kt         # Reactive multi-filter StateFlow pipeline & repository commands
        ├── theme/                       # Color.kt, Theme.kt (8dp spacing grid), Type.kt (Khmer-safe line heights)
        ├── components/
        │   └── StayEaseComponents.kt    # Cards, headers, filter modal, date picker, bottom nav bar
        └── screens/                     # 11 Compose screens (Splash, SignIn, Home, Explore, Detail,
                                         # GuestInfo, BookingConfirm, MyTrips, SavedStays, Profile, AdminPanel)
```

---

## Firestore Data Model & Security Highlights

`firestore.rules` enforces strict server-side validation and privacy isolation:

- **`users/{uid}`**: Private PII; readable/writable only by the owner or admin. Role escalation is blocked (`role` is immutable for non-admins); client deletes are forbidden.
- **`listings/{listingId}`**: Publicly readable catalog. Only admins can create/delete/edit listings; authenticated travellers may only append 1 valid review at a time (`reviews`, `rating`, `updatedAt`).
- **`listings/{listingId}/bookedSlots/{bookingId}`**: Public, **zero-PII** availability windows (`roomId`, `checkInDate`, `checkOutDate`, `status`) used to check date overlaps without exposing guest data. Verified via `existsAfter()` / `getAfter()` against the matching booking in an atomic `WriteBatch`.
- **`bookings/{bookingId}`**: Strictly restricted to the booking owner (`userId == auth.uid`) and admin. Server enforces `totalPriceUsd == pricePerNightUsd * totalNights` and cancel-only updates (`CONFIRMED -> CANCELLED`).

---

## Getting Started

### Prerequisites
- **Android Studio** (supporting AGP `9.5.3` / Kotlin `2.3.20`)
- **JDK 21**
- Android Emulator or physical device running **Android 8.0 (API 26)+**

### 1. Run Immediately (Offline Mock Mode)
1. Clone the repository and open it in Android Studio.
2. Sync Gradle and run the `app` configuration.
3. If `app/google-services.json` is not present, StayEase automatically runs with `MockStayEaseRepository` pre-seeded with 6 Cambodia properties and multi-month sample bookings.

**Demo Accounts (Mock Mode):**
- **Traveller**: `traveller@stayease.kh` / `123456`
- **Admin**: `admin@stayease.kh` / `admin123`

**From a terminal (Windows, JDK 21 or newer):**
```
gradlew.bat :app:installDebug        # build and install
gradlew.bat :app:testDebugUnitTest   # run the unit tests
```

### 2. Connect Live Firebase Backend
1. Create a Firebase project and add an Android app with package name `com.example.stayease` (include your debug SHA-1 fingerprint for Google Sign-In).
2. Download `google-services.json` and place it at `app/google-services.json`. The Google Services Gradle plugin activates automatically on sync.
3. In Firebase Console, enable **Authentication** (Email/Password + Google Sign-In) and **Cloud Firestore** (region `asia-southeast1`).
4. Deploy Firestore security rules:
   ```bash
   firebase deploy --only firestore:rules
   ```
5. *(Optional)* Update the bootstrap admin UID/email in `firestore.rules` and `FirebaseStayEaseRepository.kt`, then sign in as admin and tap **Seed Starter Stays** in the Admin Panel if Firestore is empty.

### 3. Configure Cloudinary Image Uploads (Optional)
Edit `app/src/main/java/com/example/stayease/data/cloudinary/CloudinaryConfig.kt` with your free Cloudinary `CLOUD_NAME` and unsigned `UPLOAD_PRESET`:
```kotlin
object CloudinaryConfig {
    const val CLOUD_NAME: String = "your_cloud_name"
    const val UPLOAD_PRESET: String = "your_unsigned_preset"
    const val BASE_FOLDER: String = "stayease/listings"
}
```
