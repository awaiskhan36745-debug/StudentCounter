# Student Counter - Firebase Cloud Firestore

Android application for CS02310 Assignment 04. Built with Java, XML and Firebase Cloud Firestore.

## Features
- Save student name and section.
- Validate empty fields.
- Allocate sequential document IDs (`Student-01`, `Student-02`, ...).
- Persist the next number in `metadata/studentCounter`.
- Retrieve and display all records from `students`.

## Firebase setup
1. Create a Firebase project at https://console.firebase.google.com/.
2. Add an Android app with package name `com.example.studentcounter`.
3. Download `google-services.json` and place it in the `app/` directory.
4. In Firebase Console, create/enable Cloud Firestore.
5. For initial classroom testing only, you may use the development rules in `firestore.rules`.
6. Open this project in Android Studio and sync Gradle.

Do not commit `google-services.json`, `local.properties`, signing keys, or secrets.

## Firestore structure
- `students/Student-01`: `{ name: "Ali", section: "7W" }`
- `students/Student-02`: `{ name: "Sara", section: "7X" }`
- `metadata/studentCounter`: `{ nextNumber: 3 }`

The counter and student write are performed in one Firestore transaction. The counter advances only if the transaction succeeds.

## Run
Run the app on an emulator or Android device with internet access. Save at least three students, close and reopen the app, then save another student to verify that numbering continues.

## Screenshots
Add your own screenshots of the input screen, student list, and Firestore Console here before submission.
