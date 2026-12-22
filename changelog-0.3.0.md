## What's new

### Watching in the background
- The entry delay warning and the alarm now also come when Alarmstrong is closed and while the phone is idle.
- Alarmstrong keeps the connection to Home Assistant open and shows a quiet, ongoing notification with the state of the panels.
- Watching starts again by itself after the phone was switched on and after an update of the app.
- When the network changes (Wi-Fi ↔ mobile data), Alarmstrong connects again at once.
- Can be switched off in Settings → Behavior → "Watch in the background"; warning and alarm then only come while the app is open.
- Settings → Behavior offers to turn off battery optimization for Alarmstrong, so that the connection is not held back while the phone is idle.

### Fixes
- The state of the panels could stop updating after connecting: the first states sent by Home Assistant were sometimes dropped, and every later change was then ignored.
