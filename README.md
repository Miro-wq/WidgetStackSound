# Widget Stack Sound

**A small Android accessibility utility that adds a custom sound effect when navigating between widgets in Samsung One UI Widget Stack.**

## Overview

Widget Stack Sound adds subtle audio feedback to Samsung's Widget Stack navigation.

Samsung One UI already provides haptic feedback when switching between stacked widgets. This application complements that feedback by playing a short, customizable sound whenever a widget stack navigation event is detected.

The application uses Android's Accessibility Service API to identify navigation events specifically associated with Samsung's Widget Stack.

No root access, bootloader unlocking, or system modifications are required.

## Features

- Detects widget navigation in both directions.
- Identifies Samsung Widget Stack events through the accessibility node hierarchy.
- Plays one short sound per detected navigation event.
- Uses Android `SoundPool` for low-latency audio playback.
- Preserves Samsung's original haptic feedback.
- Supports custom audio files.
- Can be enabled or disabled directly through Android Accessibility settings.

## Use Case

Samsung One UI provides haptic feedback when navigating between widgets in a Widget Stack, but it does not offer a built-in option to assign a custom sound to this interaction.

Widget Stack Sound was created to fill that gap.

It is intended for users who enjoy subtle audio feedback alongside haptic feedback when switching between stacked widgets.

## Customizing the Sound

The project includes an original sample sound.

You can replace it with your preferred audio file.

1. Choose an audio file you own or are properly licensed to use.
2. Convert it to WAV format if necessary.
3. Rename the file to `widget_stack_soft_click.wav`.
4. Replace the existing file in:

   `app/src/main/res/raw/`

5. Build and reinstall the application.

**Important:** Keep the filename unchanged. The application references this resource directly, so no Kotlin code changes are necessary when replacing the sound.

The playback volume can also be adjusted in `WidgetStackAccessibilityService.kt` by changing the left and right volume values passed to `SoundPool.play()`.

## Technical Details

- **Language:** Kotlin
- **Platform:** Android
- **API:** Android Accessibility Service
- **Audio playback:** Android SoundPool
- **Target device:** Samsung Galaxy Z Fold5
- **Tested environment:** Samsung One UI 9 / Android 17

The application identifies the `stacked_widget_container` accessibility node within the Samsung One UI Home hierarchy to distinguish Widget Stack navigation from regular Home screen navigation.

## Permissions

The application requires the user to manually enable its Accessibility Service through Android Settings.

Accessibility access is used to detect the relevant Widget Stack navigation events.

The application does not require root access or Shizuku.

## Compatibility

The project was developed and tested on a Samsung Galaxy Z Fold5 running One UI 9 / Android 17.

Other Samsung devices and One UI versions may expose a different accessibility hierarchy, so compatibility with other configurations is not guaranteed.

## Disclaimer

This is an independent, community-oriented project and is not affiliated with or endorsed by Samsung.

Samsung and One UI are trademarks of Samsung Electronics.

The included sample sound is provided as part of this project. If you replace it, make sure you have the necessary rights to use your chosen audio file.

## License

See the repository's LICENSE file for the applicable project license.
