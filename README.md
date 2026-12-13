# CD Collection

Personal CD collection app for Android. All data stays on the phone.

## Features (v0.1)
- CDs: title, artist, label and catalogue number, year, barcode, genre, format, tracks, price, notes, cover.
- Scan the barcode → details from MusicBrainz, cover from the Cover Art Archive.
- Quick add: scan a stack of CDs one after the other; each CD found is saved at once.
- No barcode, or offline? Take a photo of the cover: the app guesses title and artist (on-device OCR).
- Rack map: racks with rows × places; tap a place to put, move or take off a CD.
- Duplicate check: scanning a CD you already have opens it.
- Backup / restore: one .zip (data + covers). Save it to kDrive, Drive or the NAS.

Internet is only used to look up a scanned barcode.

## Build
GitHub Actions builds the APK on every push to `main`
and publishes it as a Release: https://github.com/jagica/cd-collection/releases/latest
Download the .apk on the phone, open it, and allow
"install unknown apps" for your browser or file manager.

Local build (Android Studio, or Gradle 8.11 + Android SDK 35):
`gradle :app:assembleRelease`

## Tech
Kotlin, Jetpack Compose, Room (SQLite), CameraX, ML Kit (barcode + text recognition).

## Author
Jacques Gilbert ([jagica](https://github.com/jagica))
