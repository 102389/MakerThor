# MakerThor for Eden Duo 1.4.2

[Run the Android build](https://github.com/102389/MakerThor/actions/workflows/build.yml) on main. Download MakerThor-Dev from a successful run and extract the APK. This development build uses the upstream debug key and is for personal testing.

## Source and local builds

The editable Android code and gesture tests are in maker/. The two archive parts contain the original MakerThor baseline. Use prepare.sh to verify that baseline and install the current code before building. Unzipping the parts alone gives the older version.

Use Linux with Python 3, curl, GNU tar, zstd, unzip, glslangValidator (glslang-tools on Ubuntu), JDK 17, Android SDK 36, build tools 35.0.0, NDK 30.0.16248370 and CMake 3.31.6. Set ANDROID_HOME. From the repository root run

    bash prepare.sh
    bash work/test.sh
    bash work/build.sh

Preparation downloads the pinned ARM64 SDL package, verifies its SHA-512 digest and stages the Java bindings before Gradle runs. A push to main changing prepare.sh or the build workflow can request a build with [build apk] in the commit message. Manual runs still work.

The build prints the APK path. To keep a previous build, pass a new folder name to prepare.sh and use it in place of work. The root MakerThor.patch is an alternative for a clean [Eden Duo v1.4.2](https://github.com/igawa6/eden-duo/tree/v1.4.2) checkout. Apply once with git apply. The prepared tree already includes those changes.

See work/source/LICENSE.txt and individual file notices. The MakerThor changes are GPL-3.0-or-later. No game data is included.

## Thor setup

1. Keep your working release installed. The development variant uses dev.igawa6.edenduo.dev and has separate app data. Configure your game in the development app. No save migration is performed.
2. Install the included 0.2.0 full mirror ZIP through Add-ons > Install > Dual screen mods. Enable just this companion. Other crops would zoom twice. The display changes require the modified emulator.
3. Use Physical mode, Swap Screens on, Docked Mode off and the normal 16 by 9 game aspect. Launch Super Mario Maker 2. The code checks title 01009B90006DC000 and that the game is on a secondary display with the companion on the default display.
4. In Course Maker, tap the top screen once. Its preview zooms to the toolbar-free region estimated from the supplied photo. The bottom remains the original editable game. Some edge content is cropped and popups may remain visible.
5. Tap the bottom Play icon. In editor mode this touch also requests a snapshot and shows the timer panel over the bottom game. The top mirror returns to full size. The bottom panel blocks game touches. If using Minus instead, tap the top while editing immediately before pressing Minus. Tapping the top changes only the display mode.
6. Use the game's normal controls to stop testing. Tap the top to restore the editor layout. Hold the top for at least 650 ms and release to reset to full mirror from either mode. If a display disappears the panel should clear. If necessary close the development app and use the original release.

## Limits and tests

The Play trigger uses a touch rectangle, not game-state detection. Tapping the same area in another menu can trigger it. This prototype covers the bottom view while the original game continues to render there. It does not move the game between displays. The timer measures elapsed real time. The snapshot is one local crop kept in memory. It may be blank if PixelCopy fails. There is no live minimap, automatic return, or independent game camera.

Ordinary drawing gestures skip Play hit testing after the initial touch. A second finger or movement beyond Android touch slop cancels the pending Play action. The snapshot uses a single cropped 416 by 234 pixel transfer. Failed captures leave the timer usable. The display crop follows window resizing. Hardware behavior still needs testing on the Thor.
