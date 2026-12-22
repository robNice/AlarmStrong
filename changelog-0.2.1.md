## What's new

First test release of Alarmstrong, an app to control the Alarmo alarm system of Home Assistant.

### Connection
- Connects to Home Assistant with its address and a long-lived access token; the token is stored encrypted on the device.
- Finds all Alarmo panels by itself and keeps their state live.
- Warns before using an unencrypted http:// address.

### Control
- Overview of the chosen panels and a detail page per panel; swipe between them or tap the page dots.
- Arm in every mode the panel supports (home, away, night, vacation, custom) and disarm.
- Keypad for the Alarmo code, only when Alarmo asks for one. Codes are never stored.
- When sensors are open, Alarmstrong lists them and offers to arm anyway.
- Countdown while arming.

### Detail pages
- Sensors of the panel with their state, type and the modes in which they are watched.
- Recent changes of the panel and its sensors, loaded in small steps so that busy sensors do not slow the app down.

### Warnings on the phone
- Entry delay: when someone comes in without disarming, the phone plays a sound, vibrates and shows a notification with a countdown until the alarm. The card and the detail page show the countdown too.
- Alarm: when the alarm goes off, the phone rings with its own sound.
- Both sounds can be chosen separately, can also play in silent mode and can be stopped on the phone without disarming.
- For now the warnings only come while Alarmstrong is running; watching in the background follows in a later version.

### Settings
- Tabs for connection, panels, display, behavior, sharing and help; swipe between them. The settings open again on the tab used last.
- Panels: choose them, sort them by drag and drop and give them your own names (with a way back to the original names).
- Light, dark or system theme with Material You colors.
- Export and import of the settings as a password-protected file, e.g. to set up a second phone.

### Languages
- English and German.
