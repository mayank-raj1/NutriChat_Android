# **NutriChat: UI/UX Design Specifications & Jetpack Compose Architecture**

This document outlines the User Interface (UI) and User Experience (UX) flows for the NutriChat Android application. It serves as a blueprint for implementation using **Jetpack Compose**.

## **1\. Global Architecture & Design System**

### **Navigation Structure**

The app uses a NavHost with a bottom navigation bar for the main application logic, and a separate navigation graph for authentication and onboarding.

* **Pattern:** Single Activity (MainActivity) with Navigation Component (Compose Navigation).  
* **Root Graph:**  
  * AuthGraph (Login, Sign Up)  
  * OnboardingGraph (Preference Wizard Steps 1-5)  
  * MainGraph (Home, Chat, Favorites, Profile)

### **Common Components**

* **Primary Color:** Green (\#4CAF50 approx based on screenshots) used for Buttons, Headers, and Active States.  
* **Background:** White/Light Gray for content backgrounds.  
* **Typography:** Sans-serif (likely Roboto or generic system font).  
* **Bottom Navigation Bar:**  
  * Visible on: Home, Chat, Favorites, Profile.  
  * Components: BottomNavigation (Container), BottomNavigationItem (Icon \+ Label).  
  * Items:  
    1. **Home** (Icons.Default.Home)  
    2. **Chat** (Icons.Default.ChatBubble)  
    3. **Favorites** (Icons.Default.Favorite)  
    4. **Profile** (Icons.Default.Person)

## **2\. Authentication Flow**

### **A. Create Account Screen (SignUpScreen)**

* **Layout Container:** Column centered vertically and horizontally.  
* **Header:**  
  * Image: App Logo (Green circle with icon).  
  * Text (H4): "Create Account".  
  * Text (Subtitle): "Join NutriChat today".  
* **Form Fields:**  
  * OutlinedTextField: Email (Hint: "your@email.com").  
  * OutlinedTextField: Password (InputType: Password).  
  * OutlinedTextField: Confirm Password.  
* **Actions:3**  
  * Button (Fill Width, Green): "Create Account".  
  * TextButton / ClickableText: "Already have an account? **Login**".

### **B. Login Screen (LoginScreen)**

* **Layout Container:** Column centered.  
* **Header:** Same as Sign Up.  
* **Form Fields:**  
  * OutlinedTextField: Email.  
  * OutlinedTextField: Password.  
  * TextButton (Align End): "Forgot Password?".  
* **Actions:**  
  * Button (Fill Width, Green): "Login".  
  * TextButton: "Don't have an account? **Sign up**".

## **3\. Onboarding Flow (Preference Wizard)**

This flow utilizes a HorizontalPager or a sequence of Composables sharing a ViewModel to collect user data before entering the main app.

### **Common Layout for Wizard Screens**

* **Top Bar:** LinearProgressIndicator (Green) tracking progress (e.g., 20%, 40%...).  
* **Top Action:** "Step X of 5" Label (Start) and "Skip" TextButton (End).  
* **Content:** Scrollable Column or LazyVerticalGrid for selection chips.  
* **Bottom Bar:** Navigation Buttons (Row).

### **Step 1: Dietary Preferences**

* **Title:** "Dietary Preferences".  
* **Instruction:** "Select all that apply".  
* **Component:** FlowRow or LazyVerticalGrid containing FilterChip or custom Toggleable Buttons.  
  * *Options:* Vegetarian, Vegan, Pescatarian, Keto, Paleo, Mediterranean, Low Carb, Gluten Free.  
* **Navigation:** Button ("Next").

### **Step 2: Allergies & Intolerances**

* **Title:** "Allergies & Intolerances".  
* **Component:** FlowRow / LazyVerticalGrid of FilterChips.  
  * *Options:* Nuts, Dairy, Eggs, Soy, Shellfish, Gluten, Fish, Sesame.  
* **Navigation:** OutlinedButton ("Back"), Button ("Next").

### **Step 3: Medical Conditions**

* **Title:** "Medical Conditions".  
* **Component:** Column of Checkbox rows or Selection Cards.  
  * *Options:* Diabetes, Hypertension, Celiac Disease, GERD, Kidney Disease, Heart Disease, None.  
* **Navigation:** OutlinedButton ("Back"), Button ("Next").

### **Step 4: Health Goals**

* **Title:** "Health Goals".  
* **Instruction:** "Select your primary goal".  
* **Component:** Column containing RadioButton rows or Selectable Cards (Single Selection logic).  
  * *Options:* Weight Loss, Muscle Gain, Maintenance, Heart Health.  
* **Navigation:** OutlinedButton ("Back"), Button ("Next").

### **Step 5: Meal Preferences**

* **Title:** "Meal Preferences".  
* **Layout:** LazyColumn containing grouped sections.  
  1. **"Favorite Cuisines"**: FlowRow of Chips (Italian, Mexican, Asian, etc.).  
  2. **"Cooking Time"**: Row of Chips (Under 15 min, 15-30 min...).  
  3. **"Skill Level"**: Segmented Button or Row of Chips (Beginner, Intermediate, Advanced).  
  4. **"Serving Size"**: Row of Chips (1 person, 2 people...).  
* **Navigation:** OutlinedButton ("Back"), Button ("Complete"). \-\> *Triggers Firestore Save & Navigates to Home.*

## **4\. Main Application Screens**

Wrapped in a Scaffold containing the global BottomNavigation.

### **A. Home Screen (HomeScreen)**

* **Top Bar:**  
  * Custom Row with Green Background.  
  * Text: "NutriChat".  
  * Text: Greeting "Hi \[Name\], Here are recipes for you".  
  * IconButton: Refresh / Sync.  
  * **Search Component:** OutlinedTextField (White background, rounded corners) with Search Icon placeholder "Search recipes...".  
* **Content:** LazyColumn.  
  * **Items:** RecipeCard composable.  
    * Card (Elevation: 4.dp, RoundedCorner: 16.dp).  
    * Image (Top, Fill Width, Height: 200.dp).  
    * IconToggleButton (Top Right, Heart icon) for Favorites.  
    * Column (Padding: 16.dp):  
      * Text: Title (e.g., "Grilled Chicken Salad").  
      * Row (Tags): AssistChip (High-Protein, Low-Carb...).  
      * Row (Meta): Icons \+ Text (15 min, 350 kcal, Easy).

### **B. Chat Screen (ChatScreen)**

* **Top Bar:**  
  * Green Header Box.  
  * Text: "Recipe Chat".  
  * Text: "Ask me anything about recipes\!".  
* **Empty State:**  
  * Column (Centered).  
  * Text: "Try asking:".  
  * Column of OutlinedButton (Suggestions): "Suggest a low-carb dinner", "Show me a vegan dessert".  
  * Card (Message Bubble): "Hi\! I'm your personal recipe assistant...".  
* **Active Chat State:**  
  * LazyColumn (Reverse Layout).  
  * **User Message:** Surface (Green background, rounded corners, Align End).  
  * **AI Message:** Surface (White/Gray background, Align Start).  
  * **AI Attachment:** RecipeCard (Small version) embedded in chat stream.  
* **Input Area (Bottom):**  
  * Row (Bottom of screen).  
  * TextField (Rounded, "Ask for a recipe...").  
  * IconButton: Microphone.  
  * IconButton (Green Circle): Send.

### **C. Favorites Screen (FavoritesScreen)**

* **Top Bar:**  
  * Green Header Box.  
  * Text: "Favorites".  
  * Text: "Your saved recipes".  
* **Content:**  
  * **Empty State:** Column centered. Large Heart Icon (Gray), Text "No saved recipes yet".  
  * **Populated State:** LazyColumn displaying list of RecipeCard items (reused from Home).

### **D. Profile Screen (ProfileScreen)**

* **Top Bar:**  
  * Green Header Box (Large).  
  * Row: User Avatar (Circle), Display Name, Email.  
* **Content:** Column (Scrollable).  
  * **Action Card:** "Edit Preferences" (Leading Icon: Settings, Trailing Icon: Arrow).  
  * **Section:** "Your Preferences" (Summary of chips).  
  * **Section:** "Settings".  
    * ListItem: Notifications.  
    * ListItem: Privacy.  
    * ListItem: About.  
  * **Footer:** OutlinedButton (Red Text/Border): "Sign Out".  
  * Text (Caption): "Version 1.0.0".

## **5\. Recipe Detail Screen (RecipeDetailScreen)**

* **Navigation:** Pushed onto the stack (hides BottomNav).  
* **Top Bar:**  
  * SmallTopAppBar or Custom Row.  
  * IconButton: Back Arrow.  
  * Row (End): Share Icon, Favorite Heart Icon.  
* **Header Image:** Image (Height: 250.dp, ContentScale.Crop).  
* **Title Section:**  
  * Text: Recipe Title (H5).  
  * Row: Tags (Green Text/Chips).  
  * **Info Grid:** Row with 4 items:  
    1. Clock Icon \+ Prep Time.  
    2. Chef Icon \+ Difficulty.  
    3. Fire Icon \+ Calories.  
    4. People Icon \+ Servings.  
* **Tabs:** TabRow (Ingredients, Instructions, Nutrition).  
* **Tab Content (HorizontalPager or State Switching):**  
  * **Ingredients:** LazyColumn of Row (Checkbox \+ Text).  
  * **Instructions:** LazyColumn of Row (Circle Number \+ Text).  
  * **Nutrition:** Column of Row (Label: "Protein" \+ Value: "30g" aligned end).