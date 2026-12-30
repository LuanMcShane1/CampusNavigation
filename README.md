# Campus Navigation

[![Build and test](https://github.com/LuanMcShane1/CampusNavigation/actions/workflows/ci.yml/badge.svg)](https://github.com/LuanMcShane1/CampusNavigation/actions/workflows/ci.yml)

An Android app that helps students find somewhere to study on Ulster University's Magee campus. Filter spots by noise level, see how far away they are, read reviews and get directions.

Built with Kotlin, Jetpack Compose, Google Maps and Firebase.

## Features

- **Study spots:** filter by noise level, sort by name, rating or distance, and save favourites
- **Map:** every spot on a Google Map, with turn-by-turn directions
- **Reviews:** rate a spot out of five and leave a comment
- **Accounts:** sign up and log in with Firebase Authentication

## Run it

You need Android Studio, JDK 21, a Google Maps API key and a free Firebase project.

1. Clone the repo and open it in Android Studio.
2. **Maps:** copy `secrets.example.xml` to `app/src/main/res/values/secrets.xml` and paste in your key.
3. **Firebase:** add an Android app with the package name `com.example.campusnavigation`, then download `google-services.json` into the `app` folder.
4. In Firebase, turn on **Email/Password** sign-in and create a **Realtime Database**.
5. Paste `database.rules.json` into the database's **Rules** tab and publish it.
6. Press **Run**, then create an account in the app.

`secrets.xml` and `google-services.json` are ignored by Git, so your keys stay out of the repo. Restrict the Maps key to this app in Google Cloud too, because keys can be extracted from any Android app.

## How it's organised

| Folder | What it does |
| --- | --- |
| `data` | Study spots, Firebase calls, location, and the filtering and sorting rules |
| `ui/MainViewModel.kt` | Holds the app's state and handles errors |
| `ui/screens` | One file for each screen |
| `ui/navigation` | Moves between screens, and keeps logged-out users on the login page |

The filtering, sorting and rating rules in `data/SpotList.kt` contain no Android code, so `./gradlew test` checks them without a phone.

## Security

The app talks to the database directly, so the rules that protect it live in Firebase, in `database.rules.json`:

- You must be logged in to read reviews.
- You can only write your own review, profile and favourites, and only read your own profile.
- Ratings must be whole numbers from 1 to 5, and comments can't be longer than 500 characters.

Average ratings are worked out from the reviews rather than stored, so nobody can edit them.

## Limitations

- The study spots are part of the app, so adding one needs an update.
- Distances are straight lines, not walking routes.
