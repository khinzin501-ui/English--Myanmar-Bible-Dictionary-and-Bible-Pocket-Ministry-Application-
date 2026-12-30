# Myanmar Bible Library

An Android app that packages and opens the repository's PDF books with Android's
built-in PDF renderer. The reader renders every page in a vertically scrolling
list, and the home screen lets you search the PDF filenames.

## Build and install

```sh
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Add more PDFs

Place PDF files anywhere in the repository (including subdirectories), then
rebuild the app. The Gradle build discovers and packages all `*.pdf` files
automatically; the app lists and opens the added files without a code change.

GitHub Actions builds the debug APK, runs an emulator test that scrolls to and
renders the final page of a multi-page PDF, and uploads the APK as a workflow
artifact.
