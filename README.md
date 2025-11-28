# NutriChat 🥗

A personalized recipe assistant Android application built with Kotlin, Jetpack Compose, and Firebase. NutriChat provides AI-powered recipe recommendations tailored to your dietary preferences, health goals, and cooking skills.

## 📱 Features

### Authentication
- **User Registration** - Create a new account with email and password
- **User Login** - Secure authentication using Firebase Auth
- **Password Recovery** - Forgot password functionality

### Personalized Onboarding
A 5-step preference wizard to customize your recipe experience:
1. **Dietary Preferences** - Vegetarian, Vegan, Keto, Paleo, Mediterranean, Low Carb, Gluten Free, and more
2. **Allergies & Intolerances** - Nuts, Dairy, Eggs, Soy, Shellfish, Gluten, Fish, Sesame
3. **Medical Conditions** - Diabetes, Hypertension, Celiac Disease, GERD, Kidney Disease, Heart Disease
4. **Health Goals** - Weight Loss, Muscle Gain, Maintenance, Energy Boost, Heart Health
5. **Meal Preferences** - Favorite cuisines, cooking time, skill level, serving size

### Main Features
- **Home Screen** - Browse personalized recipe recommendations with search functionality
- **Recipe Chat** - AI-powered chat assistant for recipe suggestions and cooking help
- **Favorites** - Save and manage your favorite recipes
- **Profile** - View and edit your preferences, manage account settings

### Recipe Details
- Complete ingredient lists with quantities
- Step-by-step cooking instructions
- Nutritional information (calories, protein, carbs, fat, fiber)
- Prep time, cook time, and difficulty level
- Recipe tags and categories

## 🛠️ Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM (Model-View-ViewModel)
- **Navigation**: Jetpack Navigation Compose
- **Backend Services**:
  - Firebase Authentication
  - Cloud Firestore (Database)
- **Minimum SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 36

## 📂 Project Structure

```
app/src/main/java/week11/st991708434/finalproject/
├── MainActivity.kt          # Entry point & Navigation host
├── model/                   # Data classes
│   ├── User.kt
│   ├── UserPreferences.kt
│   ├── Recipe.kt
│   └── ChatMessage.kt
├── repo/                    # Repository layer (Firebase interactions)
│   ├── AuthRepository.kt
│   └── UserRepository.kt
├── viewmodel/               # ViewModels for state management
│   ├── AuthViewModel.kt
│   ├── MainViewModel.kt
│   └── OnboardingViewModel.kt
├── navigation/              # Navigation configuration
│   ├── NavRoutes.kt
│   └── NutriChatNavHost.kt
├── ui/
│   ├── components/          # Reusable UI components
│   │   ├── BottomNavBar.kt
│   │   ├── GreenHeader.kt
│   │   └── SelectableChip.kt
│   ├── screens/
│   │   ├── auth/            # Authentication screens
│   │   │   ├── LoginScreen.kt
│   │   │   └── SignUpScreen.kt
│   │   ├── onboarding/      # Onboarding wizard screens
│   │   │   ├── OnboardingScreen.kt
│   │   │   ├── DietaryPreferencesStep.kt
│   │   │   ├── AllergiesStep.kt
│   │   │   ├── MedicalConditionsStep.kt
│   │   │   ├── HealthGoalsStep.kt
│   │   │   └── MealPreferencesStep.kt
│   │   └── main/            # Main app screens
│   │       ├── MainScreen.kt
│   │       ├── HomeScreen.kt
│   │       ├── ChatScreen.kt
│   │       ├── FavoritesScreen.kt
│   │       └── ProfileScreen.kt
│   └── theme/               # Material Design theming
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── util/                    # Utility classes
```

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 11 or higher
- Android SDK with API level 26+
- A Firebase project

### Firebase Setup

1. Create a new project in [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your Firebase project:
   - Package name: `week11.st991708434.finalproject`
3. Download `google-services.json` and place it in the `app/` directory
4. Enable the following Firebase services:
   - **Authentication**: Enable Email/Password sign-in method
   - **Cloud Firestore**: Create a database in production or test mode

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/mayank-raj1/NutriChat_Android.git
   ```

2. Open the project in Android Studio

3. Add your `google-services.json` file to the `app/` directory

4. Sync Gradle files and build the project

5. Run the app on an emulator or physical device

## 🔒 Firestore Security Rules

For production, configure your Firestore security rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      
      match /favorites/{recipeId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
      
      match /chatHistory/{messageId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

## 🎨 Design System

NutriChat uses a custom Material 3 theme with a green color palette:

- **Primary**: NutriGreen (#4CAF50)
- **Primary Light**: #81C784
- **Primary Dark**: #388E3C
- **Background**: #FAFAFA
- **Surface**: #FFFFFF
- **Error**: #D32F2F

## 📖 Documentation

For more detailed documentation, see:
- [App Layout & UI/UX Specifications](App%20layout.md)
- [Data Model Architecture](DataModel.md)
- [Project Architecture Guide](Project_Architecture_Guide.md)

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is developed for educational purposes.

## 👤 Author

**Mayank Raj** - [@mayank-raj1](https://github.com/mayank-raj1)

---

Made with ❤️ using Kotlin and Jetpack Compose
