# Android Jetpack Compose & Firebase MVVM Architecture Guide

This guide documents the architectural patterns, directory structure, and coding conventions observed in the `FireBaseMVVM` and `Midterm` projects. It serves as a reference for building scalable Android applications using Kotlin, Jetpack Compose, and Firebase.

## 1. Directory Structure & Organization

The projects follow a clean **MVVM (Model-View-ViewModel)** separation of concerns. The source code is organized into the following packages:

```
app/src/main/java/com/example/project/
├── model/       # Data classes (Firestore entities)
├── repo/        # Repository layer (Firebase interactions)
├── viewmodel/   # logic and state holders
├── ui/          # Composable screens and theme
│   └── theme/
├── util/        # (Optional) Helper classes (e.g., UiState)
└── MainActivity.kt # Entry point & Navigation
```

---

## 2. Authentication & User Context

Authentication logic is centralized within the **ViewModel**. This keeps the UI logic clean and allows the ViewModel to gatekeep data access based on the user's state.

### Key Patterns:
1.  **FirebaseAuth Instance:** Initialized directly in the ViewModel.
2.  **User Email/ID Access:** The ViewModel exposes helper functions or StateFlows to provide the current user's details to the UI.
3.  **Reactive Auth State:** The ViewModel observes the current user or checks `auth.currentUser` to decide whether to show the Login screen or Content screen.

**Example (`MainViewModel.kt`):**
```kotlin
class MainViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    // Expose current user email to UI
    val currentUserEmail = MutableStateFlow(auth.currentUser?.email ?: "No Email")

    fun login(email: String, pass: String) {
        auth.signInWithEmailAndPassword(email, pass)
            .addOnSuccessListener {
                // Update state or navigate
            }
    }

    fun logout() {
        auth.signOut()
        // Clear local data/state
    }
}
```

---

## 3. Data Layer: Models & Repository

### 3.1 Data Models
Models are simple Kotlin `data classes`.
*   **Requirement:** Must have default values for all properties (e.g., `val id: String = ""`) to allow Firestore's automatic deserialization (`toObject`).
*   **ID Handling:** The document ID is usually not stored *inside* the document but is added manually after fetching.

**Example (`TodoItem.kt`):**
```kotlin
data class TodoItem(
    val id: String = "",         // ID populated after fetch
    val userEmail: String = "",  // Optional: Audit who created it
    val content: String = "",
    val isDone: Boolean = false
)
```

### 3.2 Repository Pattern
The repository handles all Firestore operations. It uses **Coroutines** for single-shot operations and **Flows** for real-time updates.

**Pattern for Real-time Updates (`callbackFlow`):**
This is the standard "M-style" pattern for observing Firestore collections.

```kotlin
fun getTodos(): Flow<List<TodoItem>> = callbackFlow {
    val user = auth.currentUser
    if (user == null) {
        trySend(emptyList())
        close()
        return@callbackFlow
    }

    // Listen to specific collection
    val listener = db.collection("users")
        .document(user.uid)
        .collection("todos")
        .addSnapshotListener { snapshot, _ ->
            val items = snapshot?.documents?.mapNotNull { doc ->
                // Convert Firestore doc to Object and attach ID
                doc.toObject(TodoItem::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            trySend(items) // Emit new list
        }

    // Clean up listener when Flow is cancelled
    awaitClose { listener.remove() }
}
```

**Pattern for Writes (`suspend` functions):**
Use `await()` to treat Firebase async calls as synchronous coroutines.

```kotlin
suspend fun addTodo(item: TodoItem) {
    val user = auth.currentUser ?: return
    
    db.collection("users")
        .document(user.uid)
        .collection("todos")
        .add(item)
        .await() // key: wait for completion
}
```

---

## 4. Data Storage Strategy (User-Centric)

To segregate data per user, follow the **Sub-collection Pattern**.

*   **Path:** `users/{userId}/{resourceName}/{documentId}`
*   **Benefit:** Automatically isolates user data. Security rules are easier to write (`request.auth.uid == userId`).

**Structure Visualization:**
```
(Collection) users
    └── (Document) <User_UID>
          └── (Collection) todos
                ├── (Document) Auto-ID-1 { content: "Buy milk", ... }
                └── (Document) Auto-ID-2 { content: "Walk dog", ... }
```

*Contrast:* The "Midterm" project used a root-level `orders` collection. This is simpler but requires manual filtering (`.whereEqualTo("userEmail", email)`) and is less secure for private user data.

---

## 5. UI State & Navigation

### 5.1 UI State Handling
Use a **Sealed Class** to define the strict states of your view.

```kotlin
// util/UiState.kt
sealed class UiState {
    object Loading : UiState()
    object AuthRequired : UiState() // Show Login Screen
    object Authenticated : UiState() // Show Main Content
}
```

### 5.2 Navigation Approaches

**Option A: Conditional Rendering (Simpler, Used in `FireBaseMVVM`)**
Good for simple "Login -> Home" flows.
```kotlin
// MainActivity.kt
val uiState by viewModel.uiState.collectAsState()

when (uiState) {
    UiState.AuthRequired -> LoginScreen(vm)
    UiState.Authenticated -> TodoScreen(vm)
}
```

**Option B: Jetpack Navigation (Standard, Used in `Midterm`)**
Better for apps with multiple screens (Login -> List -> Detail).
```kotlin
// MainActivity.kt
val navController = rememberNavController()
NavHost(navController, startDestination = "login") {
    composable("login") { LoginScreen(navController) }
    composable("home") { HomeScreen(navController) }
}
```

---

## Summary Checklist (The "M-Style")
1.  [ ] **No Context in ViewModel:** Never pass `Context` or `Activity` to ViewModels.
2.  [ ] **Flows for Data:** Always use `StateFlow` or `SharedFlow` to expose data to UI.
3.  [ ] **Firestore `toObject`:** Ensure data classes have default values for all fields.
4.  [ ] **User Sub-collections:** Store private data under `users/{uid}/...`.
5.  [ ] **Clean Up:** Always use `awaitClose` inside `callbackFlow` to remove Firestore listeners.
