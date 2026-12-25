# Course planner for Android

An Android app that helps students plan which courses to take. It was a team project for CSCB07 (Software Design) at the University of Toronto Scarborough in fall 2022.

- Students keep a list of the courses they have completed. They enter up to six courses they want to take, and the app checks the prerequisites and sorts the courses into fall, winter and summer.
- Admins add, edit and delete courses, with their prerequisites and the sessions they are offered in.

![Login, completed courses, wanted courses and the finished plan](docs/screenshots/student.png)

A student logs in, sees the courses they have completed, enters the ones they want, and gets a plan by term.

<p><img src="docs/screenshots/admin.png" alt="Admin course list with edit and delete buttons" width="260"></p>

An admin manages the course list. The people and courses in these pictures are sample data in a local test database.

It is written in Java and stores its data in a Firebase Realtime Database.

## Try it

Open the folder in Android Studio and add your own `app/google-services.json` from a Firebase project with a Realtime Database. The build files are from 2022 and have not been updated since.

Run the unit tests with `./gradlew testDebugUnitTest`.

## Limits

This is a student project and should not be used with real accounts. Passwords are stored as plain text in the database, and any ID that starts with "a" becomes an admin. Firebase Authentication would be the way to fix both.

## Team

Casper, Clare Zhu, Mohammad Al-Qasem, Arina Azmi, rkwan05 and trollboss2572 (names from the commit history).
