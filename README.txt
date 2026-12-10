VyasOS iOS 15 Edition v1.0 — Android launcher prototype

Device target: Vivo Y83 Pro (PD1803F), Android 8.1 / API 27.
This is an Android launcher with an iOS 15-inspired layout. It is NOT Apple's iOS
and does not replace Android firmware.

BUILD
1. Install Android Studio and its Android SDK.
2. Extract this ZIP.
3. In Android Studio choose Open, then select the extracted VyasOS_iOS15_Edition_v1_0 folder.
4. Allow Gradle sync to finish. Use JDK 17 when prompted.
5. Connect the Vivo phone by USB, enable Developer options and USB debugging,
   approve the computer, then press Run in Android Studio.
6. On the phone, choose VyasOS as the Home app if prompted.

NOTES
- This is source code, not an APK.
- It has not been compiled or tested on the physical Vivo Y83 Pro in this environment.
- Gradle may need internet access to download Android Gradle Plugin and SDK components.
- The home screen shows installed launchable apps, app search, Control Centre shortcuts,
  and a local light/dark appearance toggle.
- Settings shortcuts open Android settings; Android controls are not silently changed.
- Weather and calendar live data are not included.
- To return to the original launcher, open Android Settings > Apps > Default apps > Home app
  and select the Vivo/System launcher.
