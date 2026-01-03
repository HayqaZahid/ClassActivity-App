Study Notes & Quiz Tracker App

An Android application for creating study notes, tracking quiz progress, and maintaining user state across OS events.

Features
-  Create and save study notes
-  View all saved notes
-  Delete notes
-  Create quiz questions
-  Take quizzes and track scores
-  Persistent storage using SharedPreferences
-  State preservation across rotation, background/foreground transitions

Technologies Used
- Language: Java
- UI: XML Layouts
- Storage: SharedPreferences (JSON format)
- Framework: Android SDK
- Min SDK: 24 (Android 7.0)
- Target SDK: 36

 Project Structure
```
app/
├── src/main/java/com/example/classactivity/
│   ├── MainActivity.java      # Main screen - Notes management
│   └── QuizActivity.java      # Quiz creation and taking
├── res/layout/
│   ├── activity_main.xml      # Main activity layout
│   └── activity_quiz.xml      # Quiz activity layout
└── AndroidManifest.xml
```

Installation
1. Clone this repository
2. Open in Android Studio
3. Sync Gradle files
4. Run on emulator or physical device

 State Persistence
The app uses SharedPreferences to store data in JSON format, ensuring:
- Data survives app rotation
- Data persists across background/foreground transitions
- Data remains after app restart
- Handles low-memory situations

Implementation Details
- Notes Storage: JSON array stored in SharedPreferences
- Quiz Storage: Separate JSON arrays for questions and results
- Configuration Changes: Handled via manifest configuration

 Author
Developed as a class activity project for Android development course.