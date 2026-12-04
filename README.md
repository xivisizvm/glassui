# GlassUI for Android

GlassUI for Android is an experimental launcher and live wallpaper project inspired by the GlassUI web design. It lets you try a glass-style home screen and wallpaper on an Android device.

## What it does

- Provides a launcher you can select as your phone’s Home app.
- Shows installed apps so you can open them from the launcher.
- Includes options for adjusting the launcher’s glass appearance.
- Provides a live wallpaper with a matching color tint.

## Important Android limits

This app does **not** replace or restyle Android’s secure lock screen, notification shade, or system controls. Android and phone manufacturers control those parts of the interface.

You can choose where a live wallpaper appears only if your phone’s wallpaper picker offers that choice. Lock-screen wallpaper support varies by device.

## Try the APK

1. Open the project’s **Releases** page on GitHub.
2. Download the APK attached to the release.
3. Open the downloaded APK on your Android phone and follow the installation prompts. Your phone may ask you to allow installs from the app you used to open the file.
4. Open GlassUI and follow its setup prompts.
5. To try the launcher, select GlassUI when Android asks which Home app to use.
6. To try the wallpaper, open the wallpaper option in GlassUI and follow Android’s wallpaper picker.

To switch back to your usual launcher, change the default Home app in Android Settings. The setting’s name and location vary by phone.

## Build it with Android Studio

1. Download or clone this repository.
2. In Android Studio, choose **Open** and select the `GlassUI-Android` folder—the one containing `settings.gradle`.
3. Let Gradle sync finish.
4. Choose **Build → Generate App Bundles or APKs → Generate APKs**.
5. When the build finishes, use **locate** in the notification to find the APK.

The debug APK is usually saved at:

`app/build/outputs/apk/debug/app-debug.apk`

The first build may need an internet connection to download Android build components.

## Project structure

- `app/` — Android app source code and resources
- `gradle/` — Gradle wrapper files
- `build.gradle` and `settings.gradle` — project build settings

## Status

This is an early project. Appearance and behavior may vary across Android versions, launchers, and phone manufacturers. The APK attached to a release should be treated as a test build unless the release specifically says it is a signed production build.
