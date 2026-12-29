<img src="docs/icon.png" alt="Alarmstrong icon" width="96">

# Alarmstrong

**English** | [Deutsch](README.de.md)

Android and Wear OS app for the alarm system [Alarmo](https://github.com/nielsfaber/alarmo) in [Home Assistant](https://www.home-assistant.io). You can use it to arm and disarm the system, and it warns you of an alarm on your phone and your watch.

Alarmstrong (pronounced "Al Armstrong") connects directly to your own Home Assistant. You do not need an account, and no other server is involved. The app contains no advertising or analytics.

## Table of Contents

- [Features](#features)
- [Screenshots](#screenshots)
- [Requirements](#requirements)
- [Installation](#installation)
- [Setup](#setup)
- [Detailed history of sensors](#detailed-history-of-sensors)
- [Warnings on the phone](#warnings-on-the-phone)
- [Watch app](#watch-app)
- [Sharing the configuration](#sharing-the-configuration)
- [Languages](#languages)
- [Privacy](#privacy)
- [Building from source](#building-from-source)
- [Test tool: Sensor-Web](#test-tool-sensor-web)
- [Test tool: Mockup-Server](#test-tool-mockup-server)
- [Support](#support)
- [License](#license)

## Features

- Overview of all Alarmo panels, with names, icons and an order that you can choose yourself
- All modes set up in Alarmo can be switched with one tap, with a code if Alarmo asks for it
- Notice about open sensors, with the option to arm anyway
- Sensors and the events of the last 7 days for each panel. The detailed history of individual sensors can be turned on with a label in Home Assistant, see [below](#detailed-history-of-sensors)
- Separate sounds for the entry delay and the alarm that can also play in silent mode
- Warnings and alarms shown over the lock screen
- Widget for the home screen and, where the device offers it, the lock screen (not on Samsung phones)
- Watch app for Wear OS with vibration on the wrist
- Encrypted configuration file to set up more devices
- Light and dark theme
- Help with screenshots in the app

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

1. In Home Assistant, open your profile and then the **Security** tab. Create a token under **Long-lived access tokens** and copy it right away, because it is shown only once. The user does not need administrator rights for this.
2. Open the settings in Alarmstrong and enter the address of your Home Assistant and the token.
3. Tap **Test connection**, then choose your panels under **Display**.
4. Tap **Save**.

To use the app away from home, your Home Assistant has to be reachable from outside, for example through a VPN or Home Assistant Cloud. With an `http://` address the connection is not encrypted, so use it only in your own network.

Whether a code is needed for arming, disarming or switching the mode is set in Alarmo.

## Detailed history of sensors

On the page of a panel, **Recent events** shows when it was armed or disarmed and when an alarm went off, together with the sensor that triggered it. You can also turn on the detailed history of individual sensors, for example to see when a door was opened and closed. This is off by default and is controlled in Home Assistant:

1. Open **Settings > Areas, labels & zones** in Home Assistant and create a label with exactly the name `Alarmstrong History`.
2. Open the sensor and add the label in its settings. It has to be on the entity itself, because a label on the device does not count.

The app takes over the change right away, and it applies to every phone that uses this Home Assistant. Sensors that were set up in YAML need a `unique_id`, because otherwise Home Assistant cannot give them a label.

## Warnings on the phone

Alarmstrong keeps the connection to Home Assistant open in the background, so that warnings arrive while the app is closed. Android shows a quiet, permanent notification for this. For reliable warnings:

- allow notifications,
- turn off battery optimization for Alarmstrong (the app offers this under **Behavior**),
- make sure that the phone can reach Home Assistant.

> **Important:** Please do not rely on the phone alone. If it has no network, the battery is empty or it is switched off, you will not receive a warning. Alarmstrong does not replace a siren or a certified alarm system.

## Watch app

You do not have to set up anything on the watch, because it takes over the connection and the panels from the phone. Normally it controls Home Assistant directly. If it cannot reach it, it uses the connection of the phone. Warnings of an entry delay or an alarm always come from the phone.

## Sharing the configuration

**Share** exports the address, the token and the panels to a file that is encrypted with a password of your choice. Import it on another device to set it up the same way. Your alarm codes are not included in the file.

## Languages

Arabic, Brazilian Portuguese, Danish, Dutch, English, Finnish, French, German, Greek, Icelandic, Italian, Japanese, Korean, Norwegian, Polish, Portuguese, Russian, Spanish, Swedish, Turkish and Ukrainian. The app uses the language of the phone. From Android 13 you can also choose the language in the system settings for the app.

Corrections by native speakers are welcome as an [issue](https://github.com/robNice/AlarmStrong/issues).

## Privacy

The app communicates only with the Home Assistant server you enter and, if there is one, with your paired watch. Your token is stored encrypted. The app does not store alarm codes. The full [privacy policy](PRIVACY.md) is also in the app.

## Building from source

JDK 17 and the Android SDK are needed.

```
./gradlew :app:assembleGithubDebug
./gradlew :wear:assembleDebug
```

For development without an alarm system, `store/tools/mock_alarmo.py` imitates a Home Assistant with Alarmo.

## Test tool: Sensor-Web

Sensor-Web is a small web page to switch test sensors in Home Assistant. It is meant for developers and testers who want to see how Alarmo and Alarmstrong react, for example, to an open door or a smoke detector without having to trigger real sensors. The page gets the sensors from Alarmo and groups them by panel. You do not need this tool to use the app, and you should only run it against a test system.

<p align="center"><img src="tools/sensor-web/screenshot.webp" alt="Sensor-Web with the test sensors of three panels" width="320"></p>

Setup, configuration, starting and stopping: [tools/sensor-web/README.md](tools/sensor-web/README.md).

## Test tool: Mockup-Server

Mockup-Server imitates a Home Assistant with Alarmo, so that you can try out the app without having an alarm system. It is meant for developers and for groups of testers, because every tester gets an alarm system of their own. The sensors are switched on a web page that the server brings along, or with Sensor-Web. You do not need this tool to use the app.

Setup, configuration, starting and stopping: [tools/mockup-server/README.md](tools/mockup-server/README.md).

## Support

Alarmstrong is a passion project. If you like it, you can support it with a coffee on [Ko-fi](https://ko-fi.com/robnice).

## License

[MIT](LICENSE)

Alarmstrong is an independent project. It is not affiliated with Home Assistant or Alarmo.
