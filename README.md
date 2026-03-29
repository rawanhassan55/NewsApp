# News App

A Kotlin-based Android news application with Firebase authentication, category browsing, search, article details, and local bookmarks.

---

## Overview

**News App** lets users create/login accounts, browse top headlines by category, search for articles, view article details, and save favorites locally for offline access through bookmarks.  
The app uses Firebase Authentication for auth flows and Room for local bookmark persistence.

---

##  Features

-  **Authentication**
  - Email/password sign up and login
  - Email verification flow
  - Forgot password / set new password flow
  - Logout and account deactivation

-  **News Browsing**
  - Home feed with top headlines
  - Category tabs: All, Business, Entertainment, General, Health, Science, Sports, Technology
  - Top slider section for highlighted/latest items

-  **Search**
  - Keyword-based article search
  - Debounced search input
  - Loading and error states in UI

-  **Bookmarks**
  - Save/remove bookmarks
  - Bookmarks stored locally with Room
  - Live bookmark list updates via Flow

-  **Article Details**
  - View title, description, image, publish date
  - Share article URL
  - Toggle bookmark state from detail screen

-  **Profile & Settings**
  - Edit name and phone
  - Persist profile image URI
  - Display saved email/username

---

## Tech Stack

- **Language:** Kotlin  
- **Platform:** Android SDK (minSdk 26, compileSdk 35, targetSdk 34)
- **UI:** XML layouts, ViewBinding, Material Components, RecyclerView, ViewPager2
- **Architecture Components:** ViewModel, LiveData, Navigation Component (Safe Args)
- **Async:** Kotlin Coroutines
- **Networking:** Retrofit + Gson Converter, OkHttp logging interceptor
- **Image Loading:** Glide
- **Local Storage:** Room (DAO, Entity, Database) + SharedPreferences
- **Backend Services:** Firebase Authentication (Google Services plugin)
- **UI Effects:** Facebook Shimmer, CircleIndicator



---

##  Architecture

The project follows a clear **MVVM-style layered structure**:

- **UI Layer** (`ui/*`): Fragments + adapters + UI helpers
- **ViewModel Layer** (`viewmodel/*`): `NewsViewModel`, `AuthViewModel`, UI state classes
- **Data Layer** (`data/*`): repositories, Retrofit service, Room local DB, models
- **Utility Layer** (`utils/*`): constants, extensions, shared prefs helpers

Patterns clearly present in code:
- `Fragment -> ViewModel -> Repository -> (Retrofit / Room / Firebase)`
- State exposed using `LiveData` and sealed classes (`NewsState`, `AuthState`)

---

##  Project Structure

```text
app/src/main/java/com/example/news_app
├─ data
│  ├─ local        # Room: BookmarkDao, BookmarkEntity, BookmarkDatabase
│  ├─ model        # API/domain models: Article, NewsResponse
│  ├─ network      # RetrofitInstance, NewsApiService
│  └─ repository   # AuthRepository, NewsRepository
├─ ui
│  ├─ auth         # Login, SignUp, VerifyEmail, Forgot/Reset password, Splash
│  ├─ home         # Home screen + adapters (news list, slider)
│  ├─ search       # Search screen
│  ├─ bookmark     # Bookmarks screen
│  ├─ news_details # Article details screen
│  ├─ settings     # Settings + Edit Profile
│  └─ helpers      # Shared UI setup helpers
├─ utils
│  ├─ extensions   # Context/View extension functions
│  ├─ Constants.kt
│  └─ SharedPreferencesHelper.kt
└─ viewmodel
   ├─ auth         # AuthViewModel, AuthState
   └─ news         # NewsViewModel, NewsState, factory
```

---

##  App Flow

1. **Launch** -> `SplashFragment`
2. **Auth entry** -> `LoginFragment`
   - Navigate to Sign Up / Forgot Password / Verify Email / Set New Password
3. **Authenticated state** -> `HomeFragment` with bottom navigation
4. Bottom navigation destinations:
   - `HomeFragment`
   - `BookmarkFragment`
   - `SearchFragment`
   - `SettingsFragment`
5. Article item click from Home/Search/Bookmarks -> `NewDetailsFragment`
6. Settings allows profile editing, logout, and account deactivation
7. Firebase deep links handled in `MainActivity` route to verify/reset fragments

---

##  Future Improvements

- Add dependency injection for cleaner object creation across fragments
- Improve list updates with `DiffUtil`/`ListAdapter`
- Add unit and UI tests for view models, repositories, and navigation
- Unify error handling patterns across repositories and UI
- Move user-facing hardcoded strings fully to resources for localization
- Harden release configuration (minification + release testing pipeline)

---

##  Author

**Rawan Hassan Fathy**  
Android Developer

[LinkedIn](https://www.linkedin.com/in/rawannhassan)

