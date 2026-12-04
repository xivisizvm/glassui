# GlassUI for Android

This is a native Android companion project for the GlassUI web preview. It is designed to bring the glass look onto a phone's **home screen** and provide a selectable live wallpaper.

## What this Android version does

- Can be selected as the device's default Home app.
- Shows real installed apps and opens them when tapped.
- Offers glass tint and opacity settings.
- Lets you adjust wallpaper blur behind the launcher on Android 12 and newer; older versions keep the translucent glass styling.
- Provides a soft gradient live wallpaper that follows the selected tint.
- Opens Android's wallpaper picker so the user can choose where the wallpaper is applied, when their phone supports those choices.
- Adjusts the app grid to different screen widths.

## Important device limits

This is not an Android system lock-screen replacement. A regular app cannot restyle the secure lock-screen controls or the system UI across other apps. Android and phone makers decide whether a selected live wallpaper can also appear on the lock screen. On some phones, the live wallpaper may only be available on the Home screen.

The phone's standard launcher can be restored at any time in Android Settings under **Apps → Default apps → Home app** (the wording can vary by phone).

## Build with Android Studio

1. Install Android Studio and let its setup install the Android SDK.
2. Open this `GlassUI-Android` project folder in Android Studio.
3. Let Gradle sync finish and allow Android Studio to download the required build components. The project uses Java 17, Android Gradle Plugin 8.13.2, Gradle 8.13, and Android SDK 36.
4. To make a test APK, choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Android Studio shows the APK location after the build finishes.

## Set it up on a phone

1. Install the APK on an Android test device.
2. Press the phone's Home button and choose **GlassUI** as the Home app. Choose **Always** if you want to keep it as the default; choose **Just once** to preview it.
3. In GlassUI, tap **Set live wallpaper** and confirm in Android's wallpaper preview.
4. Use the gear button to choose a glass tint or adjust glass opacity.

## Add to the existing repository

Copy this project into a new `android/` folder at the root of the existing `glassui` repository. Keep the existing website files in place; they remain the web preview. Build and test the Android project separately from GitHub Pages.

## Project structure

```text
app/src/main/AndroidManifest.xml
app/src/main/java/app/glassui/nativeapp/MainActivity.java
app/src/main/java/app/glassui/nativeapp/GlassWallpaperService.java
app/src/main/res/xml/glass_wallpaper.xml
```
