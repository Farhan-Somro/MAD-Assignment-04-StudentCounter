# Student Counter

CS02310 Assignment 04 • Android Studio, Java, XML and Firebase Cloud Firestore

Save a name and section, then tap **View Students** to read the class list. Missing or whitespace-only fields are rejected. A successful save clears both inputs. A failed save keeps them for retry.

## Run locally

1. Open the folder containing settings.gradle in Android Studio with SDK 36 and its bundled JDK. Use the included Gradle wrapper.
2. At https://console.firebase.google.com/ create a dedicated project. Register an Android app with package **edu.uol.studentcounter**. Download google-services.json into **app/google-services.json**. Keep it out of Git.
3. Under Firestore Database create the default database. For a short classroom demo only, use temporary test mode with fictional data. It allows outside access. Close access after testing. Production needs authentication and restrictive rules.
4. Sync Gradle after adding the file. Run on a connected Android device (API 24+) with internet. Without the file the app builds for form inspection and explains why cloud operations are unavailable.

## How numbering works

StudentStore reads counters/students.next or starts at 1. It checks that the target ID is unused and commits both writes together. Firestore can retry if another client changes the counter. Failed transactions consume no number. The numeric number field keeps Student-100 after Student-99. Use a fresh database and keep the counter with the records.

## Demonstration and screenshots

Save Amina (W), Bilal (X) and Hina (W). Capture the input form and the students collection with Student-01 through Student-03 and their fields. Close and reopen the app, save Omar (W), then tap View Students and capture all four rows. Try saving a blank section and check that the counter stays at 5.

Running screenshots pending Firebase setup. Add the form and list images under screenshots/ and embed them here before submission.

## Live backend verification • 22 December 2026

A separate Firestore REST test client committed Student-01 through Student-03. After that client exited, a new process read next = 4 and saved Student-04. All four fictional records were retrieved. A blank section was rejected (403), leaving next = 5. This is backend evidence only. Android UI tests and screenshots remain pending because the local virtual device exited during boot.

The original demo database permits unauthenticated reads and constrained atomic creates until 24 December 2026, 00:00 UTC. Use fictional data only. After expiry, configure reviewed access rules before demonstrating. Never use these demo permissions with real student data.
