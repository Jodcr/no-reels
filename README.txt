NO REELS - Android app that blocks Reels inside the Instagram app
=================================================================

OPTION A - Build it for free on GitHub (no software to install)
1. Create a free account at github.com and make a new repository (e.g. "noreels").
2. On a computer, unzip this folder, then on the repo page click
   "uploading an existing file" and drag in EVERYTHING inside the NoReels folder.
   (If the ".github" folder doesn't upload because it's hidden: go to the
   Actions tab > "set up a workflow yourself", paste the contents of
   .github/workflows/build.yml, and commit.)
3. Open the "Actions" tab. A "Build APK" run starts; wait about 3-5 minutes
   for the green tick.
4. Click the run > download "NoReels-apk" (a zip) > unzip it > app-debug.apk.

OPTION B - Android Studio
Open this folder in Android Studio > Build > Build APK(s).

INSTALL ON THE PHONE
1. Send app-debug.apk to your phone and tap it. Allow "install unknown apps" when asked.
2. Open "No Reels" > "Open accessibility settings" > turn on "No Reels".
   On Android 13+, if the toggle is greyed out: Settings > Apps > No Reels >
   three-dot menu > "Allow restricted settings", then try again.
3. Open Instagram and tap Reels: you'll get bounced straight back.

NOTES
- The app only watches Instagram (set in res/xml/accessibility_config.xml).
  It collects nothing and has no internet permission.
- On some phones (Xiaomi, Samsung, Oppo), battery optimisation can kill the
  service. Set No Reels to "Unrestricted" battery use if it stops working.
- If Instagram updates and Reels gets through again, the detection lives in
  ReelsBlockerService.java (isReelsScreen).
