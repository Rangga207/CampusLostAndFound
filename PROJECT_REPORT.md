# CAMPUS LOST & FOUND SYSTEM — TECHNICAL PROJECT REPORT

---

## 1. INTRODUCTION
The **Campus Lost & Found System** is a mobile Android application engineered using Java, Android XML, and Firebase services. The application serves as a centralized, real-time campus platform enabling university students and staff to report, track, claim, and recover lost or found personal belongings across campus facilities.

---

## 2. BACKGROUND OF THE PROBLEM
University campuses host thousands of students, faculty, and visitors daily. Personal items such as student IDs, electronics (laptops, phones, wireless earbuds), wallets, keys, and textbooks are frequently misplaced or found. Traditional approaches (physical notice boards, scattered group chats, or physical lost-and-found desks) suffer from low visibility, slow response times, lack of searchability, and security vulnerabilities.

---

## 3. PROBLEM STATEMENT
Misplaced belongings on campus cause anxiety, academic disruption, and financial loss for students. Existing manual systems lack centralized real-time updates, image verification, user ownership controls, and efficient category filtering.

---

## 4. PROJECT OBJECTIVES
1. Develop a native Android application using Java and Material Design 3 UI.
2. Implement secure Email/Password Authentication restricted to President University students (`@student.president.ac.id`).
3. Establish Cloud Firestore as a NoSQL real-time cloud database.
4. Integrate a 100% free **Base64 Photo Encoding & Cloud Storage Solution** directly within Cloud Firestore, ensuring cross-device image sharing without requiring paid cloud storage buckets or credit cards.
5. Provide real-time keyword search, category filtering, user report management, and direct reporter email contact.

---

## 5. CLIENT & SYSTEM REQUIREMENTS
* **Language**: Java 11
* **Min SDK**: API 24 (Android 7.0 Nougat)
* **Target SDK**: API 35 (Android 15)
* **Backend Infrastructure**: Firebase Authentication, Cloud Firestore Database
* **UI Toolkit**: Material Design 3 Components, ConstraintLayout, RecyclerView, CardView
* **Media & Image Handling**: Full-resolution Camera Capture via FileProvider, Gallery picker, JPEG Base64 Encoding (max 800px at 75% quality), Base64 decoding & Glide image caching.

---

## 6. PROPOSED SOLUTION
A modern Android application connecting students through cloud synchronization. Users log in with their university credentials (`@student.president.ac.id`), report lost or found items with location tags and photos encoded in Base64 strings, browse real-time listings on a dynamic dashboard, and contact item posters directly.

---

## 7. SYSTEM FEATURES
1. **User Registration & Profile**: Email/Password account creation with student details (Full Name, Student ID, Email ending with `@student.president.ac.id`, Major selection from 10 campus majors).
2. **User Authentication & Session Persistence**: Secure login with auto-login session persistence across app restarts.
3. **Live Dashboard**: Real-time listing of items using Firestore snapshot listeners (`addSnapshotListener`).
4. **Search & Category Filtering**: Instant client-side filtering by item name, location, description, or category.
5. **Report Lost Item**: Form with title, category, location, description, and full-resolution camera/gallery photo upload encoded into lightweight Base64 string payload.
6. **Report Found Item**: Form with title, category, location found, description, and photo upload encoded into Base64 string payload.
7. **Item Details View**: Detailed view showing high-resolution photo with Base64 decoding, report type badge (`LOST`/`FOUND`), status badge (`ACTIVE`/`CLAIMED`/`RETURNED`/`CLOSED`), reporter info, and email contact intent button.
8. **My Reports & Management**: Dedicated screen listing user-submitted posts with options to edit details/status or permanently delete reports.
9. **User Profile & Stats**: View student profile information, total posts, active posts, and resolved statistics with sign-out capability.

---

## 8. TECHNOLOGY STACK
* **IDE**: Android Studio
* **Language**: Java
* **UI Design**: Android XML Layouts + Material 3 Components
* **Authentication**: Firebase Authentication
* **Database**: Cloud Firestore
* **Image Loading & Decoding**: Native Base64 Decoder + Glide (`4.16.0`)
* **Architecture Pattern**: Activity-based with Model-View-Adapter (MVA) pattern

---

## 9. FIREBASE ARCHITECTURE & DATA SCHEMAS

### Collection: `users`
* **Document ID**: Auth User UID (`mAuth.getCurrentUser().getUid()`)
* **Fields**:
  * `fullName` (String)
  * `studentId` (String)
  * `email` (String)
  * `major` (String)
  * `createdAt` (Timestamp)

### Collection: `items`
* **Document ID**: Auto-generated document ID (`db.collection("items").document().getId()`)
* **Fields**:
  * `itemId` (String)
  * `userId` (String) — Reporter Auth UID
  * `reporterName` (String)
  * `reporterEmail` (String)
  * `itemName` (String)
  * `category` (String: Electronics, Documents, Clothing, Keys, Accessories, Books, Other)
  * `description` (String)
  * `location` (String)
  * `reportDate` (Timestamp)
  * `imageUrl` (String: Base64 encoded JPEG string or URL)
  * `reportType` (String: `LOST` or `FOUND`)
  * `status` (String: `ACTIVE`, `CLAIMED`, `RETURNED`, `CLOSED`)
  * `createdAt` (Timestamp)
  * `updatedAt` (Timestamp)

---

## 10. BASE64 PHOTO ENCODING ARCHITECTURE (100% FREE SOLUTION)

