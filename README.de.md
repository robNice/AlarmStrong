<img src="docs/icon.png" alt="Icon von Alarmstrong" width="96">

# Alarmstrong

[English](README.md) | **Deutsch**

Android- und Wear-OS-App für die Alarmanlage [Alarmo](https://github.com/nielsfaber/alarmo) in [Home Assistant](https://www.home-assistant.io): Zustand sehen, scharf schalten, entschärfen und am Handy wie am Handgelenk gewarnt werden.

Alarmstrong (ausgesprochen "Al Armstrong") spricht direkt mit deinem eigenen Home Assistant. Kein Konto, kein Server dazwischen, keine Analyse-Tools, keine Werbung.

## Inhaltsverzeichnis

- [Funktionen](#funktionen)
- [Screenshots](#screenshots)
- [Voraussetzungen](#voraussetzungen)
- [Installation](#installation)
- [Einrichtung](#einrichtung)
- [Warnungen am Handy](#warnungen-am-handy)
- [Uhr-App](#uhr-app)
- [Konfiguration teilen](#konfiguration-teilen)
- [Sprachen](#sprachen)
- [Datenschutz](#datenschutz)
- [Selbst bauen](#selbst-bauen)
- [Testwerkzeug: Sensor-Web](#testwerkzeug-sensor-web)
- [Projekt foerdern](#projekt-foerdern)
- [Lizenz](#lizenz)

## Funktionen

- Alle Alarmo-Panels in einer Übersicht: der Master und die einzelnen Bereiche, mit eigenen Namen, Icons und eigener Reihenfolge
- Alle in Alarmo eingerichteten Modi mit einem Tipp; verlangt Alarmo einen Code, erscheint ein Tastenfeld
- Offene Sensoren werden genannt, auf Wunsch wird trotzdem scharf geschaltet
- Sensoren und Ereignisse der letzten 7 Tage zu jedem Panel
- Warnung bei Eingangsverzögerung und Klingeln bei Alarm, jeweils mit eigenem Ton, auch im Lautlos-Modus und über dem Sperrbildschirm
- Widget für den Startbildschirm und, wo das Gerät es anbietet, den Sperrbildschirm (nicht auf Samsung-Handys)
- Uhr-App für Wear OS mit Vibration am Handgelenk
- Verschlüsselte Konfigurationsdatei, um weitere Geräte einzurichten
- Helles und dunkles Design, Hilfe mit Screenshots in der App

## Screenshots

| Übersicht | Panel | Code |
|:---:|:---:|:---:|
| <img src="app/src/main/assets/help/de/main.webp" alt="Übersicht mit zwei Panels" width="240"> | <img src="app/src/main/assets/help/de/detail.webp" alt="Panel mit seinen Sensoren" width="240"> | <img src="app/src/main/assets/help/de/code.webp" alt="Tastenfeld für den Code" width="240"> |

| Alarm | Panel-Auswahl | Töne und Verhalten |
|:---:|:---:|:---:|
| <img src="app/src/main/assets/help/de/alarm.webp" alt="Alarm im Vollbild" width="240"> | <img src="app/src/main/assets/help/de/settings_display.webp" alt="Auswahl der Panels in den Einstellungen" width="240"> | <img src="app/src/main/assets/help/de/settings_behavior.webp" alt="Einstellungen für Warnungen" width="240"> |

<p align="center"><img src="app/src/main/assets/help/de/watch.webp" alt="Alarmstrong auf der Uhr" width="400"></p>

## Voraussetzungen

- Home Assistant mit eingerichteter Integration [Alarmo](https://github.com/nielsfaber/alarmo)
- Handy mit Android 10 oder neuer
- Optional: Uhr mit Wear OS 3 oder neuer, mit dem Handy gekoppelt

## Installation

Lade die APK unter [Releases](https://github.com/robNice/AlarmStrong/releases) herunter und öffne sie auf dem Handy. Android fragt einmalig, ob Apps aus dieser Quelle installiert werden dürfen.

Die Uhr-App ist eine eigene APK (`alarmstrong-wear-…`) und wird mit `adb` installiert. Nimm für Handy und Uhr Dateien aus derselben Quelle: Sie finden sich nur, wenn sie mit demselben Schlüssel signiert sind.

## Einrichtung

1. Öffne in Home Assistant dein Profil und dort den Reiter **Sicherheit**. Erstelle unter **Langlebige Zugriffstoken** einen Token und kopiere ihn sofort; er wird nur einmal angezeigt.
2. Öffne in Alarmstrong die Einstellungen und trage die Adresse deines Home Assistant und den Token ein.
3. Tippe auf **Verbindung prüfen** und wähle danach unter **Anzeige** deine Panels.
4. Tippe auf **Speichern**.

Willst du die App unterwegs nutzen, muss dein Home Assistant von außen erreichbar sein, zum Beispiel über ein VPN oder Home Assistant Cloud. Mit einer `http://`-Adresse ist die Verbindung nicht verschlüsselt; nutze sie nur im eigenen Netz.

Ob für Scharfschalten, Entschärfen oder Moduswechsel ein Code nötig ist, legst du in Alarmo fest.

## Warnungen am Handy

Alarmstrong hält die Verbindung zu Home Assistant im Hintergrund offen, damit Warnungen auch bei geschlossener App ankommen. Android zeigt dafür eine stille, dauerhafte Benachrichtigung. Damit das zuverlässig klappt:

- Erlaube Benachrichtigungen.
- Schalte die Akku-Optimierung für Alarmstrong aus (die App bietet das unter **Verhalten** an).
- Achte darauf, dass das Handy Home Assistant erreicht.

> **Wichtig:** Verlasse dich nicht allein auf das Handy. Ohne Netz, mit leerem Akku oder bei ausgeschaltetem Handy kommt keine Warnung an. Alarmstrong ersetzt weder eine Sirene noch eine zertifizierte Alarmanlage.

## Uhr-App

Auf der Uhr musst du nichts einrichten: Sie übernimmt Verbindung und Panels vom Handy. Sie steuert Home Assistant direkt und weicht auf das Handy aus, wenn sie es nicht erreicht. Warnungen bei Eingangsverzögerung und Alarm kommen vom Handy.

## Konfiguration teilen

**Teilen** exportiert Adresse, Token und Panels in eine Datei, die mit einem Passwort deiner Wahl verschlüsselt ist. Importiere sie auf einem anderen Gerät, um es genauso einzurichten. Alarm-Codes sind nie enthalten.

## Sprachen

Arabisch, brasilianisches Portugiesisch, Dänisch, Deutsch, Englisch, Finnisch, Französisch, Griechisch, Isländisch, Italienisch, Japanisch, Koreanisch, Niederländisch, Norwegisch, Polnisch, Portugiesisch, Russisch, Schwedisch, Spanisch, Türkisch und Ukrainisch. Die App folgt der Sprache des Handys; ab Android 13 lässt sie sich auch in den Systemeinstellungen der App wählen.

Korrekturen von Muttersprachlern sind als [Issue](https://github.com/robNice/AlarmStrong/issues) willkommen.

## Datenschutz

Die App kommuniziert nur mit dem Home-Assistant-Server, den du einträgst, und gegebenenfalls mit deiner gekoppelten Uhr. Der Token wird verschlüsselt gespeichert, Alarm-Codes nie. Die vollständige [Datenschutzerklärung](docs/privacy/de.md) steht auch in der App.

## Selbst bauen

Du brauchst JDK 17 und das Android SDK.

```
./gradlew :app:assembleGithubDebug
./gradlew :wear:assembleDebug
```

Zum Entwickeln ohne Alarmanlage ahmt `store/tools/mock_alarmo.py` einen Home Assistant mit Alarmo nach.

## Testwerkzeug: Sensor-Web

Sensor-Web ist eine kleine Webseite, mit der du Testsensoren in Home Assistant schaltest: mit einem Klick eine Tür öffnen, Bewegung melden oder einen Rauchmelder auslösen. Gedacht ist sie für Entwickler und Tester, die sehen wollen, wie Alarmo und Alarmstrong reagieren, ohne echte Sensoren auszulösen. Sie liest die Sensoren aus Alarmo aus und zeigt sie nach Panels getrennt. Für die Nutzung der App brauchst du sie nicht, und sie gehört auf ein Testsystem.

<p align="center"><img src="tools/sensor-web/screenshot.webp" alt="Sensor-Web mit den Testsensoren von drei Panels" width="320"></p>

Einrichtung, Konfiguration, Starten und Stoppen: [tools/sensor-web/README.de.md](tools/sensor-web/README.de.md).

## Projekt foerdern

Alarmstrong ist ein Herzensprojekt. Wenn es dir gefällt, kannst du es mit einem Kaffee auf [Ko-fi](https://ko-fi.com/robnice) unterstützen.

## Lizenz

[MIT](LICENSE)

Alarmstrong ist ein unabhängiges Projekt und steht in keiner Verbindung zu Home Assistant oder Alarmo.
