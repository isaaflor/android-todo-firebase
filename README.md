# Cloud-Based ToDo List (Jetpack Compose + Firebase)

A modern Android application developed as a final academic project to demonstrate integration between mobile front-end and cloud back-end.

## 🚀 Features
- **Firebase Authentication:** Secure login and sign-up using Email/Password.
- **Cloud Firestore:** Real-time NoSQL database for task persistence.
- **User Isolation:** Each user can only access and manage their own tasks.
- **Modern UI:** Built entirely with Jetpack Compose and Material 3.

## 🏗️ Architecture & Decisions
The project follows the **MVVM (Model-View-ViewModel)** architectural pattern, ensuring a clean separation of concerns:

- **Model:** Defines the `Todo` data class with Firestore mapping annotations (`@PropertyName`).
- **View:** Composed of declarative UI screens (Login, SignUp, List, AddEdit) using Jetpack Compose.
- **ViewModel:** Manages UI state using `StateFlow` and handles business logic through `UiEvents`.
- **Repository Pattern:** Abstracted data layer that communicates with Firebase Firestore, making the app's data source easy to swap or test.

## 🛠️ Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Navigation:** Type-safe Navigation Compose with Kotlin Serialization.
- **Backend:** Firebase Auth & Cloud Firestore.
- **Asynchrony:** Kotlin Coroutines & Flow for real-time data streaming.

## 📸 Screen Structure
1. **Login/SignUp:** Entry points for authentication.
2. **Task List:** Real-time list synced with Firestore.
3. **Add/Edit Task:** Dynamic screen for creating or modifying tasks.
