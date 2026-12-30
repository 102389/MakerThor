# MakerThor for Eden Duo 1.4.2
 
For GitHub builds, open Actions, choose MakerThor Android development build and select Run workflow. Download MakerThor-Dev after a successful run. For local use, join the two parts first. On macOS or Linux run the following in the repository directory.

    cat source.zip.part00 source.zip.part01 > MakerThor-1.4.2-source.zip
    unzip MakerThor-1.4.2-source.zip -d kit
    cd kit

The workflow joins the parts automatically. The full mirror companion is also available separately in the repository.

This is modified source, not an installable APK. The full tree in source/ already contains MakerThor.patch. The original source is https://github.com/igawa6/eden-duo/tree/v1.4.2. See source/LICENSE.txt and the individual source notices. Changes to the Android activities and the two new Java files are under GPL-3.0-or-later. No game data is included.

## Build

Use a Linux machine with JDK 17, Android SDK 36, Android build tools 35.0.0, NDK 30.0.16248370 and CMake 3.31.6. Use the version in the Android Gradle file over the older README. Set ANDROID_HOME and run these from this folder with internet access.

    bash test.sh
    bash build.sh

The script prints the APK path under source/src/android/app/build/outputs/apk. If your checkout needs Git metadata, use a fresh git clone of the v1.4.2 tag as source/ and apply MakerThor.patch once there. The patch is only for a clean checkout.

Alternatively, the kit includes a manual GitHub Actions workflow. Keep the kit contents at the repository root, including .github and the source directory. Run MakerThor Android development build from Actions and download the artifact if the build succeeds. No workflow was run remotely. The local Android build stopped at plugin resolution. The workflow is untested. Use the development build for personal testing only. Its signing key is the project's public debug key.

## Thor setup

1. Keep your working release installed. The development variant uses dev.igawa6.edenduo.dev and has separate app data. Configure your game in the development app. No save migration is performed.
2. Install the included 0.2.0 full mirror ZIP through Add-ons > Install > Dual screen mods. Enable just this companion. Other crops would zoom twice. The display changes require the modified emulator.
3. Use Physical mode, Swap Screens on, Docked Mode off and the normal 16 by 9 game aspect. Launch Super Mario Maker 2. The code checks title 01009B90006DC000 and that the game is on a secondary display with the companion on the default display.
4. In Course Maker, tap the top screen once. Its preview zooms to the toolbar-free region estimated from the supplied photo. The bottom remains the original editable game. Some edge content is cropped and popups may remain visible.
5. Tap the bottom Play icon. In editor mode this touch also requests a snapshot and shows the timer panel over the bottom game. The top mirror returns to full size. The bottom panel blocks game touches. If using Minus instead, tap the top while editing immediately before pressing Minus. Tapping the top changes only the display mode.
6. Use the game's normal controls to stop testing. Tap the top to restore the editor layout. Hold the top for at least 650 ms and release to reset to full mirror from either mode. If a display disappears the panel should clear. If necessary close the development app and use the original release.

## Limits and tests

The Play trigger uses a touch rectangle, not game-state detection. Tapping the same area in another menu can trigger it. This prototype covers the bottom view while the original game continues to render there. It does not move the game between displays. The timer measures elapsed real time. The snapshot is one local crop kept in memory. It may be blank if PixelCopy fails. There is no live minimap, automatic return, or independent game camera.

The Java files compiled against Android API 35. The standalone unit test covers title and screen checks, tap coordinates and mode transitions. The patch applied cleanly to fresh 1.4.2 sources. Kotlin integration, APK build, touch alignment, GPU mirroring and device behavior remain unverified.
