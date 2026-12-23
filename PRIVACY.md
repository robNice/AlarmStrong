# Privacy policy

[العربية](docs/privacy/ar.md) | [Dansk](docs/privacy/da.md) | [Deutsch](docs/privacy/de.md) | [Ελληνικά](docs/privacy/el.md) | **English** | [Español](docs/privacy/es.md) | [Suomi](docs/privacy/fi.md) | [Français](docs/privacy/fr.md) | [Íslenska](docs/privacy/is.md) | [Italiano](docs/privacy/it.md) | [日本語](docs/privacy/ja.md) | [한국어](docs/privacy/ko.md) | [Norsk bokmål](docs/privacy/nb.md) | [Nederlands](docs/privacy/nl.md) | [Polski](docs/privacy/pl.md) | [Português](docs/privacy/pt.md) | [Português (Brasil)](docs/privacy/pt-BR.md) | [Русский](docs/privacy/ru.md) | [Svenska](docs/privacy/sv.md) | [Türkçe](docs/privacy/tr.md) | [Українська](docs/privacy/uk.md)

## 1. General

Alarmstrong controls an Alarmo alarm system in Home Assistant. The developer does not collect, store or process any personal data of the users.

## 2. Network communication

The app communicates only with the Home Assistant server that the user has set. It transfers what is needed to control and watch the alarm system: the access token, commands, an entered alarm code, and the states and history of the panels and their sensors.

With an https:// address this is encrypted. With an http:// address it is not; the app warns before such an address is used.

If watching in the background is switched on, the app keeps this connection open while it is closed.

## 3. Data on the device

- address of the Home Assistant server
- access token, encrypted with a key of the Android Keystore
- chosen panels with their names and icons, the last known state of the panels (for the widgets), and the settings of the app

Alarm codes are never stored. The history is only loaded for display and not stored.

An exported configuration contains the address, the token and the panels, encrypted with the password chosen by the user. The user decides where the file is stored and who gets it.

If a watch with Alarmstrong is paired, the phone sends the address, the token, the chosen panels and running warnings to this watch through Google Play services (Wear OS). While the watch cannot reach Home Assistant itself, states, commands and an entered alarm code also take this way through the phone. The watch stores the token encrypted and never stores alarm codes.

## 4. Permissions

- Network: connection to Home Assistant
- Notifications, full-screen display and vibration: warning of the entry delay and of an alarm
- Foreground service, start after switching on, exception from battery optimization: watching in the background

## 5. Third parties

The app contains no analytics and no advertising. The link to Ko-fi in the settings opens the web browser only after confirmation; the privacy policy of Ko-fi applies there.

## 6. Changes

This privacy policy may be updated when the app or legal requirements change.

## 7. Contact

Questions about privacy: alarmstrong@robnice.de
