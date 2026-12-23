<img src="docs/icon.png" alt="Alarmstrong icon" width="96">

# Alarmstrong

**English** | [Deutsch](README.de.md)

Android and Wear OS app for the alarm system [Alarmo](https://github.com/nielsfaber/alarmo) in [Home Assistant](https://www.home-assistant.io): see the state, arm, disarm, and be warned on your phone and on your wrist.

Alarmstrong (pronounced "Al Armstrong") talks directly to your own Home Assistant. No account, no server in between, no analytics, no advertising.

## Table of Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Requirements](#requirements)
- [Installation](#installation)
- [Setup](#setup)
- [Warnings on the phone](#warnings-on-the-phone)
- [Watch app](#watch-app)
- [Sharing the configuration](#sharing-the-configuration)
- [Languages](#languages)
- [Privacy](#privacy)
- [Building from source](#building-from-source)
- [Test tool: Sensor-Web](#test-tool-sensor-web)
- [Support](#support)
- [License](#license)

## Features

- All Alarmo panels in one overview: the master and the individual areas, with their own names, icons and order
- All modes set up in Alarmo, switched with one tap; a keypad appears when Alarmo asks for a code
- Open sensors are named, with the choice to arm anyway
- Sensors and the events of the last 7 days for each panel
- Warning during the entry delay and ringing when the alarm goes off, each with its own sound, also in silent mode and over the lock screen
- Widget for the home screen and, where the device offers it, the lock screen (not on Samsung phones)
- Watch app for Wear OS with vibration on the wrist
- Encrypted configuration file to set up more devices
- Light and dark theme, help with screenshots in the app

## Screenshots

| Overview | Panel | Code |
|:---:|:---:|:---:|
| <img src="app/src/main/assets/help/en/main.webp" alt="Overview with two panels" width="240"> | <img src="app/src/main/assets/help/en/detail.webp" alt="Panel with its sensors" width="240"> | <img src="app/src/main/assets/help/en/code.webp" alt="Keypad for the code" width="240"> |

| Alarm | Panel choice | Sounds and behavior |
|:---:|:---:|:---:|
| <img src="app/src/main/assets/help/en/alarm.webp" alt="Alarm in full screen" width="240"> | <img src="app/src/main/assets/help/en/settings_display.webp" alt="Choice of panels in the settings" width="240"> | <img src="app/src/main/assets/help/en/settings_behavior.webp" alt="Settings for warnings" width="240"> |

<p align="center"><img src="app/src/main/assets/help/en/watch.webp" alt="Alarmstrong on the watch" width="400"></p>

## Requirements

- Home Assistant with the [Alarmo](https://github.com/nielsfaber/alarmo) integration set up
- Phone with Android 10 or later
- Optional: watch with Wear OS 3 or later, paired with the phone

## Installation

Download the APK from [Releases](https://github.com/robNice/AlarmStrong/releases) and open it on the phone. Android asks once for permission to install apps from this source.

The watch app is a separate APK (`alarmstrong-wear-…`) and is installed with `adb`. Use phone and watch files from the same source: they only find each other if they are signed with the same key.

## Setup

1. In Home Assistant, open your profile and then the **Security** tab. Create a token under **Long-lived access tokens** and copy it right away; it is shown only once.
2. Open the settings in Alarmstrong and enter the address of your Home Assistant and the token.
3. Tap **Test connection**, then choose your panels under **Display**.
4. Tap **Save**.

To use the app away from home, your Home Assistant has to be reachable from outside, for example through a VPN or Home Assistant Cloud. With an `http://` address the connection is not encrypted; use it only in your own network.

Whether a code is needed for arming, disarming or switching the mode is set in Alarmo.

## Warnings on the phone

Alarmstrong keeps the connection to Home Assistant open in the background, so that warnings arrive while the app is closed. Android shows a quiet, permanent notification for this. For reliable warnings:

- allow notifications,
- turn off battery optimization for Alarmstrong (the app offers this under **Behavior**),
- make sure that the phone can reach Home Assistant.

> **Important:** Do not rely on the phone alone. Without a network, with an empty battery or while the phone is switched off, no warning arrives. Alarmstrong does not replace a siren or a certified alarm system.

## Watch app

There is nothing to set up on the watch: it takes over the connection and the panels from the phone. It controls Home Assistant directly and falls back to the phone if it cannot reach it. Warnings of an entry delay or an alarm come from the phone.

## Sharing the configuration

**Share** exports the address, the token and the panels to a file that is encrypted with a password of your choice. Import it on another device to set it up the same way. Alarm codes are never included.

## Languages

Arabic, Brazilian Portuguese, Danish, Dutch, English, Finnish, French, German, Greek, Icelandic, Italian, Japanese, Korean, Norwegian, Polish, Portuguese, Russian, Spanish, Swedish, Turkish and Ukrainian. The app follows the language of the phone; from Android 13 it can also be chosen in the system settings for the app.

Corrections by native speakers are welcome as an [issue](https://github.com/robNice/AlarmStrong/issues).

## Privacy

The app communicates only with the Home Assistant server you enter and, if there is one, with your paired watch. The token is stored encrypted, alarm codes are never stored. The full [privacy policy](PRIVACY.md) is also in the app.

## Building from source

JDK 17 and the Android SDK are needed.

```
./gradlew :app:assembleGithubDebug
./gradlew :wear:assembleDebug
```

For development without an alarm system, `store/tools/mock_alarmo.py` imitates a Home Assistant with Alarmo.

## Test tool: Sensor-Web

Sensor-Web is a small web page to switch test sensors in Home Assistant: open a door, report motion or set off a smoke detector with one click. It is for developers and testers who want to see how Alarmo and Alarmstrong react without triggering real sensors. It reads the sensors from Alarmo and shows them by panel. You do not need it to use the app, and it belongs on a test system.

<p align="center"><img src="tools/sensor-web/screenshot.webp" alt="Sensor-Web with the test sensors of three panels" width="320"></p>

Setup, configuration, starting and stopping: [tools/sensor-web/README.md](tools/sensor-web/README.md).

## Support

Alarmstrong is a passion project. If you like it, you can support it with a coffee on [Ko-fi](https://ko-fi.com/robnice).

## License

[MIT](LICENSE)

Alarmstrong is an independent project. It is not affiliated with Home Assistant or Alarmo.
