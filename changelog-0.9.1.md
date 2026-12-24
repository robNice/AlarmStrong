## What's new

- Fixed: with the access token of a Home Assistant user without administrator rights, the panels did not update and the sensors were missing. The app now works with such a token as well, so you do not have to use the token of an administrator. If a command fails, for example because of a wrong code, it can take a few seconds until the app tells you.
- The help now mentions in all languages that the user of the token does not need administrator rights.
- New for developers and testers: Mockup-Server imitates a Home Assistant with Alarmo, so that you can try out the app without an alarm system. Every tester gets an alarm system of their own and switches its sensors on a web page. Sensor-Web can be connected to it as well. It is not part of the app. You can find it with instructions in [tools/mockup-server](https://github.com/robNice/AlarmStrong/tree/main/tools/mockup-server).
