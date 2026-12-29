# Help

Alarmstrong (pronounced “Al Armstrong”) controls your Alarmo alarm system in Home Assistant. The app shows you the state of the system and lets you arm or disarm it. Your phone warns you when an entry delay starts or an alarm goes off. For this, the app connects directly to your Home Assistant and does not use any other servers.

[toc] Contents

## Setup

You need a Home Assistant with the Alarmo integration set up. Everything else is done in the settings, which you open with the gear at the top right. Changes only apply once you tap “Save”.

### Connection to Home Assistant

![Connection tab](settings_connection.webp)

- Home Assistant URL: the address you also open in the web browser, with http:// or https:// and the port, if needed.
- Long-lived access token: create it in Home Assistant in your profile under “Security”. Copy it right away, because Home Assistant shows it only once. The user does not need administrator rights for this.
- “Test connection” checks both and tells you how many Alarmo panels were found. If you changed one of them, the app also checks the connection when you tap “Save”, and only saves once it works.
- You can find a detailed explanation of the fields behind the (i) next to them.

### Panels and theme

![Display tab](settings_display.webp)

- In the “Display” tab you choose a light or dark theme, or follow the system.
- Below are the Alarmo panels. A panel is either a single area or the master, which combines all areas. Tick every panel you want to control.
- Drag a panel by its handle to change the order.
- With the pencil you can give a panel its own name and icon. Its name in Home Assistant does not change. When panels are added, renamed or removed in Home Assistant, Alarmstrong picks up the change by itself. A panel you have not ticked stays that way.

## Using the app

### The overview

![Overview](main.webp)

- Every panel has a card whose color shows the state. Green means disarmed and blue means armed, while orange stands for a delay and red for an alarm.
- Use the buttons to choose one of the modes that are set up for the panel in Alarmo.
- While the system is armed, you can switch directly to another mode. During a countdown or an alarm there is only “Disarm”.
- Tap the card to open the detail page. You can also swipe sideways or tap the dots at the bottom, which also show the state of each panel by color.
- If you chose only one panel, you see its detail page right away.

### The detail page

![Detail page](detail.webp)

- Below the state you find the sensors of the panel. You can see whether they are open or closed and in which modes Alarmo watches them.
- “Recent events” unfolds the history of the last 7 days. If Alarmo knows who operated the system, the name is shown as well.

### Sensors in the history

“Recent events” shows when a panel was armed or disarmed and when an alarm went off. For an alarm, the sensor that triggered it is shown as well. You can also turn on the detailed history of individual sensors. It then shows, for example, when a door was opened and closed or when motion was detected. This is off by default. You turn it on for each sensor you want with a label in Home Assistant:

- In Home Assistant, open “Settings > Areas, labels & zones” and create a label with exactly the name “Alarmstrong History”.
- Open the sensor, go to its settings and add the label there. It has to be on the entity itself, because a label on the device does not count.
- The app takes over the change right away and shows the sensor on every phone that uses this Home Assistant. If you remove the label, the sensor disappears from the history again.
- If a sensor was set up in YAML without a “unique_id”, Home Assistant cannot give it a label. Add a “unique_id” first.
- Home Assistant itself still records all sensors, no matter what the app shows. If you do not want that, exclude them from recording in Home Assistant.

### Entering a code

![Keypad](code.webp)

In Alarmo you decide whether a code is needed to arm, to disarm or to switch the mode. Alarmstrong only asks for it when Alarmo requires it. The code is not stored.

### Open sensors

![Notice about open sensors](open_sensors.webp)

If an open window or door prevents arming, the app shows you which sensors are affected. You can close them and try again, or tap “Arm anyway”. In that case the open sensors are not watched. Because Alarmo checks the sensors again at the end of the exit delay, the message may not appear until then. It appears only on the device you armed on.

### Master and areas

When an area triggers an alarm, Alarmo's master is always triggered too. If you then disarm only the area, the master stays triggered as long as another area is still armed. In this case Alarmstrong asks whether you want to disarm the master as well. You can have this done automatically with a setting in the “Behavior” tab. When you disarm the master, all areas are disarmed with it.

## Entry delay and alarm

![Alarm in full screen](alarm.webp)

- If someone enters the house while the system is armed, the entry delay starts. Your phone then plays a warning sound, vibrates and shows a countdown.
- When the alarm goes off, the phone rings with a separate sound. If you like, the alarm is also shown over the lock screen. You can turn this on for the entry delay and its countdown as well.
- You can stop the sound on the phone. The alarm at home still continues until you disarm the system.

### Sounds and behavior

![Behavior tab](settings_behavior.webp)

- You can choose and test a separate sound for the warning and for the alarm.
- “Also in silent mode” plays the sound on the alarm volume. In “Do not disturb”, alarms have to be allowed for this.
- “Show over the lock screen” turns the screen on during the entry delay or when the alarm goes off. You can set this separately for each case.

### Watching in the background

So that warnings and alarms arrive while the app is closed, Alarmstrong keeps the connection to Home Assistant open. Android shows a quiet, permanent notification for this. To make sure that no warning comes too late, allow notifications and turn off battery optimization for Alarmstrong. Your phone also has to be able to reach Home Assistant when you are away from home.

Please do not rely on the phone alone. If it has no network, the battery is empty or it is switched off, you will not receive a warning. The app is therefore no replacement for a siren.

## Sharing the configuration

![Share tab](settings_share.webp)

- “Export” saves the address, the token and the panels in a file that is encrypted with a password of your choice.
- “Import” reads the file on another device. Tap “Save” afterwards.
- Only give the file and the password to people who may control your alarm system. Your alarm codes are not included in the file.

## Widget

- With a widget you can control a panel directly from the home screen. If your phone supports widgets on the lock screen, you can use it there too. This is not possible on Samsung phones. You add a separate widget for each panel and can set its theme, the text color and the color and opacity of the card.
- To add one, hold an empty spot of the home screen, choose “Widgets” and then Alarmstrong.
- If no code is needed and the phone is locked, you have to unlock it before you can disarm or change the mode with the widget. Arming also works while the phone is locked.
- If open sensors prevent arming, the widget shows a message. Tap it to see which sensors are affected. From there you can also arm anyway.
- As long as watching in the background is turned on, the widget is always up to date. Otherwise it shows how old the state is, and you can tap it to refresh.

<!-- Watch app: not on Google Play yet
## Watch

![Alarmstrong on the watch](watch.webp)

- Alarmstrong is also available for Wear OS watches. You do not have to set up anything on the watch, because it takes over the connection and the panels from the phone.
- The watch shows the state of the system and lets you arm or disarm it. If a code is needed, you enter it on the watch. Swipe sideways to change the panel.
- If the watch cannot reach Home Assistant itself, it uses the connection of the phone and shows “Through the phone”.
- The watch vibrates during an entry delay and when the alarm goes off. Because these warnings come from the phone, watching in the background has to be turned on there. If you mute one of the two devices, the other one goes silent too.
-->

## If something does not work

- No connection: check the address and the token with “Test connection”. If it only works at home, the address cannot be reached from outside.
- No panel found: Alarmo has to be installed in Home Assistant with at least one mode set up.
- Warnings come late or not at all: in the “Behavior” tab, check watching in the background, the notifications and battery optimization. Some manufacturers have additional power saving features in the Android settings.
- “Alarmo does not allow this action”: the code is not valid for this action, or the mode is not set up for the panel.

## Privacy

Alarmstrong collects no data and contains no advertising. Your token is stored encrypted on your device. The app does not store alarm codes. You can find the full policy under “Privacy policy” at the bottom of the settings.
