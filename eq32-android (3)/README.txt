EQ32 for Android (Redmi Note 13C 5G) - build the two APKs on your Windows PC

One time setup:
 1. Install Node.js LTS (nodejs.org)
 2. Install Android Studio (developer.android.com/studio), open it once so it installs the Android SDK
 3. Android Studio ships Java 17 (the "jbr" folder) - the script uses it automatically

Build (PowerShell, in this folder):
  cd digital
  powershell -ExecutionPolicy Bypass -File build-apk.ps1
  cd ..\analog
  powershell -ExecutionPolicy Bypass -File build-apk.ps1

You get eq32-digital.apk and eq32-analog.apk next to the folders.
Copy them to the phone, open them, and allow "install unknown apps" when asked.
Both can stay installed together. The app asks for microphone permission the first time you press MIC.

Notes
 - Landscape only. Swipe the fader strip sideways to reach all 32 bands; press KNOBS to show the screen knobs.
 - Android cannot capture other apps' audio like the PC version, so sources are pink noise, sine, mic and files.
 - ANALOG / DIGITAL button inside the app switches the look at any time.

BUILD WITHOUT ANDROID STUDIO (cloud build, nothing to install)
 1. Make a free account at github.com, create a new empty repository (private is fine).
 2. Upload the CONTENTS of this folder (digital, analog and the .github folder) to the repository.
    If .github does not upload, create the file .github/workflows/build.yml in the GitHub web editor and paste the file in.
 3. Open the repository's Actions tab > "Build APKs" > Run workflow.
 4. After about 5 minutes, open the finished run and download eq32-digital-apk and eq32-analog-apk from "Artifacts".
    Unzip each to get app-debug.apk and copy it to the phone.

SYSTEM EQ (phone audio from any app)
The SYSTEM EQ button applies your 32 faders to the phone's audio output through an Android system effect.
It runs as a background service (a notification shows while it is on). Press it once, then open your music/video app.
Button label: "SYS EQ ON (n)" = effect attached; "SYS EQ WAITING (...)" = no effect attached yet.
Allow notifications and set battery to "No restrictions" for EQ32 so Xiaomi does not stop the service.
