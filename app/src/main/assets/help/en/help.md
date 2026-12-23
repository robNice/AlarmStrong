# Help

Alarmstrong (pronounced “Al Armstrong”) controls your Alarmo alarm system in Home Assistant: see its state, arm it, disarm it and be warned of an entry delay or an alarm. The app talks directly to your Home Assistant, without any other server in between.

[toc] Contents

## Setup

You need a Home Assistant with the Alarmo integration set up. Everything else is done in the settings, which you open with the gear at the top right. Changes only apply once you tap “Save”.

### Connection to Home Assistant

![Connection tab](settings_connection.webp)

- Home Assistant URL: the address you also open in the web browser, with http:// or https:// and the port, if needed.
- Long-lived access token: create it in Home Assistant in your profile under “Security”. Home Assistant shows it only once, so copy it right away.
- “Test connection” checks both and tells you how many Alarmo panels were found.
- The (i) next to the fields explains them in detail.

### Panels and theme

![Display tab](settings_display.webp)

- In the “Display” tab you choose a light or dark theme, or follow the system.
- Below are the Alarmo panels. A panel is either a single area or the master, which combines all areas. Tick every panel you want to control.
- Drag a panel by its handle to change the order.
- The pencil gives a panel its own name and icon. Its name in Home Assistant does not change. When panels are added, renamed or removed in Home Assistant, Alarmstrong follows on its own. A panel you have not ticked stays that way.

## Using the app

### The overview

![Overview](main.webp)

- Every panel has a card with its state: green means disarmed, blue armed, orange a delay and red an alarm.
- The buttons choose the mode. You are offered the modes that are set up for the panel in Alarmo.
- While the system is armed, you can switch directly to another mode. During a countdown or an alarm there is only “Disarm”.
- Tap the card to open the detail page. You can also swipe sideways or tap the dots at the bottom; they show the state of each panel in its color.
- If you chose only one panel, you see its detail page right away.

### The detail page

![Detail page](detail.webp)

- Below the state are the sensors of the panel: whether they are open or closed, and in which modes Alarmo watches them.
- “Recent events” unfolds the history of the last 7 days, with the name of the person if Alarmo knows it.

### Entering a code

![Keypad](code.webp)

Whether a code is needed is set in Alarmo, separately for arming, disarming and switching the mode. Alarmstrong only asks for it when Alarmo requires it, and never stores it.

### Open sensors

![Notice about open sensors](open_sensors.webp)

If an open window or door prevents arming, the app names the sensors. Close them and try again, or tap “Arm anyway”. Open sensors are then not watched. Alarmo checks the sensors again at the end of the exit delay, so the message can also come only then. It appears only on the device you armed on.

### Master and areas

When an area triggers, Alarmo's master triggers too. If you only disarm the area, the master stays triggered as long as another area is still armed. Alarmstrong then asks whether to disarm the master as well. In the “Behavior” tab you can have this done automatically. Disarming the master always disarms all areas.

## Entry delay and alarm

![Alarm in full screen](alarm.webp)

- If someone enters without disarming, the entry delay starts. The phone warns with a sound, vibration and a countdown.
- When the alarm goes off, the phone rings with its own sound and, if you like, shows the alarm over the lock screen. It can do so for the entry delay too, with a countdown.
- You can stop the sound on the phone. The alarm system at home goes on until you disarm it.

### Sounds and behavior

![Behavior tab](settings_behavior.webp)

- Warning and alarm each have their own sound, which you can choose and test.
- “Also in silent mode” plays the sound on the alarm volume. In “Do not disturb”, alarms have to be allowed for this.
- “Show over the lock screen” turns the screen on during the entry delay or when the alarm goes off, set separately for each.

### Watching in the background

So that warnings and alarms arrive while the app is closed, Alarmstrong keeps the connection to Home Assistant open. Android shows a quiet, permanent notification for this. Allow notifications and turn off battery optimization for Alarmstrong, otherwise a warning may come too late. Your phone has to be able to reach Home Assistant, also when you are away.

Do not rely on the phone alone: without a network, with an empty battery or while it is switched off, no warning arrives. The app does not replace a siren.

## Sharing the configuration

![Share tab](settings_share.webp)

- “Export” saves the address, the token and the panels in a file, encrypted with a password of your choice.
- “Import” reads the file on another device. Tap “Save” afterwards.
- Only give the file and the password to people who may control your alarm system. Alarm codes are never included.

## Widget

- As a widget, a panel can also be switched from the home screen and, on phones that offer widgets there, from the lock screen. Add one widget for each panel you want. When adding it, you also choose its theme, the color and opacity of the card and the color of the text. Samsung phones do not offer it on the lock screen.
- To add one, hold an empty spot of the home screen, choose “Widgets” and then Alarmstrong.
- If no code is needed and the phone is locked, the widget has it unlocked before it disarms or changes the mode. Arming works right away.
- If open sensors prevent arming, the widget says so. Tap the message to see them and to arm anyway if you like.
- With watching in the background turned on, the widget is always up to date. Without it, it shows when the state was last known, and a tap refreshes it.

<!-- Watch app: not on Google Play yet
## Watch

![Alarmstrong on the watch](watch.webp)

- Alarmstrong is also available for Wear OS watches. There is nothing to set up on the watch: the connection and the panels come from the phone.
- You see the state, arm and disarm, with a code if needed. Swipe sideways to change the panel.
- If the watch cannot reach Home Assistant itself, everything goes through the phone. It then shows “Through the phone”.
- Entry delay and alarm vibrate on your wrist. These warnings come from the phone, so watching in the background has to be turned on there. Muting on the watch or on the phone stops both.
-->

## If something does not work

- No connection: check the address and the token with “Test connection”. If it only works at home, the address cannot be reached from outside.
- No panel found: Alarmo has to be installed in Home Assistant with at least one mode set up.
- Warnings come late or not at all: in the “Behavior” tab, check watching in the background, the notifications and battery optimization. Some manufacturers have additional power saving features in the Android settings.
- “Alarmo does not allow this action”: the code is not valid for this action, or the mode is not set up for the panel.

## Privacy

Alarmstrong collects no data and contains no advertising. The token is stored encrypted on your device, and alarm codes are never stored. Open the full policy with “Privacy policy” at the bottom of the settings.
