# NASA APOD Viewer

Android application for browsing NASA's Astronomy Picture of the Day by date, viewing APOD metadata, and saving favourites with personal notes in local storage.

This project was completed for a Mobile Graphical Interface Programming final project and earned **20/20 (A+)**.

![NASA APOD Viewer grade feedback](docs/grade-feedback.png)

## Screenshots

| Home | Date picker | Loaded APOD | Saved favourite |
| --- | --- | --- | --- |
| ![Home screen](docs/screenshots/home.png) | ![Date picker](docs/screenshots/date-picker.png) | ![Loaded APOD data](docs/screenshots/loaded-apod.png) | ![Saved favourite confirmation](docs/screenshots/saved-favourite.png) |

## Features

- Search NASA APOD entries by selected date.
- Fetch APOD data from the NASA web API using background network work.
- Display title, date, image URL, HD URL, and explanation.
- Save favourite APOD records locally with SQLite.
- Persist optional user notes with each saved favourite.
- Remember the last viewed APOD date with SharedPreferences.
- Open saved image or video links in the device browser.
- Delete saved favourites with confirmation dialogs.
- Navigate with a Toolbar and NavigationDrawer.
- Includes English and Canadian French string resources.

## Tech Stack

- Java
- Android SDK
- AndroidX AppCompat
- Material Components
- SQLite / SQLiteOpenHelper
- SharedPreferences
- Gradle Kotlin DSL

## API Key Setup

The app uses `DEMO_KEY` by default so the project can build without committing a private API key.

For higher NASA API rate limits, create a root-level `local.properties` file or update your existing one:

```properties
NASA_APOD_API_KEY=your_nasa_api_key_here
```

`local.properties` is ignored by Git.

## Run Locally

1. Open the project in Android Studio.
2. Sync Gradle.
3. Optional: add `NASA_APOD_API_KEY` to `local.properties`.
4. Run the app on an emulator or Android device.

Command-line build:

```powershell
.\gradlew.bat assembleDebug
```

## Project Evidence

- [Final project report](docs/NASA_APOD_Viewer_Final_Report.pdf)
- Final grade: 20/20, A+
- Instructor feedback included: "Very good job!" and confirmation that the app worked as expected.

## Portfolio Summary

This project demonstrates mobile UI development, REST API consumption, JSON parsing, local database persistence, app navigation, state persistence, and user feedback patterns in Android.