### Why Base64 Photo Encoding Was Selected:
1. **0% Cost (100% Free)**: Eliminates external cloud storage bucket payment/credit card requirements while remaining completely free on Firebase Spark Plan.
2. **Real-time Cross-Device Sync**: Because Base64 photo strings are stored inside Firestore documents, all students on any Android device immediately see item photos in real-time.
3. **High Optimization**: Images are compressed (max 800px on long side, 75% quality JPEG), producing compact Base64 strings (~60 - 90 KB) that transfer instantly.

---

## 11. JAVA CODEBASE STRUCTURE & FILE INDEX

| File Name | Description / Purpose |
| :--- | :--- |
| **`MainActivity.java`** | App launch activity; auto-checks active Firebase sessions and routes user to Dashboard or Welcome screen. |
| **`LoginActivity.java`** | Handles user authentication via `signInWithEmailAndPassword` with President University email restriction (`@student.president.ac.id`). |
| **`RegisterActivity.java`** | Registers new accounts via `createUserWithEmailAndPassword` with university email domain validation and writes user profiles to Firestore `users/{uid}`. |
| **`DashboardActivity.java`** | Main home screen; features real-time Firestore sync (`addSnapshotListener`), search bar, category dropdown filter, and list display. |
| **`ReportLostActivity.java`** | Handles lost item reporting, full-res camera photo capture via FileProvider, Base64 JPEG encoding, gallery image pick, and Firestore document creation. |
| **`ReportFoundActivity.java`** | Handles found item reporting with full-res camera/gallery photo Base64 encoding and Firestore document creation. |
| **`ItemDetailActivity.java`** | Displays complete item details with Base64 image decoding, status badges, and launches `Intent.ACTION_SENDTO` to email reporter. |
| **`MyReportsActivity.java`** | Displays user's submitted posts with options to view, edit, or delete items. |
| **`EditReportActivity.java`** | Form to update existing item name, category, status (`ACTIVE`, `CLAIMED`, `RETURNED`, `CLOSED`), location, and description. |
| **`ProfileActivity.java`** | Displays user profile information, student details, report statistics, and sign-out button. |
| **`Item.java`** | Java POJO model class for Firestore `items` collection serialization/deserialization. |
| **`User.java`** | Java POJO model class for Firestore `users` collection. |
| **`ItemAdapter.java`** | Custom `RecyclerView.Adapter` binding items to `item_card.xml` with dynamic status badge styling and Base64 image rendering. |

---

## 12. XML LAYOUT FILES INDEX

| XML Layout File | Associated Activity / View |
| :--- | :--- |
| **`activity_main.xml`** | Welcome screen with brand logo, system status, and action buttons. |
| **`activity_login.xml`** | Login form with university email, password toggle, and registration link. |
| **`activity_register.xml`** | Registration form with inputs, major selector (10 majors), and terms checkbox. |
| **`activity_dashboard.xml`** | Dashboard header, quick report buttons, search input, category dropdown, and `RecyclerView`. |
| **`activity_report_lost.xml`** | Lost item report form with camera & gallery buttons and image preview. |
| **`activity_report_found.xml`** | Found item report form with camera & gallery buttons and image preview. |
| **`activity_item_detail.xml`** | Detailed view displaying full photo, badges, reporter card, and email contact button. |
| **`activity_my_reports.xml`** | RecyclerView layout for user-submitted posts. |
| **`activity_edit_report.xml`** | Form for editing report fields and updating status. |
| **`activity_profile.xml`** | Student profile details card, statistics summary card, and logout button. |
| **`item_card.xml`** | Material CardView component for `RecyclerView` list items. |

---

## 13. SECURITY IMPLEMENTATION & FIRESTORE RULES

### Cloud Firestore Security Rules (`firestore.rules`)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read: if request.auth != null;
      allow create, update, delete: if request.auth != null && request.auth.uid == userId;
    }
    match /items/{itemId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null
        && request.resource.data.userId == request.auth.uid
        && request.resource.data.reportType in ['LOST', 'FOUND']
        && request.resource.data.status in ['ACTIVE', 'CLAIMED', 'RETURNED', 'CLOSED']
        && request.resource.data.itemName is string && request.resource.data.itemName.size() > 0
        && request.resource.data.category is string && request.resource.data.category.size() > 0
        && request.resource.data.location is string && request.resource.data.location.size() > 0;
      allow update: if request.auth != null
        && resource.data.userId == request.auth.uid
        && request.resource.data.userId == resource.data.userId
        && request.resource.data.reportType == resource.data.reportType
        && request.resource.data.status in ['ACTIVE', 'CLAIMED', 'RETURNED', 'CLOSED'];
      allow delete: if request.auth != null && resource.data.userId == request.auth.uid;
    }
  }
}
```

---

## 14. COMPARISON: FIREBASE VS. LOCAL SQLITE DATABASE

| Feature | Cloud Firebase Solution | Local SQLite Database |
| :--- | :--- | :--- |
| **Data Sync** | Instant multi-device cloud synchronization | Restricted to single local device |
| **Real-time Updates** | Real-time snapshot listeners (`addSnapshotListener`) | Requires manual poll or local triggers |
| **User Authentication** | Managed cloud authentication with encrypted sessions | Must write manual password hashing/storage |
| **Image Management** | Base64 Photo Encoding inside Cloud Firestore (100% Free) | Bloats local SQLite DB or local device storage |
| **Data Loss Risk** | Zero loss; stored safely in Google Cloud | High loss risk if app data is cleared or phone lost |

---

## 15. LIMITATIONS & FUTURE IMPROVEMENTS
* **Current Limitations**: Requires internet connection for real-time cloud sync; relies on device email client for contacting reporters.
* **Future Enhancements**:
  1. In-app real-time messaging between lost and found users.
  2. Push notifications (Firebase Cloud Messaging) when matching items are posted.
  3. AI-powered image recognition for auto-categorizing items.
