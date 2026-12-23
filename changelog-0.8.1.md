## What's new

- Fixed: version 0.8.0 closed right at the start when installed from Google Play or from the GitHub release.

New since 0.7.2, as 0.8.0 could not be opened:

- New widget: shows a panel and switches it between disarmed and all its arm modes, right from the home screen. Add one widget for each panel.
- Every widget has its own look: light or dark theme or the one of the system, color and opacity of the card, and color of the text.
- On devices that offer widgets on the lock screen, it can be placed there too. Arming works with one tap. Disarming and changing the mode need the Alarmo code or, if there is none, an unlocked phone.
- If open sensors prevent arming, the widget says so; a tap names them and offers to arm anyway.
- With watching in the background turned on, the widget is always up to date. Otherwise it shows when the state was last known and can be refreshed with a tap.
- Panels that are added, renamed or removed in Home Assistant are now taken over by the app on its own. A renamed panel keeps its name, icon, place and widget. Panels you have deselected stay deselected.
- Fixed: after its entity id had changed in Home Assistant, a panel was shown as unknown and its alarm did not reach the phone.
- Importing a configuration with outdated panels now ends up with the current ones, also if Home Assistant cannot be reached during the import.
- The mode "Custom" now has a star as its icon, on the phone and on the watch. The sliders looked like settings.
