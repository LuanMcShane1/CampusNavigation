# Campus Navigation – Study Spot Finder

An Android app that helps Ulster University students find the best place to study on campus. Browse study spots, filter by noise level, see them on a live Google Map, get turn-by-turn directions, save favourites and leave ratings and reviews.

Built with **Kotlin**, **Jetpack Compose**, **Google Maps** and **Firebase**.

---

## Features

- **Splash screen** with Ulster University branding
- **Login and sign-up** screens with error messages
- **Study spot list** (Home)
  - ⭐ **Recommended for You** – the top-rated *quiet* spots
  - Filter by noise level: All / Quiet / Moderate / Loud
  - Sort by rating
  - Mark favourites (☆/★) and show favourites only
- **Interactive campus map**
  - Google Map centred on the Magee campus with a marker for every study spot
  - Tap a marker to see the noise level and opening hours
  - **Navigate** opens Google Maps with turn-by-turn directions to the spot
- **Spot details**
  - Noise level, capacity, opening hours and average rating
  - Give a 1–5 star rating and write a review
  - See all reviews for the spot
- **Profile** screen with log out
- **Bottom navigation bar** – Home · Map · Profile

## Study spots included

| Spot | Noise | Capacity | Hours |
|---|---|---|---|
| Group Study Rooms | Moderate | 20 | 8am – 10pm |
| Quiet Library | Quiet | 30 | 6am – 10pm |
| Classroom | Quiet | 15 | 3pm – 8pm |
| Student Union | Loud | 40 | 9am – 6pm |
| Timberquay | Quiet | 10 | 9am – 5pm |

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM – `MainViewModel` with `StateFlow`, plus a repository layer |
| Navigation | Navigation Compose (splash → login → bottom-nav tabs → details) |
| Maps | Google Maps SDK + Maps Compose, Google Maps navigation intent |
| Backend | Firebase Authentication + Firebase Realtime Database |
| Async | Kotlin Coroutines |
| Min / target SDK | 26 / 35 |

## Project structure

```
app/src/main/java/com/example/campusnavigation/
├── MainActivity.kt                  # Entry point – sets up theme + navigation
├── data/
│   ├── FirebaseRepository.kt        # Auth, study spots, reviews, favourites (Firebase)
│   ├── StudySpot.kt                 # StudySpot + SpotReview models
│   └── UserProfile.kt
└── ui/
    ├── MainViewModel.kt             # App state (auth, spots, favourites, reviews, errors)
    ├── navigation/
    │   ├── Routes.kt                # Screen route names
    │   └── AppNavGraph.kt           # Navigation graph
    ├── screens/
    │   ├── SplashScreen.kt
    │   ├── LoginScreen.kt
    │   ├── SignUpScreen.kt
    │   ├── MainScaffold.kt          # Bottom navigation bar
    │   ├── HomeScreen.kt            # List, filters, recommendations
    │   ├── MapScreen.kt             # Google Map + markers + navigation
    │   ├── SpotDetailsScreen.kt     # Details, rating and reviews
    │   └── ProfileScreen.kt
    └── theme/                       # Colours, typography, theme
```

### Firebase database layout
```
study_spots/
  <spotId>/  name, noiseLevel, capacity, openingHours, latitude, longitude, ratingAvg, ratingCount
             reviews/<userId>/  comment, rating, createdAt
users/
  <uid>/     uid, email, name
             favorites/<spotId>: true
```

## Getting started

### Prerequisites
- Android Studio (latest version)
- JDK 21
- A **Google Maps API key**
- A **Firebase project** with Authentication (Email/Password) and Realtime Database enabled

### Setup
1. Clone the repo and open it in Android Studio.
2. **Google Maps key** – copy `secrets.example.xml` to `app/src/main/res/values/secrets.xml` and paste in your key.
3. **Firebase** – download `google-services.json` from your Firebase project settings and place it in the `app/` folder.
4. Let Gradle sync, then press **Run ▶**.

> 🔒 `secrets.xml` and `google-services.json` are listed in `.gitignore` and are **not** included in this repository, so API keys are never made public.

### Demo login
```
Email:    student@ulster.ac.uk
Password: password123
```

## Known limitations / future work
- **Demo login:** sign-in currently checks a hard-coded demo account in `MainViewModel`. Full Firebase Authentication code is already written in `FirebaseRepository` and just needs connecting. Until then, favourites and reviews (which need a signed-in Firebase user) are not saved.
- **"Sort by Distance"** currently keeps the default order – it could use the phone's location (the location permission and library are already included).
- The study spot list is defined in both `MainViewModel` and `MapScreen` – it could be loaded from a single source (Firebase).

## Author
Luan McShane – Computer Science, Ulster University
